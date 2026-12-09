package com.instodia.pixelboard.extension.advancedvoice;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.accessibility.AccessibilityManager;
import android.widget.Toast;

import java.util.List;

import com.instodia.pixelboard.extension.accessibility.PixelBoardAccessibilityService;

/**
 * Runtime state and bytecode-hook helpers for "Enable mic during call".
 */
public final class MicDuringCallRuntime {
    private static final String TAG = "PixelBoardMicCall";
    private static final String PREFS_NAME = "pixelboard_mic_during_call";
    private static final String KEY_ENABLED = "enable_mic_during_call";

    private MicDuringCallRuntime() {
    }

    public static boolean isEnabled(Context context) {
        if (context == null) {
            return false;
        }
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) {
            return;
        }
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public static boolean isAccessibilityServiceEnabled(Context context) {
        if (context == null) {
            return false;
        }
        Context appContext = context.getApplicationContext();
        String expectedFlat = new ComponentName(
                appContext, PixelBoardAccessibilityService.class).flattenToString();
        String expectedShort = new ComponentName(
                appContext.getPackageName(),
                PixelBoardAccessibilityService.class.getName()).flattenToShortString();

        try {
            AccessibilityManager am = (AccessibilityManager) appContext.getSystemService(
                    Context.ACCESSIBILITY_SERVICE);
            if (am != null) {
                List<AccessibilityServiceInfo> enabledServices =
                        am.getEnabledAccessibilityServiceList(
                                AccessibilityServiceInfo.FEEDBACK_ALL_MASK);
                if (enabledServices != null) {
                    for (AccessibilityServiceInfo info : enabledServices) {
                        String id = info.getId();
                        if (expectedFlat.equals(id) || expectedShort.equals(id)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        try {
            String setting = Settings.Secure.getString(
                    appContext.getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (!TextUtils.isEmpty(setting)) {
                TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
                splitter.setString(setting);
                while (splitter.hasNext()) {
                    String component = splitter.next();
                    if (expectedFlat.equalsIgnoreCase(component)
                            || expectedShort.equalsIgnoreCase(component)) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean shouldBypassCallCheck(Context context) {
        return context != null
                && isEnabled(context)
                && isAccessibilityServiceEnabled(context);
    }

    public static boolean isInCallMode(Context context) {
        if (context == null) {
            return false;
        }
        try {
            AudioManager audioManager = (AudioManager) context.getApplicationContext()
                    .getSystemService(Context.AUDIO_SERVICE);
            if (audioManager == null) {
                return false;
            }
            int mode = audioManager.getMode();
            return mode == AudioManager.MODE_IN_CALL
                    || mode == AudioManager.MODE_IN_COMMUNICATION;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Called by AudioFocusHandler.d(Runnable) hook.
     * When mic-during-call is active and the device is in a call, skips
     * AudioManager.requestAudioFocus / setCommunicationDevice, runs the
     * recognition callback directly, and returns true so Gboard never
     * emits AUDIO_FOCUS_FAILURE ("Microphone already in use").
     */
    public static boolean maybeHandleAudioFocusDuringCall(Context context, Runnable onGranted) {
        if (!isInCallMode(context)) {
            return false;
        }
        if (!shouldBypassCallCheck(context)) {
            showEnableMicPromptToast(context);
            return false;
        }
        Log.i(TAG, "Skipping Gboard AudioFocus request during active call.");
        if (onGranted != null) {
            onGranted.run();
        }
        return true;
    }

    private static void showEnableMicPromptToast(Context context) {
        if (context == null) {
            return;
        }
        Context appContext = context.getApplicationContext();
        Runnable show = () -> Toast.makeText(
                appContext,
                "Please Enable Mic During Call feature in your PixelBoard Pro setting",
                Toast.LENGTH_LONG
        ).show();
        if (Looper.myLooper() == Looper.getMainLooper()) {
            show.run();
        } else {
            new Handler(Looper.getMainLooper()).post(show);
        }
    }

    /**
     * Called by AudioSilenceMonitor.a(List) hook.
     */
    public static boolean shouldSuppressSilenceAbort(Context context) {
        return shouldBypassCallCheck(context);
    }

    /**
     * Called by MicrophoneInputStream (<init>) hook.
     * Tries VOICE_RECOGNITION (6) first and falls back to MIC (1) if
     * VOICE_RECOGNITION fails to initialize during a call.
     */
    public static AudioRecord createAudioRecord(
            int audioSource,
            int sampleRateInHz,
            int channelConfig,
            int audioFormat,
            int bufferSizeInBytes) {
        AudioRecord primary = new AudioRecord(
                audioSource, sampleRateInHz, channelConfig, audioFormat, bufferSizeInBytes);
        if (primary.getState() == AudioRecord.STATE_INITIALIZED) {
            return primary;
        }
        primary.release();
        if (audioSource != MediaRecorder.AudioSource.MIC) {
            Log.w(TAG, "Primary AudioRecord source " + audioSource
                    + " failed to initialize; falling back to MIC.");
            return new AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRateInHz,
                    channelConfig,
                    audioFormat,
                    bufferSizeInBytes);
        }
        return new AudioRecord(
                audioSource, sampleRateInHz, channelConfig, audioFormat, bufferSizeInBytes);
    }
}
