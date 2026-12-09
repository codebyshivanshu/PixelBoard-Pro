package com.instodia.pixelboard.patches.gboard.features.advancedvoice

import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.instodia.pixelboard.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import com.instodia.pixelboard.patches.gboard.shared.hasStringConstants
import com.instodia.pixelboard.patches.gboard.shared.invokeRegisters
import com.instodia.pixelboard.patches.gboard.shared.isMethodReference
import com.instodia.pixelboard.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import com.instodia.pixelboard.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import com.instodia.pixelboard.patches.gboard.shared.runtimeabi.RuntimeCallId
import com.instodia.pixelboard.patches.shared.BytecodePatchContext
import com.instodia.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.instodia.pixelboard.patches.shared.ExternalLabel
import com.instodia.pixelboard.patches.shared.addInstructions
import com.instodia.pixelboard.patches.shared.addInstructionsWithLabels
import com.instodia.pixelboard.patches.shared.bytecodePatch
import com.instodia.pixelboard.patches.shared.replaceInstruction

private const val AUDIO_FOCUS_HANDLER_TAG =
    "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"
private const val AUDIO_SILENCE_MONITOR_TAG =
    "com/google/android/libraries/inputmethod/voice/AudioSilenceMonitor"
private const val MICROPHONE_INPUT_STREAM_TAG = "MicrophoneInputStream"
private const val AUDIO_RECORD_TYPE = "Landroid/media/AudioRecord;"
private const val AUDIO_RECORD_INIT = "Landroid/media/AudioRecord;-><init>(IIIII)V"

internal val gboardMicDuringCallBytecodePatch = bytecodePatch(
    description = "Allow Rambler and standard voice typing to bypass AudioFocusHandler, " +
        "AudioSilenceMonitor, and AudioRecord source restrictions during active calls.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        patchAudioFocusHandler()
        patchAudioSilenceMonitor()
        patchMicrophoneInputStream()
    }
}

private fun BytecodePatchContext.patchAudioFocusHandler() {
    val cls = mutableClassDefByOrNull { classDef ->
        classDef.methods.any { it.hasStringConstants(AUDIO_FOCUS_HANDLER_TAG) }
    } ?: return
    val contextField = cls.fields.firstOrNull { it.type == "Landroid/content/Context;" } ?: return
    val requestFocusMethod = cls.methods.firstOrNull { method ->
        method.parameterTypes == listOf("Ljava/lang/Runnable;") && method.returnType == "Z"
    } ?: return

    val impl = requestFocusMethod.implementation ?: return
    val instructions = impl.instructions
    val call = RuntimeCallId.MIC_DURING_CALL_MAYBE_HANDLE_AUDIO_FOCUS
    if (instructions.any { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }) {
        return
    }
    val localCount = impl.registerCount - requestFocusMethod.parameterTypes.size - 1
    if (localCount < 2) return

    requestFocusMethod.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p0
            move-object/from16 v1, p1
            iget-object v0, v0, ${cls.type}->${contextField.name}:Landroid/content/Context;
            ${RuntimeCallEmitter.invoke(call, "v0, v1")}
            move-result v0
            if-eqz v0, :pixelboard_audio_focus_continue
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
        ExternalLabel("pixelboard_audio_focus_continue", instructions.first()),
    )
}

private fun BytecodePatchContext.patchAudioSilenceMonitor() {
    val cls = mutableClassDefByOrNull { classDef ->
        classDef.methods.any { it.hasStringConstants(AUDIO_SILENCE_MONITOR_TAG) }
    } ?: return
    val contextField = cls.fields.firstOrNull { it.type == "Landroid/content/Context;" } ?: return
    val checkMethod = cls.methods.firstOrNull { method ->
        method.parameterTypes == listOf("Ljava/util/List;") && method.returnType == "V"
    } ?: return

    val impl = checkMethod.implementation ?: return
    val instructions = impl.instructions
    val call = RuntimeCallId.MIC_DURING_CALL_SHOULD_SUPPRESS_SILENCE
    if (instructions.any { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }) {
        return
    }
    val localCount = impl.registerCount - checkMethod.parameterTypes.size - 1
    if (localCount < 1) return

    checkMethod.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, ${cls.type}->${contextField.name}:Landroid/content/Context;
            ${RuntimeCallEmitter.invoke(call, "v0")}
            move-result v0
            if-eqz v0, :pixelboard_silence_continue
            return-void
        """.trimIndent(),
        ExternalLabel("pixelboard_silence_continue", instructions.first()),
    )
}

private fun BytecodePatchContext.patchMicrophoneInputStream() {
    val cls = mutableClassDefByOrNull { classDef ->
        classDef.methods.any { it.hasStringConstants(MICROPHONE_INPUT_STREAM_TAG) }
    } ?: return
    val initMethod = cls.methods.firstOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes.isEmpty() &&
            method.implementation?.instructions?.any { it.isMethodReference(AUDIO_RECORD_INIT) } == true
    } ?: return

    val impl = initMethod.implementation ?: return
    val instructions = impl.instructions
    val call = RuntimeCallId.MIC_DURING_CALL_CREATE_AUDIO_RECORD
    if (instructions.any { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }) {
        return
    }

    val initIdx = instructions.indexOfFirst { it.isMethodReference(AUDIO_RECORD_INIT) }
    if (initIdx < 0) return
    val regs = instructions[initIdx].invokeRegisters(AUDIO_RECORD_INIT) ?: return
    if (regs.size != 6) return
    val targetReg = regs[0]
    val argRegs = regs.drop(1)
    if (targetReg >= 16 || argRegs.any { it >= 16 }) return

    val newInstanceIdx = (initIdx - 1 downTo 0).firstOrNull { idx ->
        val inst = instructions[idx]
        inst is OneRegisterInstruction &&
            inst.registerA == targetReg &&
            ((inst as? ReferenceInstruction)?.reference as? TypeReference)?.type == AUDIO_RECORD_TYPE
    } ?: return

    val argExpr = argRegs.joinToString(", ") { "v$it" }
    initMethod.replaceInstruction(
        initIdx,
        RuntimeCallEmitter.invoke(call, argExpr),
    )
    initMethod.addInstructions(
        initIdx + 1,
        "move-result-object v$targetReg",
    )
    initMethod.replaceInstruction(newInstanceIdx, "nop")
}
