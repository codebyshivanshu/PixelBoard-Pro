package com.instodia.pixelboard.extension.advancedvoice;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract;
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

public final class MicDuringCallFeature implements Feature {
    @Override
    public String getEntryTitle() {
        return "Enable mic during call";
    }

    @Override
    public String getEntrySummary() {
        return "Allow voice typing during internet and phone calls";
    }

    @Override
    public Screen buildScreen(FeatureHost host) {
        Context context = host.getContext();
        boolean accessibilityEnabled = MicDuringCallRuntime.isAccessibilityServiceEnabled(context);
        boolean featureEnabled = MicDuringCallRuntime.isEnabled(context);

        String subtitle = accessibilityEnabled
                ? "Accessibility service is active. You can toggle voice typing during calls below."
                : "Enable PixelBoard Pro Accessibility Service first so Android allows mic capture during calls.";

        List<Row> mainRows = new ArrayList<>();
        mainRows.add(new SwitchRow(
                "Enable mic during call",
                accessibilityEnabled
                        ? "Keep Rambler and standard voice typing working during internet calls."
                        : "Enable PixelBoard Pro Accessibility Service below first.",
                accessibilityEnabled,
                accessibilityEnabled && featureEnabled,
                checked -> {
                    MicDuringCallRuntime.setEnabled(context, checked);
                    GboardPatchesSettingsContract.refresh(host);
                },
                () -> showToast(context, "Please enable PixelBoard Pro Accessibility Service below first.")
        ));

        List<Row> stepRows = new ArrayList<>();
        stepRows.add(new StepCheckRow(
                "Step 1: Enable Accessibility Service",
                accessibilityEnabled
                        ? "PixelBoard Pro Mic During Call service is enabled."
                        : "Tap to see how to enable PixelBoard Pro Mic During Call in Accessibility.",
                accessibilityEnabled,
                () -> showAccessibilityDialog(context)
        ));
        stepRows.add(new InfoRow(
                "Step 2: Turn on 'Enable mic during call'",
                "Once Accessibility is enabled, return here and switch on the toggle above. Works for both Rambler and standard voice typing.",
                true
        ));

        List<Section> sections = new ArrayList<>();
        sections.add(new Section(null, mainRows));
        sections.add(new Section("Setup Steps", stepRows));

        return new Screen(
                "Enable mic during call",
                "VOICE TYPING",
                "Enable mic during call",
                subtitle,
                Collections.emptyList(),
                sections,
                RefreshPolicy.none(),
                PanelStyle.FLAT
        );
    }

    private void showAccessibilityDialog(Context context) {
        runOnMainThread(() -> {
            if (!(context instanceof Activity)) {
                openAccessibilitySettings(context);
                return;
            }
            new AlertDialog.Builder(context)
                    .setTitle("Enable Accessibility Service")
                    .setMessage(
                            "1. Tap \"Open Accessibility settings\" below.\n"
                                    + "2. Open \"Downloaded apps\" or \"Installed services\".\n"
                                    + "3. Select \"PixelBoard Pro Mic During Call\" and turn it ON.\n"
                                    + "4. Return to PixelBoard Pro and switch on \"Enable mic during call\"."
                    )
                    .setPositiveButton("Open Accessibility settings", (dialog, which) ->
                            openAccessibilitySettings(context))
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void openAccessibilitySettings(Context context) {
        runOnMainThread(() -> {
            Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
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

    private void showToast(Context context, String message) {
        runOnMainThread(() ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show());
    }

    private static void runOnMainThread(Runnable action) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action.run();
        } else {
            new Handler(Looper.getMainLooper()).post(action);
        }
    }
}
