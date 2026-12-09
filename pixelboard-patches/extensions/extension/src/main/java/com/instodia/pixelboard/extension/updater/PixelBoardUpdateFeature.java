package com.instodia.pixelboard.extension.updater;

import android.content.Context;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.instodia.pixelboard.extension.BuildConfig;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.Feature;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.FeatureHost;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.InfoRow;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.PanelStyle;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.PrimaryCommandRow;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.RefreshPolicy;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.Row;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.Screen;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.Section;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.SwitchRow;

public final class PixelBoardUpdateFeature implements Feature {
    private final Context appContext;

    public PixelBoardUpdateFeature(Context context) {
        this.appContext = context.getApplicationContext();
    }

    @Override
    public String getEntryTitle() {
        return "PixelBoard Pro updates";
    }

    @Override
    public String getEntrySummary() {
        PixelBoardUpdateManager manager = PixelBoardUpdateManager.getInstance();
        PixelBoardUpdateManager.Status status = manager.getCurrentStatus();
        PixelBoardUpdateManager.ReleaseInfo release = manager.getLatestRelease();
        if (status == PixelBoardUpdateManager.Status.UPDATE_AVAILABLE && release != null) {
            return "Update available: " + release.getTagName();
        }
        if (status == PixelBoardUpdateManager.Status.UP_TO_DATE) {
            return "Up to date";
        }
        return "Check for new releases on GitHub";
    }

    @Override
    public void onVisible(FeatureHost host) {
        Context context = host.getContext();
        PixelBoardUpdateManager manager = PixelBoardUpdateManager.getInstance();
        if (PixelBoardUpdateManager.shouldAutoCheck(context)
                && manager.getCurrentStatus() == PixelBoardUpdateManager.Status.IDLE) {
            manager.checkForUpdates(context, () -> GboardPatchesSettingsContract.refresh(host));
        }
    }

    @Override
    public Screen buildScreen(FeatureHost host) {
        Context context = host.getContext();
        PixelBoardUpdateManager manager = PixelBoardUpdateManager.getInstance();
        PixelBoardUpdateManager.Status status = manager.getCurrentStatus();
        PixelBoardUpdateManager.ReleaseInfo release = manager.getLatestRelease();

        String statusSummary;
        switch (status) {
            case CHECKING:
                statusSummary = "Checking GitHub releases...";
                break;
            case DOWNLOADING:
                statusSummary = "Downloading update APK...";
                break;
            case UPDATE_AVAILABLE:
                statusSummary = release != null
                        ? "New version available: " + release.getTagName()
                        : "Update available.";
                break;
            case UP_TO_DATE:
                statusSummary = "You are on the latest available release.";
                break;
            case ERROR:
                statusSummary = "Update check failed: " + (manager.getLastErrorMessage() != null
                        ? manager.getLastErrorMessage()
                        : "Unknown error");
                break;
            default:
                statusSummary = "Check GitHub for the latest PixelBoard Pro release.";
                break;
        }

        List<Row> actionRows = new ArrayList<>();
        boolean busy = status == PixelBoardUpdateManager.Status.CHECKING
                || status == PixelBoardUpdateManager.Status.DOWNLOADING;
        actionRows.add(new PrimaryCommandRow(
                busy ? "Checking..." : "Check for updates",
                statusSummary,
                !busy,
                () -> manager.checkForUpdates(
                        context, () -> GboardPatchesSettingsContract.refresh(host))
        ));

        if (status == PixelBoardUpdateManager.Status.UPDATE_AVAILABLE && release != null) {
            if (!TextUtils.isEmpty(release.getApkDownloadUrl())) {
                actionRows.add(new PrimaryCommandRow(
                        "Download & install update",
                        "Download " + release.getTagName() + " APK and open installer",
                        true,
                        () -> manager.downloadAndInstall(
                                context,
                                release.getApkDownloadUrl(),
                                () -> GboardPatchesSettingsContract.refresh(host))
                ));
            }
            actionRows.add(new PrimaryCommandRow(
                    "View release on GitHub",
                    release.getHtmlUrl(),
                    true,
                    () -> PixelBoardUpdateManager.openReleasePage(context, release.getHtmlUrl())
            ));
        } else {
            actionRows.add(new InfoRow(
                    "GitHub Releases",
                    PixelBoardUpdateManager.RELEASES_PAGE_URL,
                    true
            ));
        }

        List<Row> prefRows = new ArrayList<>();
        prefRows.add(new SwitchRow(
                "Auto-check for updates",
                "Automatically check for new releases when opening settings.",
                true,
                PixelBoardUpdateManager.isAutoCheckEnabled(context),
                checked -> {
                    PixelBoardUpdateManager.setAutoCheckEnabled(context, checked);
                    GboardPatchesSettingsContract.refresh(host);
                }
        ));
        prefRows.add(new InfoRow(
                "Current version",
                "PixelBoard Pro (" + (BuildConfig.PATCH_VERSION != null ? BuildConfig.PATCH_VERSION : "1.4.0") + ") • Instodia",
                true
        ));

        List<Section> sections = new ArrayList<>();
        sections.add(new Section(null, actionRows));
        sections.add(new Section("Preferences", prefRows));

        return new Screen(
                "PixelBoard Pro updates",
                "UPDATES",
                "PixelBoard Pro updates",
                statusSummary,
                Collections.emptyList(),
                sections,
                RefreshPolicy.none(),
                PanelStyle.FLAT
        );
    }
}
