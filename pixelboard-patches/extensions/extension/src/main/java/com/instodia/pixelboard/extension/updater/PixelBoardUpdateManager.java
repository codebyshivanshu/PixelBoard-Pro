package com.instodia.pixelboard.extension.updater;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONArray;
import org.json.JSONObject;

import com.instodia.pixelboard.extension.BuildConfig;

/**
 * Checks GitHub releases for https://github.com/instodia/PixelBoard-Pro
 * and downloads/installs updates on request.
 */
public final class PixelBoardUpdateManager {
    private static final String TAG = "PixelBoardUpdater";
    private static final String RELEASES_API_URL =
            "https://api.github.com/repos/instodia/PixelBoard-Pro/releases/latest";
    public static final String RELEASES_PAGE_URL =
            "https://github.com/instodia/PixelBoard-Pro/releases";
    private static final String PREFS_NAME = "pixelboard_updater_prefs";
    private static final String KEY_AUTO_CHECK = "auto_check_enabled";
    private static final String KEY_LAST_CHECK = "last_check_time";
    private static final long AUTO_CHECK_INTERVAL_MS = 12L * 60L * 60L * 1000L;

    public enum Status {
        IDLE,
        CHECKING,
        UPDATE_AVAILABLE,
        UP_TO_DATE,
        DOWNLOADING,
        ERROR
    }

    public static final class ReleaseInfo {
        private final String tagName;
        private final String htmlUrl;
        private final String apkDownloadUrl;
        private final String notes;

        public ReleaseInfo(String tagName, String htmlUrl, String apkDownloadUrl, String notes) {
            this.tagName = tagName;
            this.htmlUrl = htmlUrl;
            this.apkDownloadUrl = apkDownloadUrl;
            this.notes = notes;
        }

        public String getTagName() {
            return tagName;
        }

        public String getHtmlUrl() {
            return htmlUrl;
        }

        public String getApkDownloadUrl() {
            return apkDownloadUrl;
        }

        public String getNotes() {
            return notes;
        }
    }

    private static final PixelBoardUpdateManager INSTANCE = new PixelBoardUpdateManager();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private volatile Status currentStatus = Status.IDLE;
    private volatile ReleaseInfo latestRelease;
    private volatile String lastErrorMessage;

    private PixelBoardUpdateManager() {
    }

    public static PixelBoardUpdateManager getInstance() {
        return INSTANCE;
    }

    public Status getCurrentStatus() {
        return currentStatus;
    }

    public ReleaseInfo getLatestRelease() {
        return latestRelease;
    }

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    public static boolean isAutoCheckEnabled(Context context) {
        if (context == null) {
            return true;
        }
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_AUTO_CHECK, true);
    }

    public static void setAutoCheckEnabled(Context context, boolean enabled) {
        if (context == null) {
            return;
        }
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_AUTO_CHECK, enabled)
                .apply();
    }

    public static long getLastCheckTime(Context context) {
        if (context == null) {
            return 0L;
        }
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getLong(KEY_LAST_CHECK, 0L);
    }

    public static boolean shouldAutoCheck(Context context) {
        if (!isAutoCheckEnabled(context)) {
            return false;
        }
        return System.currentTimeMillis() - getLastCheckTime(context) >= AUTO_CHECK_INTERVAL_MS;
    }

    public void checkForUpdates(Context context, Runnable onComplete) {
        if (currentStatus == Status.CHECKING || currentStatus == Status.DOWNLOADING) {
            return;
        }
        currentStatus = Status.CHECKING;
        lastErrorMessage = null;
        if (onComplete != null) {
            onComplete.run();
        }

        Context appContext = context.getApplicationContext();
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(RELEASES_API_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10_000);
                conn.setReadTimeout(10_000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "PixelBoard-Pro");

                int code = conn.getResponseCode();
                if (code == 404) {
                    latestRelease = null;
                    currentStatus = Status.UP_TO_DATE;
                    saveLastCheckTime(appContext);
                    return;
                }
                if (code < 200 || code >= 300) {
                    throw new IllegalStateException("GitHub returned HTTP " + code);
                }

                StringBuilder sb = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                }

                JSONObject json = new JSONObject(sb.toString());
                String tag = json.optString("tag_name", "").trim();
                String htmlUrl = json.optString("html_url", RELEASES_PAGE_URL);
                String body = json.optString("body", "");
                String apkUrl = null;
                JSONArray assets = json.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject asset = assets.optJSONObject(i);
                        if (asset == null) continue;
                        String name = asset.optString("name", "");
                        if (name.toLowerCase().endsWith(".apk")) {
                            apkUrl = asset.optString("browser_download_url", null);
                            break;
                        }
                    }
                }

                latestRelease = new ReleaseInfo(tag, htmlUrl, apkUrl, body);
                saveLastCheckTime(appContext);
                if (isNewerVersion(tag, BuildConfig.PATCH_VERSION)) {
                    currentStatus = Status.UPDATE_AVAILABLE;
                } else {
                    currentStatus = Status.UP_TO_DATE;
                }
            } catch (Throwable t) {
                Log.w(TAG, "Update check failed", t);
                lastErrorMessage = t.getMessage() != null ? t.getMessage() : "Network error";
                currentStatus = Status.ERROR;
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });
    }

    public void downloadAndInstall(Context context, String downloadUrl, Runnable onStateChanged) {
        if (TextUtils.isEmpty(downloadUrl)) {
            openReleasePage(context, RELEASES_PAGE_URL);
            return;
        }
        currentStatus = Status.DOWNLOADING;
        lastErrorMessage = null;
        if (onStateChanged != null) {
            onStateChanged.run();
        }

        Context appContext = context.getApplicationContext();
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(downloadUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setInstanceFollowRedirects(true);
                conn.setConnectTimeout(15_000);
                conn.setReadTimeout(30_000);
                conn.setRequestProperty("User-Agent", "PixelBoard-Pro");

                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    throw new IllegalStateException("Download failed (HTTP " + code + ")");
                }

                File updatesDir = new File(appContext.getCacheDir(), "updates");
                if (!updatesDir.exists()) {
                    updatesDir.mkdirs();
                }
                File apkFile = new File(updatesDir, "PixelBoard-Pro-update.apk");
                try (InputStream in = new BufferedInputStream(conn.getInputStream());
                     FileOutputStream out = new FileOutputStream(apkFile)) {
                    byte[] buf = new byte[8192];
                    int read;
                    while ((read = in.read(buf)) != -1) {
                        out.write(buf, 0, read);
                    }
                }

                currentStatus = Status.UPDATE_AVAILABLE;
                launchApkInstaller(appContext, apkFile);
            } catch (Throwable t) {
                Log.w(TAG, "APK download failed", t);
                lastErrorMessage = t.getMessage() != null ? t.getMessage() : "Download failed";
                currentStatus = Status.ERROR;
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
                if (onStateChanged != null) {
                    onStateChanged.run();
                }
            }
        });
    }

    public static void openReleasePage(Context context, String url) {
        String target = TextUtils.isEmpty(url) ? RELEASES_PAGE_URL : url;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(target));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    private static void launchApkInstaller(Context context, File apkFile) {
        String authority = context.getPackageName() + ".gboard_patches";
        Uri contentUri = new Uri.Builder()
                .scheme("content")
                .authority(authority)
                .appendPath("update")
                .appendPath(apkFile.getName())
                .build();
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(contentUri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(intent);
    }

    private static void saveLastCheckTime(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putLong(KEY_LAST_CHECK, System.currentTimeMillis()).apply();
    }

    static boolean isNewerVersion(String remoteTag, String localVersion) {
        if (TextUtils.isEmpty(remoteTag)) {
            return false;
        }
        String r = remoteTag.replaceAll("^[^0-9]*", "");
        String l = localVersion == null ? "0" : localVersion.replaceAll("^[^0-9]*", "");
        if (TextUtils.isEmpty(r)) {
            return false;
        }
        String[] rParts = r.split("\\.");
        String[] lParts = l.split("\\.");
        int max = Math.max(rParts.length, lParts.length);
        for (int i = 0; i < max; i++) {
            int rv = i < rParts.length ? parseIntSafe(rParts[i]) : 0;
            int lv = i < lParts.length ? parseIntSafe(lParts[i]) : 0;
            if (rv > lv) return true;
            if (rv < lv) return false;
        }
        return false;
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (Throwable ignored) {
            return 0;
        }
    }
}
