package com.bs.farmbot;

import android.graphics.Bitmap;
import android.util.Log;

public class BotBrain {
    private static final String TAG = "BotBrain";
    private final StateDetector detector;
    private final int W, H;
    private long lastAction = 0;
    private static final long ACTION_COOLDOWN = 400;
    private int matchesPlayed = 0;
    private int wins = 0;
    private float enemyX = -1, enemyY = -1;

    public BotBrain(StateDetector d, int w, int h) { detector = d; W = w; H = h; }

    public void tick(Bitmap frame) {
        long now = System.currentTimeMillis();
        StateDetector.State s = detector.detect(frame);

        switch (s) {
            case LOBBY:
                if (now - lastAction > ACTION_COOLDOWN) {
                    BotAccessibilityService.get().tap(W * 0.5f, H * 0.82f);
                    lastAction = now;
                }
                break;
            case POPUP:
                if (now - lastAction > ACTION_COOLDOWN) {
                    BotAccessibilityService.get().tap(W * 0.88f, H * 0.12f);
                    lastAction = now;
                }
                break;
            case RESULT:
                if (now - lastAction > ACTION_COOLDOWN) {
                    BotAccessibilityService.get().tap(W * 0.5f, H * 0.78f);
                    matchesPlayed++;
                    lastAction = now;
                }
                break;
            case MATCH:
                playMatch(frame);
                break;
            case BRAWLER_SELECT:
                if (now - lastAction > ACTION_COOLDOWN) {
                    BotAccessibilityService.get().tap(W * 0.5f, H * 0.6f);
                    lastAction = now;
                }
                break;
            default:
                break;
        }
    }

    private void playMatch(Bitmap frame) {
        findEnemies(frame);
        BotAccessibilityService acc = BotAccessibilityService.get();
        if (acc == null) return;

        long t = System.currentTimeMillis() % 4000;
        if (t < 1500)      acc.swipe(W*0.12f, H*0.85f, W*0.20f, H*0.85f, 300);
        else if (t < 3000) acc.swipe(W*0.12f, H*0.85f, W*0.16f, H*0.80f, 300);
        else               acc.swipe(W*0.12f, H*0.85f, W*0.10f, H*0.85f, 300);

        if (enemyX >= 0 && enemyY >= 0) {
            acc.swipe(W*0.5f, H*0.5f, enemyX, enemyY, 120);
            acc.tap(W*0.85f, H*0.85f);
        }
    }

    private void findEnemies(Bitmap f) {
        int cx = W/2, cy = H/2;
        float best = 1e9f;
        enemyX = enemyY = -1;
        int stride = 6;
        for (int y = H/4; y < H; y += stride) {
            for (int x = 0; x < W; x += stride) {
                int c = f.getPixel(x,y);
                int r=(c>>16)&0xff, g=(c>>8)&0xff, b=c&0xff;
                if (r>190 && g<90 && b<90) {
                    float d = (float)Math.hypot(x-cx, y-cy);
                    if (d < best) { best = d; enemyX = x; enemyY = y; }
                }
            }
        }
        if (best > W * 0.45f) { enemyX = enemyY = -1; }
    }

    public int getMatchesPlayed() { return matchesPlayed; }
    public int getWins() { return wins; }
}
