package com.instodia.pixelboard.extension.accessibility;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.view.accessibility.AccessibilityEvent;

/**
 * Minimal AccessibilityService used solely to obtain Android's concurrent
 * audio capture exemption while voice typing during an active call.
 */
public final class PixelBoardAccessibilityService extends AccessibilityService {
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Intentionally empty: does not inspect screen content or keystrokes.
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        info.eventTypes = 0;
        info.flags = 0;
        setServiceInfo(info);
    }
}
