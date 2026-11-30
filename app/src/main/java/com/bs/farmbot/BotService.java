package com.bs.farmbot;

import android.app.*;
import android.content.Intent;
import android.graphics.*;
import android.hardware.display.*;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.*;
import android.os.*;
import android.view.*;

public class BotService extends Service {
    private MediaProjection proj;
    private ImageReader reader;
    private Bitmap bmp;
    private BotBrain brain;
    private boolean running = true;
    private int W, H, dpi;
    private OverlayView overlay;

    @Override public int onStartCommand(Intent it, int fl, int id) {
        int code = it.getIntExtra("code", -1);
        Intent data = it.getParcelableExtra("data");

        NotificationChannel ch = new NotificationChannel("bot", "FarmBot",
                NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
        startForeground(1, new Notification.Builder(this, "bot")
                .setContentTitle("FarmBot идёт").setSmallIcon(android.R.drawable.ic_menu_compass)
                .build());

        DisplayMetrics dm = getResources().getDisplayMetrics();
        W = dm.widthPixels; H = dm.heightPixels; dpi = dm.densityDpi;

        proj = ((MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE))
                .getMediaProjection(code, data);
        reader = ImageReader.newInstance(W, H, PixelFormat.RGBA_8888, 2);
        proj.createVirtualDisplay("bot", W, H, dpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                reader.getSurface(), null, null);

        StateDetector sd = new StateDetector(W, H, null, null, null);
        brain = new BotBrain(sd, W, H);

        overlay = new OverlayView(this, brain);
        WindowManager wm = getSystemService(WindowManager.class);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        wm.addView(overlay, lp);

        Handler h = new Handler(Looper.getMainLooper());
        reader.setOnImageAvailableListener(r -> {
            if (!running) return;
            Image img = r.acquireLatestImage();
            if (img == null) return;
            Image.Plane p = img.getPlanes()[0];
            int stride = p.getRowStride();
            byte[] bytes = new byte[p.getBuffer().remaining()];
            p.getBuffer().get(bytes);
            img.close();

            if (bmp == null) bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
            bmp.copyPixelsFromBuffer(java.nio.ByteBuffer.wrap(bytes));
            brain.tick(bmp);
            overlay.postInvalidateOnAnimation();
        }, h);

        return START_STICKY;
    }

    @Override public void onDestroy() { running = false; super.onDestroy(); }
    @Override public IBinder onBind(Intent i) { return null; }
}
