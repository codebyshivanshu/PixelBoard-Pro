package com.instodia.pixelboard.extension.launchericon;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.CopyCommandRow;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.Feature;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.FeatureHost;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.InfoRow;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.PanelStyle;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.RefreshPolicy;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.Row;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.Screen;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.Section;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.StepCheckRow;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract.SwitchRow;

public final class HideLauncherIconFeature implements Feature {
    private static final String LAUNCHER_ACTIVITY_CLASS =
            "com.google.android.libraries.inputmethod.launcher.LauncherActivity";
    private static final String SHOW_HIDDEN_ICON_APPS_ENABLED =
            "show_hidden_icon_apps_enabled";
    private static final String ADB_WIFI_ENABLED = "adb_wifi_enabled";
    private static final String ADB_COMMAND =
            "adb shell settings put global show_hidden_icon_apps_enabled 0";

    private final Context appContext;

    public HideLauncherIconFeature(Context context) {
        this.appContext = context.getApplicationContext();
    }

    @Override
    public String getEntryTitle() {
        return "Hide icon in launcher";
    }

    @Override
    public String getEntrySummary() {
        return "Hide PixelBoard Pro from the app launcher";
    }

    @Override
    public Screen buildScreen(FeatureHost host) {
        Context context = host.getContext();
        boolean canHideDirectly = canHideIconDirectly(context);
        boolean isHidden = isLauncherIconHidden(context);

        String subtitle = canHideDirectly
                ? "You can turn this toggle on or off directly on this device."
                : "Android 10+ prevents non-system apps from hiding their launcher icon directly.";

        List<Row> mainRows = new ArrayList<>();
        mainRows.add(new SwitchRow(
                "Hide icon in launcher",
                canHideDirectly
                        ? "Hide PixelBoard Pro from your app launcher."
                        : "Direct hiding is not supported on this device.",
                canHideDirectly,
                canHideDirectly && isHidden,
                checked -> {
                    setLauncherIconHidden(context, checked);
                    GboardPatchesSettingsContract.refresh(host);
                },
                () -> showToast(context, "Please follow the below steps to hide icon.")
        ));

        if (!canHideDirectly) {
            mainRows.add(new CopyCommandRow(
                    "Please run this command using your laptop.",
                    ADB_COMMAND,
                    () -> copyCommandToClipboard(context)
            ));
        }

        List<Section> sections = new ArrayList<>();
        sections.add(new Section(null, mainRows));

        if (!canHideDirectly) {
            boolean devOptionsEnabled = isGlobalSettingEnabled(
                    context, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED);
            boolean usbDebuggingEnabled = isGlobalSettingEnabled(
                    context, Settings.Global.ADB_ENABLED);
            boolean wirelessDebuggingEnabled = isGlobalSettingEnabled(
                    context, ADB_WIFI_ENABLED);

            List<Row> stepRows = new ArrayList<>();
            stepRows.add(new StepCheckRow(
                    "Step 1: Enable Developer Options",
                    devOptionsEnabled
                            ? "Developer options are enabled."
                            : "Tap to see how to enable Developer options in About device.",
                    devOptionsEnabled,
                    () -> showDeveloperOptionsDialog(context)
            ));
            stepRows.add(new StepCheckRow(
                    "Step 2: Enable USB debugging",
                    usbDebuggingEnabled
                            ? "USB debugging is enabled."
                            : "Open Developer options and turn on USB debugging.",
                    usbDebuggingEnabled,
                    () -> openSettingsScreen(
                            context, Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
            ));
            stepRows.add(new StepCheckRow(
                    "Step 2 (Optional): Enable Wireless debugging",
                    wirelessDebuggingEnabled
                            ? "Wireless debugging is enabled."
                            : "Open Developer options and turn on Wireless debugging.",
                    wirelessDebuggingEnabled,
                    () -> openSettingsScreen(
                            context, Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
            ));
            stepRows.add(new InfoRow(
                    "Step 3: Run command from your laptop",
                    "Connect using a data cable, open Command Prompt, and run the given command.",
                    true
            ));
            sections.add(new Section("Steps", stepRows));
        }

        return new Screen(
                "Hide icon in launcher",
                "LAUNCHER",
                "Hide icon in launcher",
                subtitle,
                Collections.emptyList(),
                sections,
                RefreshPolicy.none(),
                PanelStyle.FLAT
        );
    }

    public static boolean canHideIconDirectly(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return true;
        }
        ApplicationInfo appInfo = context.getApplicationInfo();
        if (appInfo != null && ((appInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0
                || (appInfo.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0)) {
            return true;
        }
        try {
            return Settings.Global.getInt(
                    context.getContentResolver(), SHOW_HIDDEN_ICON_APPS_ENABLED, 1) == 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isLauncherIconHidden(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            ComponentName component = new ComponentName(context, LAUNCHER_ACTIVITY_CLASS);
            int state = pm.getComponentEnabledSetting(component);
            return state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    || state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
                    || state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void setLauncherIconHidden(Context context, boolean hidden) {
        PackageManager pm = context.getPackageManager();
        ComponentName component = new ComponentName(context, LAUNCHER_ACTIVITY_CLASS);
        int newState = hidden
                ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                : PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        pm.setComponentEnabledSetting(component, newState, PackageManager.DONT_KILL_APP);
    }

    private static boolean isGlobalSettingEnabled(Context context, String key) {
        try {
            return Settings.Global.getInt(context.getContentResolver(), key, 0) == 1;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void copyCommandToClipboard(Context context) {
        runOnMainThread(() -> {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(
                    Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("ADB Command", ADB_COMMAND));
            }
            Toast.makeText(context, "Command copied", Toast.LENGTH_SHORT).show();
        });
    }

    private void showToast(Context context, String message) {
        runOnMainThread(() ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show());
    }

    private void showDeveloperOptionsDialog(Context context) {
        runOnMainThread(() -> {
            if (!(context instanceof Activity)) {
                openSettingsScreen(context, Settings.ACTION_DEVICE_INFO_SETTINGS);
                return;
            }
            new AlertDialog.Builder(context)
                    .setTitle("Enable Developer Options")
                    .setMessage(
                            "1. Tap \"Open About device\" below.\n"
                                    + "2. Scroll to \"Build number\" (or \"OS version\").\n"
                                    + "3. Tap \"Build number\" 7 times until Developer options are enabled.\n"
                                    + "4. Return to PixelBoard Pro."
                    )
                    .setPositiveButton("Open About device", (dialog, which) ->
                            openSettingsScreen(context, Settings.ACTION_DEVICE_INFO_SETTINGS))
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void openSettingsScreen(Context context, String action) {
        runOnMainThread(() -> {
            Intent intent = new Intent(action);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            try {
                context.startActivity(intent);
            } catch (Throwable ignored) {
                Intent fallback = new Intent(Settings.ACTION_SETTINGS);
                if (!(context instanceof Activity)) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                try {
                    context.startActivity(fallback);
                } catch (Throwable ignoredFallback) {
                }
            }
        });
    }

    private static void runOnMainThread(Runnable action) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action.run();
        } else {
            new Handler(Looper.getMainLooper()).post(action);
        }
    }
}
