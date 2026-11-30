package com.bs.farmbot;

import android.content.Context;
import android.graphics.*;
import android.view.View;

public class OverlayView extends View {
    private final BotBrain brain;
    private final Paint bg = new Paint(), fg = new Paint();

    public OverlayView(Context c, BotBrain b) {
        super(c); brain = b;
        bg.setColor(0xCC000000);
        fg.setColor(0xFFFFFFFF); fg.setTextSize(28f); fg.setAntiAlias(true);
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        c.drawRoundRect(0, 0, 300, 120, 16, 16, bg);
        c.drawText("Матчи: " + brain.getMatchesPlayed(), 20, 40, fg);
        c.drawText("Побед: " + brain.getWins(), 20, 80, fg);
    }
}
