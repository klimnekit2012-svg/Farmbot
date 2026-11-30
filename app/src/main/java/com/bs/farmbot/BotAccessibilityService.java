package com.bs.farmbot;

import android.accessibilityservice.*;
import android.accessibilityservice.GestureDescription.*;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;

public class BotAccessibilityService extends AccessibilityService {
    private static BotAccessibilityService INSTANCE;

    @Override protected void onServiceConnected() { INSTANCE = this; }
    public static BotAccessibilityService get() { return INSTANCE; }
    public static boolean ready() { return INSTANCE != null; }

    public void tap(float x, float y) {
        Path p = new Path(); p.moveTo(x, y);
        GestureDescription g = new GestureDescription.Builder()
                .addStroke(new StrokeDescription(p, 0, 50)).build();
        dispatchGesture(g, null, null);
    }

    public void swipe(float x1, float y1, float x2, float y2, long ms) {
        Path p = new Path(); p.moveTo(x1, y1); p.lineTo(x2, y2);
        GestureDescription g = new GestureDescription.Builder()
                .addStroke(new StrokeDescription(p, 0, ms)).build();
        dispatchGesture(g, null, null);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}
}
