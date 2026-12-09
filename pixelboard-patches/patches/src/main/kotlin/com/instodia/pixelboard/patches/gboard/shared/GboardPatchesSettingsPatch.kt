/**
 * PixelBoard - Gboard Enhancement Mod
 *
 * Maintained and customized by Instodia
 * Repository: https://github.com/instodia/PixelBoard-Pro
 * Licensed under the GNU General Public License v3.0 (GPLv3)
 */
package com.instodia.pixelboard.patches.gboard.shared

import com.instodia.pixelboard.patches.shared.ResourcePatchContext
import com.instodia.pixelboard.patches.shared.resourcePatch
import com.instodia.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.instodia.pixelboard.patches.shared.Constants.GBOARD_18610_RELEASE
import com.instodia.pixelboard.patches.shared.Constants.GBOARD_1883_RELEASE
import org.w3c.dom.Attr
import org.w3c.dom.Document
import org.w3c.dom.Element

import com.instodia.pixelboard.patches.gboard.features.emoji.gboardCandidateEmojiVibrancyPatch
import com.instodia.pixelboard.patches.gboard.features.emoji.gboardEmojiFrequentPatch
import com.instodia.pixelboard.patches.gboard.features.emoji.gboardEmojiSearchFallbackPatch
import com.instodia.pixelboard.patches.gboard.features.advancedvoice.gboardMicDuringCallBytecodePatch
import com.instodia.pixelboard.patches.gboard.features.clipboard.gboardClipboardClearBytecodePatch
import com.instodia.pixelboard.patches.gboard.features.clipboard.gboardClipboardSyncPatch
import com.instodia.pixelboard.patches.gboard.features.clipboard.gboardClipboardHistorySliderPatch
import com.instodia.pixelboard.patches.gboard.features.clipboard.gboardClipboardRecentLimitPatch
import com.instodia.pixelboard.patches.gboard.features.clipboard.gboardClipboardTextLimitPatch
import com.instodia.pixelboard.patches.gboard.features.clipboard.addPinTips
import com.instodia.pixelboard.patches.gboard.features.clipboard.gboardClipboardRetentionTextPatch
import com.instodia.pixelboard.patches.gboard.features.clipboard.gboardClipboardDefaultRetentionPatch
import com.instodia.pixelboard.patches.gboard.features.spellchecker.gboardSpellCheckerChipsPatch
import com.instodia.pixelboard.patches.gboard.features.accessibility.gboardFeaturesMenuAccessibilityPatch
import com.instodia.pixelboard.patches.gboard.features.rambler.gboardRamblerDictationPromptFixPatch
import com.instodia.pixelboard.patches.gboard.features.rambler.gboardRamblerLocaleScriptFixPatch
import com.instodia.pixelboard.patches.gboard.features.rambler.gboardRamblerMinimizeKeyPatch
import com.instodia.pixelboard.patches.gboard.features.keyboard.gboardExpressiveLookPatch
import com.instodia.pixelboard.patches.gboard.features.keyboard.gboardKeyboardSymbolKeyLabelPatch
import com.instodia.pixelboard.patches.gboard.features.keyboard.gboardKeyboardHapticPatch
import com.instodia.pixelboard.patches.gboard.features.keyboard.gboardKeyboardSelectionCapsPatch
import com.instodia.pixelboard.patches.gboard.features.keyboard.gboardKeyboardPopupGuardPatch
import com.instodia.pixelboard.patches.gboard.features.language.gboardLanguageCycleDedupePatch
import com.instodia.pixelboard.patches.gboard.features.phenotype.gboardPhenotypeBaselinePatch
import com.instodia.pixelboard.patches.gboard.features.translate.gboardTranslateLimitPatch
import com.instodia.pixelboard.patches.gboard.features.undo.gboardUndoUnlimitedPatch

internal val gboardPatchesSettingsPatch = resourcePatch(
    description = "Add Patches entry to the bottom of Gboard settings."
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesExtensionCarrierPatch,
        gboardMicDuringCallBytecodePatch,
        gboardCandidateEmojiVibrancyPatch,
        gboardEmojiFrequentPatch,
        gboardEmojiSearchFallbackPatch,
        gboardClipboardClearBytecodePatch,
        gboardClipboardSyncPatch,
        gboardClipboardHistorySliderPatch,
        gboardClipboardRecentLimitPatch,
        gboardClipboardTextLimitPatch,
        gboardClipboardRetentionTextPatch,
        gboardClipboardDefaultRetentionPatch,
        gboardSpellCheckerChipsPatch,
        gboardFeaturesMenuAccessibilityPatch,
        gboardRamblerDictationPromptFixPatch,
        gboardRamblerLocaleScriptFixPatch,
        gboardRamblerMinimizeKeyPatch,
        gboardKeyboardSymbolKeyLabelPatch,
        gboardKeyboardHapticPatch,
        gboardKeyboardSelectionCapsPatch,
        gboardKeyboardPopupGuardPatch,
        gboardExpressiveLookPatch,
        gboardLanguageCycleDedupePatch,
        gboardPhenotypeBaselinePatch,
        gboardSharePixelBoardApkPatch,
        gboardTranslateLimitPatch,
        gboardUndoUnlimitedPatch,
    )

    finalize {
        applyPatchesSettingsPatch(
            includeUpdater = true,
        )
    }
}

context(context: ResourcePatchContext)
private fun applyPatchesSettingsPatch(includeUpdater: Boolean) = with(context) {
    try {
        val sparkleFile = get("res/drawable/ic_gemini_sparkle.xml", false)
        sparkleFile.parentFile?.mkdirs()
        sparkleFile.writeText(
            """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="?android:attr/colorControlNormal">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M12,2C12,7.52 16.48,12 22,12C16.48,12 12,16.48 12,22C12,16.48 7.52,12 2,12C7.52,12 12,7.52 12,2Z" />
</vector>
"""
        )
        val hideIconFile = get("res/drawable/ic_pixelboard_hide_icon.xml", false)
        hideIconFile.parentFile?.mkdirs()
        hideIconFile.writeText(
            """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="?android:attr/colorControlNormal">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M12,7c2.76,0 5,2.24 5,5 0,0.65 -0.13,1.26 -0.36,1.83l2.92,2.92c1.51,-1.26 2.7,-2.89 3.43,-4.75 -1.73,-4.39 -6,-7.5 -11,-7.5 -1.4,0 -2.74,0.25 -3.98,0.7l2.16,2.16C10.74,7.13 11.35,7 12,7zM2,4.27l2.28,2.28 0.46,0.46C3.08,8.3 1.78,10.02 1,12c1.73,4.39 6,7.5 11,7.5 1.55,0 3.03,-0.3 4.38,-0.84l0.42,0.42L19.73,22 21,20.73 3.27,3 2,4.27zM7.53,9.8l1.55,1.55c-0.05,0.21 -0.08,0.43 -0.08,0.65 0,1.66 1.34,3 3,3 0.22,0 0.44,-0.03 0.65,-0.08l1.55,1.55c-0.67,0.33 -1.41,0.53 -2.2,0.53 -2.76,0 -5,-2.24 -5,-5 0,-0.79 0.2,-1.53 0.53,-2.2zM11.84,9.02l3.15,3.15 0.02,-0.16c0,-1.66 -1.34,-3 -3,-3l-0.17,0.01z" />
</vector>
"""
        )
        val accessibilityXmlFile = get("res/xml/pixelboard_accessibility_service.xml", false)
        accessibilityXmlFile.parentFile?.mkdirs()
        accessibilityXmlFile.writeText(
            """<?xml version="1.0" encoding="utf-8"?>
<accessibility-service xmlns:android="http://schemas.android.com/apk/res/android"
    android:accessibilityFeedbackType="feedbackGeneric"
    android:canRetrieveWindowContent="false"
    android:description="@string/pixelboard_accessibility_service_desc" />
"""
        )
        val chevronIconFile = get("res/drawable/ic_pixelboard_chevron_right.xml", false)
        chevronIconFile.parentFile?.mkdirs()
        chevronIconFile.writeText(
            """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="?android:attr/colorControlNormal">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M10,6L8.59,7.41 13.17,12l-4.58,4.59L10,18l6,-6z" />
</vector>
"""
        )
        val chevronLayoutFile = get("res/layout/pixelboard_chevron_widget.xml", false)
        chevronLayoutFile.parentFile?.mkdirs()
        chevronLayoutFile.writeText(
            """<?xml version="1.0" encoding="utf-8"?>
<ImageView xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="24dp"
    android:layout_height="24dp"
    android:layout_gravity="center_vertical"
    android:importantForAccessibility="no"
    android:src="@drawable/ic_pixelboard_chevron_right" />
"""
        )
        if (includeUpdater) {
            val updatesIconFile = get("res/drawable/ic_pixelboard_updates.xml", false)
            updatesIconFile.parentFile?.mkdirs()
            updatesIconFile.writeText(
                """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="?android:attr/colorControlNormal">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M17,1.01L7,1c-1.1,0 -2,0.9 -2,2v18c0,1.1 0.9,2 2,2h10c1.1,0 2,-0.9 2,-2V3c0,-1.1 -0.9,-1.99 -2,-1.99zM17,19H7V5h10v14zm-1,-6h-3V8h-2v5H8l4,4 4,-4z" />
</vector>
"""
            )
            val shareIconFile = get("res/drawable/ic_pixelboard_share.xml", false)
            shareIconFile.parentFile?.mkdirs()
            shareIconFile.writeText(
                """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="?android:attr/colorControlNormal">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M18,16.08c-0.76,0 -1.44,0.3 -1.96,0.77L8.91,12.7c0.05,-0.23 0.09,-0.46 0.09,-0.7s-0.04,-0.47 -0.09,-0.7l7.05,-4.11c0.54,0.5 1.25,0.81 2.04,0.81 1.66,0 3,-1.34 3,-3s-1.34,-3 -3,-3 -3,1.34 -3,3c0,0.24 0.04,0.47 0.09,0.7L8.04,9.81C7.5,9.31 6.79,9 6,9c-1.66,0 -3,1.34 -3,3s1.34,3 3,3c0.79,0 1.5,-0.31 2.04,-0.81l7.12,4.16c-0.05,0.21 -0.08,0.43 -0.08,0.65 0,1.61 1.31,2.92 2.92,2.92s2.92,-1.31 2.92,-2.92 -1.31,-2.92 -2.92,-2.92z" />
</vector>
"""
            )
        }
    } catch (_: Throwable) {
    }

    val settingsStringValues = document("res/values/strings.xml").use { stringsDocument ->
        readGboardSettingsStringValues(stringsDocument)
    }
    var patchedPackageName = "com.instodia.pixelboard"
    document("AndroidManifest.xml").use { manifestDocument ->
        patchedPackageName = manifestDocument.documentElement.getAttribute("package")
        document(GBOARD_SETTINGS_XML_PATHS[0]).use { settingsDocument ->
            document(GBOARD_SETTINGS_XML_PATHS[1]).use { legacySettingsDocument ->
                applyGboardPatchesSettings(
                    manifestDocument = manifestDocument,
                    settingsDocuments = listOf(settingsDocument, legacySettingsDocument),
                    iconOverride = "@drawable/ic_gemini_sparkle",
                    stringValues = settingsStringValues,
                    includeUpdater = includeUpdater,
                )
            }
        }
    }
    applyVoiceSettingsMicDuringCallEntry(patchedPackageName)
    applySpellCheckerXmlOverride()
    applyEmojiSuggestionXmlOverride(settingsStringValues)
    applyClipboardXmlOverride(settingsStringValues)
    applyLauncherIconXmlOverride(settingsStringValues)
    applyPixelboardStringsOverride(includeUpdater)
}

internal fun applyGboardPatchesSettings(
    manifestDocument: Document,
    settingsDocuments: List<Document>,
    iconOverride: String? = null,
    stringValues: Map<String, String> = emptyMap(),
    includeUpdater: Boolean = false,
) {
    require(settingsDocuments.size == GBOARD_SETTINGS_XML_PATHS.size) {
        "Expected both Gboard settings documents"
    }

    applyPixelboardBranding(manifestDocument, settingsDocuments)

    val manifest = manifestDocument.documentElement
    val application = manifest.childElements("application").firstOrNull()
        ?: error("Could not find application element in AndroidManifest.xml")
    val packageName = manifest.getAttribute("package")

    ensureManifestUsesPermission(manifestDocument, manifest, "android.permission.CAMERA")
    ensureManifestUsesPermission(manifestDocument, manifest, "android.permission.READ_MEDIA_IMAGES")
    ensureManifestUsesPermission(manifestDocument, manifest, "android.permission.READ_EXTERNAL_STORAGE")
    if (includeUpdater) {
        ensureManifestUsesPermission(manifestDocument, manifest, "android.permission.REQUEST_INSTALL_PACKAGES")
    }

    val activity = application.childElements("activity").firstOrNull {
        it.getAttributeNS(ANDROID_NS, "name") == GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS ||
            it.getAttribute("android:name") == GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS
    } ?: manifestDocument.createElement("activity").also { createdActivity ->
        application.appendChild(createdActivity)
    }

    activity.setAndroidAttribute("name", GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS)
    activity.setAndroidAttribute("exported", "true")
    val settingsActivity = application.childElements("activity").firstOrNull {
        it.getAttributeNS(ANDROID_NS, "name") == GBOARD_SETTINGS_ACTIVITY_CLASS ||
            it.getAttribute("android:name") == GBOARD_SETTINGS_ACTIVITY_CLASS
    }
    val settingsTheme = settingsActivity?.let {
        it.getAttributeNS(ANDROID_NS, "theme").takeIf { t -> t.isNotBlank() }
            ?: it.getAttribute("android:theme").takeIf { t -> t.isNotBlank() }
    }
    if (!settingsTheme.isNullOrBlank()) {
        activity.setAndroidAttribute("theme", settingsTheme)
    }

    val provider = application.childElements("provider").firstOrNull {
        it.getAttributeNS(ANDROID_NS, "name") == GBOARD_PATCHES_SETTINGS_PROVIDER_CLASS ||
            it.getAttribute("android:name") == GBOARD_PATCHES_SETTINGS_PROVIDER_CLASS
    } ?: manifestDocument.createElement("provider").also { createdProvider ->
        application.appendChild(createdProvider)
    }

    provider.setAndroidAttribute("name", GBOARD_PATCHES_SETTINGS_PROVIDER_CLASS)
    provider.setAndroidAttribute(
        "authorities",
        packageName + GBOARD_PATCHES_SETTINGS_PROVIDER_AUTHORITY_SUFFIX,
    )
    provider.setAndroidAttribute("exported", "false")
    provider.setAndroidAttribute("grantUriPermissions", "true")

    ensureAccessibilityServiceManifestEntry(manifestDocument, application)

    settingsDocuments.forEach { document ->
        val root = document.documentElement
        val candidateEntries = root.childElements().flatMap { parent ->
            if (parent.tagName == "androidx.preference.PreferenceCategory") {
                parent.childElements()
            } else {
                sequenceOf(parent)
            }
        }.toList()
        val footerPreference = root.childElements().firstOrNull {
            it.tagName == "com.android.settingslib.widget.FooterPreference"
        }
        val targetCategory = root.childElements("androidx.preference.PreferenceCategory").lastOrNull()
        val rateUsPreference = candidateEntries.firstOrNull {
            it.tagName == RATE_US_PREFERENCE_TAG
        }
        val iconValue = iconOverride ?: rateUsPreference?.androidAttribute("icon")

        // Resolve the preference keys because resource IDs move between Gboard versions.
        candidateEntries.forEach { entry ->
            val key = resolveGboardSettingsKey(entry.androidAttribute("key"), stringValues)
            if (entry.tagName == RATE_US_PREFERENCE_TAG || key in HIDDEN_SETTINGS_KEYS) {
                entry.parentNode?.removeChild(entry)
            } else if (key == "settings_header_unified_ime" ||
                entry.androidAttribute("fragment")?.endsWith(".VoiceSettingsFragment") == true
            ) {
                entry.setAndroidAttribute("title", "Advanced voice typing")
            }
        }
        val existingEntry = candidateEntries.firstOrNull {
            it.androidAttribute("key") == PATCHES_SETTINGS_ENTRY_KEY
        }
        val patchesEntry = existingEntry?.takeIf { it.tagName == HEADER_PREFERENCE_TAG }
            ?: document.createElement(HEADER_PREFERENCE_TAG).also { createdPreference ->
                if (existingEntry != null) {
                    existingEntry.parentNode.replaceChild(createdPreference, existingEntry)
                } else if (targetCategory != null) {
                    targetCategory.appendChild(createdPreference)
                } else if (footerPreference != null) {
                    root.insertBefore(createdPreference, footerPreference)
                } else {
                    root.appendChild(createdPreference)
                }
            }

        patchesEntry.setAndroidAttribute("persistent", "false")
        patchesEntry.setAndroidAttribute("title", PATCHES_SETTINGS_ENTRY_TITLE)
        patchesEntry.setAndroidAttribute("selectable", "true")
        patchesEntry.setAndroidAttribute("key", PATCHES_SETTINGS_ENTRY_KEY)
        patchesEntry.removeAndroidAttribute("summary")
        if (!iconValue.isNullOrBlank()) {
            patchesEntry.setAndroidAttribute("icon", iconValue)
        }

        val intent = patchesEntry.childElements("intent").firstOrNull()
            ?: document.createElement("intent").also { createdIntent ->
                patchesEntry.appendChild(createdIntent)
            }
        intent.setAndroidAttribute("action", "android.intent.action.MAIN")
        intent.setAndroidAttribute("targetPackage", packageName)
        intent.setAndroidAttribute("targetClass", GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS)

        val targetParent = targetCategory ?: root
        if (patchesEntry.parentNode != targetParent) {
            targetParent.insertBefore(patchesEntry, if (targetCategory == null) footerPreference else null)
        }

        val existingHideIconEntry = candidateEntries.firstOrNull {
            it.androidAttribute("key") == HIDE_LAUNCHER_ICON_SETTINGS_ENTRY_KEY
        }
        val hideIconEntry = existingHideIconEntry?.takeIf { it.tagName == HEADER_PREFERENCE_TAG }
            ?: document.createElement(HEADER_PREFERENCE_TAG).also { createdPreference ->
                existingHideIconEntry?.let { entry -> entry.parentNode?.removeChild(entry) }
            }
        hideIconEntry.setAndroidAttribute("persistent", "false")
        hideIconEntry.setAndroidAttribute("title", HIDE_LAUNCHER_ICON_SETTINGS_ENTRY_TITLE)
        hideIconEntry.setAndroidAttribute("selectable", "true")
        hideIconEntry.setAndroidAttribute("key", HIDE_LAUNCHER_ICON_SETTINGS_ENTRY_KEY)
        hideIconEntry.removeAndroidAttribute("summary")
        hideIconEntry.setAndroidAttribute("icon", "@drawable/ic_pixelboard_hide_icon")

        val hideIconIntent = hideIconEntry.childElements("intent").firstOrNull()
            ?: document.createElement("intent").also { createdIntent ->
                hideIconEntry.appendChild(createdIntent)
            }
        hideIconIntent.setAndroidAttribute("action", HIDE_LAUNCHER_ICON_ACTION)
        hideIconIntent.setAndroidAttribute("targetPackage", packageName)
        hideIconIntent.setAndroidAttribute("targetClass", GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS)

        if (hideIconEntry.parentNode != targetParent || hideIconEntry.nextSibling != patchesEntry) {
            targetParent.insertBefore(hideIconEntry, patchesEntry)
        }

        val existingUpdatesEntry = candidateEntries.firstOrNull {
            it.androidAttribute("key") == UPDATES_SETTINGS_ENTRY_KEY
        }
        val existingShareEntry = candidateEntries.firstOrNull {
            it.androidAttribute("key") == SHARE_SETTINGS_ENTRY_KEY
        }
        if (!includeUpdater) {
            existingUpdatesEntry?.let { it.parentNode.removeChild(it) }
            existingShareEntry?.let { it.parentNode.removeChild(it) }
            return@forEach
        }
        val updatesEntry = existingUpdatesEntry?.takeIf { it.tagName == HEADER_PREFERENCE_TAG }
            ?: document.createElement(HEADER_PREFERENCE_TAG).also {
                existingUpdatesEntry?.let { entry -> entry.parentNode.removeChild(entry) }
            }

        updatesEntry.setAndroidAttribute("persistent", "false")
        updatesEntry.setAndroidAttribute("title", UPDATES_SETTINGS_ENTRY_TITLE)
        updatesEntry.setAndroidAttribute("selectable", "true")
        updatesEntry.setAndroidAttribute("key", UPDATES_SETTINGS_ENTRY_KEY)
        updatesEntry.removeAndroidAttribute("summary")
        updatesEntry.setAndroidAttribute("icon", "@drawable/ic_pixelboard_updates")

        val updatesIntent = updatesEntry.childElements("intent").firstOrNull()
            ?: document.createElement("intent").also { createdIntent ->
                updatesEntry.appendChild(createdIntent)
            }
        updatesIntent.setAndroidAttribute("action", "com.instodia.pixelboard.action.UPDATES")
        updatesIntent.setAndroidAttribute("targetPackage", packageName)
        updatesIntent.setAndroidAttribute("targetClass", GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS)

        if (patchesEntry.nextSibling != updatesEntry) {
            targetParent.insertBefore(updatesEntry, patchesEntry.nextSibling)
        }

        val shareEntry = existingShareEntry?.takeIf { it.tagName == HEADER_PREFERENCE_TAG }
            ?: document.createElement(HEADER_PREFERENCE_TAG).also {
                existingShareEntry?.let { entry -> entry.parentNode.removeChild(entry) }
            }

        shareEntry.setAndroidAttribute("persistent", "false")
        shareEntry.setAndroidAttribute("title", SHARE_SETTINGS_ENTRY_TITLE)
        shareEntry.setAndroidAttribute("selectable", "true")
        shareEntry.setAndroidAttribute("key", SHARE_SETTINGS_ENTRY_KEY)
        shareEntry.removeAndroidAttribute("summary")
        shareEntry.setAndroidAttribute("icon", "@drawable/ic_pixelboard_share")

        val shareIntent = shareEntry.childElements("intent").firstOrNull()
            ?: document.createElement("intent").also { createdIntent ->
                shareEntry.appendChild(createdIntent)
            }
        shareIntent.setAndroidAttribute("action", "com.instodia.pixelboard.action.SHARE")
        shareIntent.setAndroidAttribute("targetPackage", packageName)
        shareIntent.setAndroidAttribute("targetClass", GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS)

        if (updatesEntry.nextSibling != shareEntry) {
            targetParent.insertBefore(shareEntry, updatesEntry.nextSibling)
        }
    }
}

internal fun readGboardSettingsStringValues(stringsDocument: Document): Map<String, String> =
    stringsDocument.documentElement.childElements("string").associate { string ->
        string.getAttribute("name") to string.textContent.trim()
    }

private fun resolveGboardSettingsKey(
    value: String?,
    stringValues: Map<String, String>,
): String? {
    var resolved = value ?: return null
    val visited = mutableSetOf<String>()
    while (resolved.startsWith("@string/")) {
        val resourceName = resolved.removePrefix("@string/")
        if (!visited.add(resourceName)) return null
        resolved = stringValues[resourceName] ?: return null
    }
    return resolved
}

internal fun applyPixelboardBranding(
    manifestDocument: Document,
    settingsDocuments: List<Document>,
) {
    val manifest = manifestDocument.documentElement
    val application = manifest.childElements("application").firstOrNull() ?: return

    val launcherActivity = application.childElements("activity").firstOrNull {
        it.androidAttribute("name") == "com.google.android.libraries.inputmethod.launcher.LauncherActivity"
    }
    launcherActivity?.setAndroidAttribute("enabled", "true")

    val settingsActivity = application.childElements("activity").firstOrNull {
        it.androidAttribute("name") == GBOARD_SETTINGS_ACTIVITY_CLASS
    }
    settingsActivity?.setAndroidAttribute("label", PIXELBOARD_SETTINGS_TITLE)

    val spellCheckerService = application.childElements("service").firstOrNull {
        it.androidAttribute("name") == GBOARD_SPELL_CHECKER_SERVICE_CLASS
    }
    spellCheckerService?.setAndroidAttribute("label", PIXELBOARD_SPELL_CHECKER_LABEL)

    val spellCheckerActivity = application.childElements("activity").firstOrNull {
        it.androidAttribute("name") == GBOARD_SPELL_CHECKER_SETTINGS_ACTIVITY_CLASS
    }
    spellCheckerActivity?.setAndroidAttribute("label", PIXELBOARD_SPELL_CHECKER_SETTINGS_LABEL)

    settingsDocuments.forEach { document ->
        document.documentElement.setAndroidAttribute("title", PIXELBOARD_SETTINGS_TITLE)
    }
}

context(context: ResourcePatchContext)
internal fun applySpellCheckerXmlOverride() = with(context) {
    try {
        document(GBOARD_SPELL_CHECKER_XML_PATH).use { document ->
            val root = document.documentElement ?: return@use
            val currentLabel = root.androidAttribute("label")
            // Android's SpellCheckerInfo requires android:label in spell_checker.xml to be a resource ID reference (@string/...).
            // If it is a string literal (or missing), ensure it points to @string/string_0x7f140d61.
            // If it is already a resource reference, keep it so TypedArray.getResourceId() succeeds.
            if (currentLabel == null || !currentLabel.startsWith("@string/")) {
                val labelId = when (packageMetadata.versionName) {
                    GBOARD_1883_RELEASE -> "d79"
                    GBOARD_18610_RELEASE -> "d56"
                    else -> "d61"
                }
                root.setAndroidAttribute("label", "@string/string_0x7f140$labelId")
            }
        }
    } catch (_: Throwable) {
    }
}

context(context: ResourcePatchContext)
internal fun applyEmojiSuggestionXmlOverride(stringValues: Map<String, String>) = with(context) {
    try {
        document("res/xml/setting_expression.xml").use { doc ->
            val switches = doc.getElementsByTagName("SwitchPreferenceCompat")
            for (i in 0 until switches.length) {
                val element = switches.item(i) as? Element ?: continue
                when (resolveGboardSettingsKey(element.androidAttribute("key"), stringValues)) {
                    "pref_key_enable_emoji_suggestion" -> element.setAndroidAttribute("defaultValue", "true")
                    "enable_fast_access_bar" -> {
                        element.setAndroidAttribute("defaultValue", "false")
                        element.childElements("extra").toList().forEach { element.removeChild(it) }
                    }
                    "enable_emojify" -> {
                        element.setAndroidAttribute("defaultValue", "true")
                        element.childElements("extra").toList().forEach { element.removeChild(it) }
                    }
                }
            }
        }
    } catch (_: Throwable) {
    }
}

context(context: ResourcePatchContext)
internal fun applyClipboardXmlOverride(stringValues: Map<String, String>) = with(context) {
    try {
        document("res/xml/setting_clipboard.xml").use { doc ->
            val switches = doc.getElementsByTagName("SwitchPreferenceCompat")
            for (i in 0 until switches.length) {
                val element = switches.item(i) as? Element ?: continue
                val key = resolveGboardSettingsKey(element.androidAttribute("key"), stringValues)
                if (key == "enable_screenshot_in_clipboard" || key == "pref_key_enable_clipboard") {
                    element.setAndroidAttribute("defaultValue", "true")
                }
            }
        }
    } catch (_: Throwable) {
    }
}

context(context: ResourcePatchContext)
internal fun applyLauncherIconXmlOverride(stringValues: Map<String, String>) = with(context) {
    try {
        document("res/xml/setting_preferences.xml").use { doc ->
            applyLauncherIconDefaultValue(doc, stringValues)
        }
    } catch (_: Throwable) {
    }
}

internal fun applyLauncherIconDefaultValue(
    doc: Document,
    stringValues: Map<String, String>,
) {
    val switches = doc.getElementsByTagName("SwitchPreferenceCompat")
    val toRemove = (0 until switches.length)
        .mapNotNull { switches.item(it) as? Element }
        .filter { resolveGboardSettingsKey(it.androidAttribute("key"), stringValues) == "show_launcher_icon" }
    toRemove.forEach { element ->
        element.parentNode?.removeChild(element)
    }
}

context(context: ResourcePatchContext)
internal fun applyPixelboardStringsOverride(includeUpdater: Boolean = false) = with(context) {
    val resDir = try {
        this.get("res")
    } catch (_: Throwable) {
        return@with
    }
    if (!resDir.exists() || !resDir.isDirectory) return@with

    val stringFiles = resDir.walkTopDown()
        .filter { it.isFile && it.name == "strings.xml" }
        .toList()

    val version = packageMetadata.versionName
    val (spellCheckerStringNames, spellCheckerSettingsStringNames, settingsStringNames) = when (version) {
        GBOARD_1883_RELEASE -> Triple(setOf("string_0x7f140d79"), setOf("string_0x7f140d83"), setOf("string_0x7f140cb4"))
        GBOARD_18610_RELEASE -> Triple(setOf("string_0x7f140d56"), setOf("string_0x7f140d60"), setOf("string_0x7f140c92"))
        else -> Triple(
            setOf("string_0x7f140d61", "string_0x7f140d5e"),
            setOf("string_0x7f140d6b", "string_0x7f140d68"),
            setOf("string_0x7f140c9a"),
        )
    }

    for (file in stringFiles) {
        var text = file.readText()
        var modified = false

        val withPinTips = addPinTips(text, file.parentFile.name, version)
        if (withPinTips != text) {
            text = withPinTips
            modified = true
        }

        for (name in spellCheckerStringNames) {
            val regex = Regex("""<string name="$name">.*?</string>""")
            if (regex.containsMatchIn(text)) {
                text = regex.replace(text, """<string name="$name">$PIXELBOARD_SPELL_CHECKER_LABEL</string>""")
                modified = true
            }
        }
        for (name in spellCheckerSettingsStringNames) {
            val regex = Regex("""<string name="$name">.*?</string>""")
            if (regex.containsMatchIn(text)) {
                text = regex.replace(text, """<string name="$name">$PIXELBOARD_SPELL_CHECKER_SETTINGS_LABEL</string>""")
                modified = true
            }
        }
        for (name in settingsStringNames) {
            val regex = Regex("""<string name="$name">.*?</string>""")
            if (regex.containsMatchIn(text)) {
                text = regex.replace(text, """<string name="$name">$PIXELBOARD_SETTINGS_TITLE</string>""")
                modified = true
            }
        }

        if (text.contains(">Gboard settings<")) {
            text = text.replace(">Gboard settings<", ">$PIXELBOARD_SETTINGS_TITLE<")
            modified = true
        }
        if (text.contains(">Gboard spell checker<")) {
            text = text.replace(">Gboard spell checker<", ">$PIXELBOARD_SPELL_CHECKER_LABEL<")
            modified = true
        }
        if (text.contains(">Gboard spellchecker<")) {
            text = text.replace(">Gboard spellchecker<", ">$PIXELBOARD_SPELL_CHECKER_LABEL<")
            modified = true
        }
        if (text.contains(">Gboard spell checker settings<")) {
            text = text.replace(">Gboard spell checker settings<", ">$PIXELBOARD_SPELL_CHECKER_SETTINGS_LABEL<")
            modified = true
        }
        if (text.contains(">Gboard spellchecker settings<")) {
            text = text.replace(">Gboard spellchecker settings<", ">$PIXELBOARD_SPELL_CHECKER_SETTINGS_LABEL<")
            modified = true
        }

        val parentDirName = file.parentFile?.name ?: ""
        val lang = if (parentDirName == "values") "en" else {
            parentDirName.removePrefix("values-").split("-", "_").firstOrNull()?.lowercase() ?: "en"
        }
        val localizedTitle = SETTINGS_TITLE_TRANSLATIONS[lang] ?: "Advanced settings"
        if (!text.contains("name=\"pixelboard_patches_settings_title\"")) {
            val endResourcesIndex = text.lastIndexOf("</resources>")
            if (endResourcesIndex >= 0) {
                text = text.substring(0, endResourcesIndex) +
                    "    <string name=\"pixelboard_patches_settings_title\">$localizedTitle</string>\n" +
                    text.substring(endResourcesIndex)
                modified = true
            }
        }
        if (!text.contains("name=\"pixelboard_accessibility_service_desc\"")) {
            val endResourcesIndex = text.lastIndexOf("</resources>")
            if (endResourcesIndex >= 0) {
                text = text.substring(0, endResourcesIndex) +
                    "    <string name=\"pixelboard_accessibility_service_desc\">Allows PixelBoard Pro voice typing to keep microphone access active during internet calls when enabled.</string>\n" +
                    text.substring(endResourcesIndex)
                modified = true
            }
        }
        val micPrompt = "Please Enable Mic During Call feature in your PixelBoard Pro setting"
        if (text.contains(">Microphone already in use<")) {
            text = text.replace(">Microphone already in use<", ">$micPrompt<")
            modified = true
        }
        if (text.contains(">Can\\'t start. Microphone in use.<")) {
            text = text.replace(">Can\\'t start. Microphone in use.<", ">$micPrompt<")
            modified = true
        }
        if (text.contains(">Can't start. Microphone in use.<")) {
            text = text.replace(">Can't start. Microphone in use.<", ">$micPrompt<")
            modified = true
        }

        if (includeUpdater && text.contains(">Share Gboard<")) {
            text = text.replace(">Share Gboard<", ">Share PixelBoard Pro<")
            modified = true
        }

        if (includeUpdater && !text.contains("name=\"pixelboard_patches_updates_title\"")) {
            val localizedUpdatesTitle = UPDATES_TITLE_TRANSLATIONS[lang] ?: "PixelBoard Pro updates"
            val endResourcesIndex = text.lastIndexOf("</resources>")
            if (endResourcesIndex >= 0) {
                text = text.substring(0, endResourcesIndex) +
                    "    <string name=\"pixelboard_patches_updates_title\">$localizedUpdatesTitle</string>\n" +
                    text.substring(endResourcesIndex)
                modified = true
            }
        }

        if (includeUpdater && !text.contains("name=\"pixelboard_patches_share_title\"")) {
            val endResourcesIndex = text.lastIndexOf("</resources>")
            if (endResourcesIndex >= 0) {
                text = text.substring(0, endResourcesIndex) +
                    "    <string name=\"pixelboard_patches_share_title\">Share PixelBoard Pro</string>\n" +
                    text.substring(endResourcesIndex)
                modified = true
            }
        }

        if (modified) {
            file.writeText(text)
        }
    }
}

private fun Element.findAndroidAttr(localName: String): Attr? =
    attributes?.asSequence()?.filterIsInstance<Attr>()?.firstOrNull { attribute ->
        (
            attribute.namespaceURI == ANDROID_NS &&
                attribute.localName == localName
            ) ||
            attribute.nodeName == "android:$localName" ||
            attribute.name == "android:$localName" ||
            attribute.localName == localName
    }

private fun Element.androidAttribute(localName: String): String? {
    val attr = findAndroidAttr(localName)
    if (attr != null && attr.value.isNotBlank()) {
        return attr.value
    }
    val namespaced = getAttributeNS(ANDROID_NS, localName)
    if (namespaced.isNotBlank()) {
        return namespaced
    }
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.removeAndroidAttribute(localName: String) {
    removeAttributeNS(ANDROID_NS, localName)
    removeAttribute("android:$localName")
}

internal fun Element.setAndroidAttribute(localName: String, value: String) {
    val attr = findAndroidAttr(localName)
    if (attr != null) {
        attr.value = value
    } else {
        try {
            setAttributeNS(ANDROID_NS, "android:$localName", value)
        } catch (_: Throwable) {
            setAttribute("android:$localName", value)
        }
    }
}

internal const val PIXELBOARD_SETTINGS_TITLE = "PixelBoard Pro Settings"
internal const val PIXELBOARD_SPELL_CHECKER_LABEL = "PixelBoard Spell Checker"
internal const val PIXELBOARD_SPELL_CHECKER_SETTINGS_LABEL = "PixelBoard Spell Checker Settings"
internal const val GBOARD_SETTINGS_ACTIVITY_CLASS =
    "com.google.android.apps.inputmethod.latin.preference.SettingsActivity"
internal const val GBOARD_SPELL_CHECKER_SERVICE_CLASS =
    "com.android.inputmethod.latin.spellcheck.AndroidSpellCheckerService"
internal const val GBOARD_SPELL_CHECKER_SETTINGS_ACTIVITY_CLASS =
    "com.google.android.apps.inputmethod.latin.spelling.LatinSpellCheckerSettingsActivity"
internal const val GBOARD_SPELL_CHECKER_XML_PATH = "res/xml/spell_checker.xml"

internal const val GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS =
    "com.instodia.pixelboard.extension.settings.GboardPatchesSettingsActivity"
internal const val GBOARD_PATCHES_SETTINGS_PROVIDER_CLASS =
    "com.instodia.pixelboard.extension.settings.GboardPatchesSettingsProvider"
internal const val PIXELBOARD_ACCESSIBILITY_SERVICE_CLASS =
    "com.instodia.pixelboard.extension.accessibility.PixelBoardAccessibilityService"
private const val MIC_DURING_CALL_SETTINGS_ENTRY_KEY = "pixelboard_mic_during_call_entry"
private const val MIC_DURING_CALL_ACTION =
    "com.instodia.pixelboard.action.MIC_DURING_CALL"

private fun ensureAccessibilityServiceManifestEntry(
    manifestDocument: Document,
    application: Element,
) {
    val service = application.childElements("service").firstOrNull {
        it.getAttributeNS(ANDROID_NS, "name") == PIXELBOARD_ACCESSIBILITY_SERVICE_CLASS ||
            it.getAttribute("android:name") == PIXELBOARD_ACCESSIBILITY_SERVICE_CLASS
    } ?: manifestDocument.createElement("service").also { created ->
        application.appendChild(created)
    }
    service.setAndroidAttribute("name", PIXELBOARD_ACCESSIBILITY_SERVICE_CLASS)
    service.setAndroidAttribute("label", "PixelBoard Pro Mic During Call")
    service.setAndroidAttribute("permission", "android.permission.BIND_ACCESSIBILITY_SERVICE")
    service.setAndroidAttribute("exported", "true")

    val intentFilter = service.childElements("intent-filter").firstOrNull()
        ?: manifestDocument.createElement("intent-filter").also { service.appendChild(it) }
    val action = intentFilter.childElements("action").firstOrNull()
        ?: manifestDocument.createElement("action").also { intentFilter.appendChild(it) }
    action.setAndroidAttribute("name", "android.accessibilityservice.AccessibilityService")

    val metaData = service.childElements("meta-data").firstOrNull()
        ?: manifestDocument.createElement("meta-data").also { service.appendChild(it) }
    metaData.setAndroidAttribute("name", "android.accessibilityservice")
    metaData.setAndroidAttribute("resource", "@xml/pixelboard_accessibility_service")
}

context(context: ResourcePatchContext)
private fun applyVoiceSettingsMicDuringCallEntry(packageName: String) = with(context) {
    listOf("res/xml/setting_voice.xml", "res/xml/setting_voice_unified.xml").forEach { xmlPath ->
        try {
            document(xmlPath).use { doc ->
                val root = doc.documentElement
                val existing = root.childElements("Preference").firstOrNull {
                    it.androidAttribute("key") == MIC_DURING_CALL_SETTINGS_ENTRY_KEY
                }
                val entry = existing ?: doc.createElement("Preference")
                entry.setAndroidAttribute("persistent", "false")
                entry.setAndroidAttribute("title", "Enable mic during call")
                entry.setAndroidAttribute("summary", "Allow voice typing during internet calls")
                entry.setAndroidAttribute("key", MIC_DURING_CALL_SETTINGS_ENTRY_KEY)
                entry.setAndroidAttribute("widgetLayout", "@layout/pixelboard_chevron_widget")

                val intent = entry.childElements("intent").firstOrNull()
                    ?: doc.createElement("intent").also { entry.appendChild(it) }
                intent.setAndroidAttribute("action", MIC_DURING_CALL_ACTION)
                intent.setAndroidAttribute("targetPackage", packageName)
                intent.setAndroidAttribute("targetClass", GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS)

                val firstSwitch = root.childElements(
                    "com.google.android.libraries.inputmethod.preferencewidgets.ColoredBackgroundSwitchPreference"
                ).firstOrNull()
                if (firstSwitch != null) {
                    if (entry.parentNode != root || firstSwitch.nextSibling != entry) {
                        root.insertBefore(entry, firstSwitch.nextSibling)
                    }
                } else if (entry.parentNode != root) {
                    root.appendChild(entry)
                }
            }
        } catch (_: Throwable) {
        }
    }
}
internal const val GBOARD_PATCHES_SETTINGS_PROVIDER_AUTHORITY_SUFFIX = ".gboard_patches"
private const val PATCHES_SETTINGS_ENTRY_KEY = "gboard_patches_entry"
private const val PATCHES_SETTINGS_ENTRY_TITLE = "@string/pixelboard_patches_settings_title"
private const val HIDE_LAUNCHER_ICON_SETTINGS_ENTRY_KEY = "pixelboard_hide_launcher_icon_entry"
private const val HIDE_LAUNCHER_ICON_SETTINGS_ENTRY_TITLE = "Hide icon in launcher"
private const val HIDE_LAUNCHER_ICON_ACTION =
    "com.instodia.pixelboard.action.HIDE_LAUNCHER_ICON"
private const val UPDATES_SETTINGS_ENTRY_KEY = "pixelboard_updates_entry"
private const val UPDATES_SETTINGS_ENTRY_TITLE = "@string/pixelboard_patches_updates_title"
private const val SHARE_SETTINGS_ENTRY_KEY = "pixelboard_share_entry"
private const val SHARE_SETTINGS_ENTRY_TITLE = "@string/pixelboard_patches_share_title"
private val HIDDEN_SETTINGS_KEYS = setOf(
    "settings_header_rate_us",
    "settings_header_help_and_feedback",
    "settings_header_privacy",
    "settings_header_about",
    "settings_header_sharing",
)
private const val HEADER_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
private const val RATE_US_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.rateus.RateUsPreference"
internal val GBOARD_SETTINGS_XML_PATHS = listOf(
    "res/xml/settings.xml",
    "res/xml/settings_legacy.xml",
)

private val SETTINGS_TITLE_TRANSLATIONS = mapOf(
    "en" to "Advanced settings",
    "es" to "Ajustes avanzados",
    "fr" to "Paramètres avancés",
    "de" to "Erweiterte Einstellungen",
    "it" to "Impostazioni avanzate",
    "pt" to "Configurações avançadas",
    "ru" to "Расширенные настройки",
    "hi" to "उन्नत सेटिंग्स",
    "ja" to "詳細設定",
    "ko" to "고급 설정",
    "zh" to "高级设置",
    "ar" to "الإعدادات المتقدمة",
    "in" to "Setelan lanjutan",
    "id" to "Setelan lanjutan",
    "tr" to "Gelişmiş ayarlar",
    "vi" to "Cài đặt nâng cao",
    "pl" to "Ustawienia zaawansowane",
    "nl" to "Geavanceerde instellingen",
    "th" to "การตั้งค่าขั้นสูง",
    "uk" to "Розширені налаштування",
)

private val UPDATES_TITLE_TRANSLATIONS = mapOf(
    "en" to "PixelBoard updates",
    "es" to "Actualizaciones de PixelBoard",
    "fr" to "Mises à jour de PixelBoard",
    "de" to "PixelBoard-Updates",
    "it" to "Aggiornamenti PixelBoard",
    "pt" to "Atualizações do PixelBoard",
    "ru" to "Обновления PixelBoard",
    "hi" to "PixelBoard अपडेट",
    "ja" to "PixelBoardのアップデート",
    "ko" to "PixelBoard 업데이트",
    "zh" to "PixelBoard 更新",
    "ar" to "تحديثات PixelBoard",
    "in" to "Pembaruan PixelBoard",
    "id" to "Pembaruan PixelBoard",
    "tr" to "PixelBoard güncellemeleri",
    "vi" to "Cập nhật PixelBoard",
    "pl" to "Aktualizacje PixelBoard",
    "nl" to "PixelBoard-updates",
    "th" to "อัปเดต PixelBoard",
    "uk" to "Оновлення PixelBoard",
)
