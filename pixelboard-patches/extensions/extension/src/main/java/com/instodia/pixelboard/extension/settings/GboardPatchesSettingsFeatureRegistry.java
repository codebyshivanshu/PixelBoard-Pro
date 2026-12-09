/**
 * PixelBoard - Gboard Enhancement Mod
 *
 * Maintained and customized by Instodia
 * Repository: https://github.com/instodia/PixelBoard-Pro
 * Licensed under the GNU General Public License v3.0 (GPLv3)
 */
package com.instodia.pixelboard.extension.settings;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.instodia.pixelboard.extension.advancedvoice.MicDuringCallFeature;
import com.instodia.pixelboard.extension.keyboard.GboardAiVoiceSettingsGroupFeature;
import com.instodia.pixelboard.extension.launchericon.HideLauncherIconFeature;
import com.instodia.pixelboard.extension.updater.PixelBoardUpdateFeature;

public final class GboardPatchesSettingsFeatureRegistry {
    private static final String TAG = "PixelBoard";

    private GboardPatchesSettingsFeatureRegistry() {
    }

    public static List<GboardPatchesSettingsContract.Feature> features(Context context) {
        List<GboardPatchesSettingsContract.Feature> features =
                new ArrayList<GboardPatchesSettingsContract.Feature>();
        addIfAvailable(context, features, new GboardAiVoiceSettingsGroupFeature(context));
        addIfAvailable(context, features, new MicDuringCallFeature());
        addIfAvailable(context, features, new HideLauncherIconFeature(context));
        addIfAvailable(context, features, new PixelBoardUpdateFeature(context));
        return Collections.unmodifiableList(features);
    }

    private static void addIfAvailable(Context context,
            List<GboardPatchesSettingsContract.Feature> features,
            GboardPatchesSettingsContract.Feature feature) {
        try {
            if (feature.isAvailable(context)) {
                features.add(feature);
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to evaluate feature availability: " + feature.getClass().getName(),
                    throwable);
        }
    }
}
