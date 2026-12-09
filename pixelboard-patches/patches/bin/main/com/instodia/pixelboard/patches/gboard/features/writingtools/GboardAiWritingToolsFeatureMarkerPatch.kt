/**
 * PixelBoard - Gboard Enhancement Mod
 *
 * Maintained and customized by Instodia
 * Repository: https://github.com/instodia/PixelBoard-Pro
 * Licensed under the GNU General Public License v3.0 (GPLv3)
 */
package com.instodia.pixelboard.patches.gboard.features.writingtools

import com.instodia.pixelboard.patches.shared.resourcePatch
import com.instodia.pixelboard.patches.gboard.shared.applyFeatureMarker
import com.instodia.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardAiWritingToolsFeatureMarkerPatch = resourcePatch(
    description = "Mark AI Writing Tools feature injected into target APK for settings UI filtering."
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(AI_WRITING_TOOLS_FEATURE_MARKER_NAME)
    }
}
