package com.instodia.pixelboard.patches.gboard.features.phenotype

import com.instodia.pixelboard.patches.gboard.shared.GboardFlagFamilyFeature
import com.instodia.pixelboard.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardPhenotypeBaselinePatch = gboardFlagFamilyFeaturePatch(
    description = "Restore baseline GMS Phenotype flags when Gboard is re-signed or renamed.",
    feature = GboardFlagFamilyFeature.PHENOTYPE_BASELINE,
)
