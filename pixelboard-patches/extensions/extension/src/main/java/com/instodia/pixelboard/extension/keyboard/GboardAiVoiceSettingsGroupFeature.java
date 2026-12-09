/**
 * PixelBoard - Gboard Enhancement Mod
 *
 * Maintained and customized by Instodia
 * Repository: https://github.com/instodia/PixelBoard-Pro
 * Licensed under the GNU General Public License v3.0 (GPLv3)
 */
package com.instodia.pixelboard.extension.keyboard;

import android.content.Context;

import java.util.Arrays;
import java.util.List;

import com.instodia.pixelboard.extension.R;
import com.instodia.pixelboard.extension.advancedvoice.GboardAdvancedVoiceSettingsFeature;
import com.instodia.pixelboard.extension.rambler.GboardRamblerVoiceSettingsFeature;
import com.instodia.pixelboard.extension.settings.GboardFeatureGroup;
import com.instodia.pixelboard.extension.settings.GboardPatchesSettingsContract;
import com.instodia.pixelboard.extension.settings.GboardSettingsText;
import com.instodia.pixelboard.extension.writingtools.GboardAiWritingToolsSettingsFeature;

public final class GboardAiVoiceSettingsGroupFeature
        implements GboardPatchesSettingsContract.Feature {
    private final GboardFeatureGroup delegate;

    public GboardAiVoiceSettingsGroupFeature(Context context) {
        delegate = new GboardFeatureGroup(
                GboardSettingsText.get(context, R.string.gboard_patches_group_ai_voice_title),
                GboardSettingsText.get(context, R.string.gboard_patches_group_ai_voice_summary),
                GboardSettingsText.get(context, R.string.gboard_patches_header_badge),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_header_summary),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_empty_title),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_empty_summary),
                Arrays.asList(
                        new GboardAiWritingToolsSettingsFeature(context),
                        new GboardAdvancedVoiceSettingsFeature(context),
                        new GboardRamblerVoiceSettingsFeature(context)));
    }

    @Override
    public String getEntryTitle() {
        return delegate.getEntryTitle();
    }

    @Override
    public String getEntrySummary() {
        return delegate.getEntrySummary();
    }

    @Override
    public boolean isAvailable(Context context) {
        return delegate.isAvailable(context);
    }

    @Override
    public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() {
        return delegate.getNavigationChildren();
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        return delegate.buildScreen(host);
    }
}
