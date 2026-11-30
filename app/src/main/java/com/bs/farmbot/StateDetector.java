package com.bs.farmbot;

import android.graphics.Bitmap;

public class StateDetector {
    public enum State { LOBBY, BRAWLER_SELECT, MATCH, RESULT, POPUP, UNKNOWN }

    private final int W, H;
    private final Bitmap btnPlay;
    private final Bitmap btnContinue;
    private final Bitmap btnClose;

    public StateDetector(int w, int h, Bitmap play, Bitmap cont, Bitmap close) {
        this.W = w; this.H = h;
        this.btnPlay = play; this.btnContinue = cont; this.btnClose = close;
    }

    public State detect(Bitmap frame) {
        if (findTemplate(frame, btnClose, 0.82f) != null) return State.POPUP;
        if (findTemplate(frame, btnContinue, 0.80f) != null) return State.RESULT;
        if (findTemplate(frame, btnPlay, 0.80f) != null) return State.LOBBY;
        if (isMatchHud(frame)) return State.MATCH;
        return State.UNKNOWN;
    }

    private boolean isMatchHud(Bitmap f) {
        int jx = W / 12, jy = H * 9 / 10;
        int sx = W * 11 / 12, sy = H * 9 / 10;
        int leftAvg  = avgRegion(f, jx, jy, 80, 80);
        int rightAvg = avgRegion(f, sx, sy, 80, 80);
        return brightness(leftAvg) < 90 && brightness(rightAvg) < 90;
    }

    public static class Hit { public int x, y; public float score;
        Hit(int x, int y, float s){this.x=x;this.y=y;this.score=s;} }

    public Hit findTemplate(Bitmap frame, Bitmap tpl, float thresh) {
        if (tpl == null) return null;
        int step = 8;
        int bw = tpl.getWidth(), bh = tpl.getHeight();
        float best = -2f; int bx = -1, by = -1;
        for (int y = 0; y + bh < frame.getHeight(); y += step)
            for (int x = 0; x + bw < frame.getWidth(); x += step) {
                float s = ncc(frame, tpl, x, y);
                if (s > best) { best = s; bx = x; by = y; }
            }
        if (best < thresh) return null;
        return new Hit(bx + bw/2, by + bh/2, best);
    }

    private float ncc(Bitmap f, Bitmap t, int ox, int oy) {
        int w = t.getWidth(), h = t.getHeight();
        long diff = 0;
        for (int y = 0; y < h; y += 4)
            for (int x = 0; x < w; x += 4) {
                int a = f.getPixel(ox + x, oy + y) & 0xffffff;
                int b = t.getPixel(x, y) & 0xffffff;
                diff += Math.abs(((a >> 16)&0xff) - ((b >> 16)&0xff));
                diff += Math.abs(((a >> 8)&0xff) - ((b >> 8)&0xff));
                diff += Math.abs((a & 0xff) - (b & 0xff));
            }
        long max = (long) (w/4) * (h/4) * 3 * 255;
        return 1f - (float) diff / max;
    }

    private int avgRegion(Bitmap f, int cx, int cy, int rw, int rh) {
        long r=0,g=0,b=0; int n=0;
        for (int y = cy - rh; y < cy + rh; y += 4)
            for (int x = cx - rw; x < cx + rw; x += 4) {
                if (x<0||y<0||x>=f.getWidth()||y>=f.getHeight()) continue;
                int c = f.getPixel(x,y);
                r += (c>>16)&0xff; g += (c>>8)&0xff; b += c&0xff; n++;
            }
        if (n==0) return 0;
        return (int)((r/n)<<16 | (g/n)<<8 | (b/n));
    }
    private static float brightness(int rgb) {
        int r=(rgb>>16)&0xff, g=(rgb>>8)&0xff, b=rgb&0xff;
        return 0.299f*r + 0.587f*g + 0.114f*b;
    }
}
