package com.VirSans.VsEngine;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

import com.VirSans.VsEngine.graphics.TextureManager;

public class Pause {
    public boolean paused = false;

    private final RectF iconBounds = new RectF();
    private final RectF btnContinue = new RectF();
    private final RectF btnSettings = new RectF();
    private final RectF btnExtra = new RectF();

    private final Paint overlayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint btnPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);

    public interface PauseListener {
        void onContinue();
        void onOpenSettings();
        void onThirdButton();
    }

    public Pause(Context context) {
        TextureManager.init(context);
    }

    public void renderHudButton(Canvas canvas, int w) {
        if (paused) return;
        float size = 96f;
        float margin = 28f;
        iconBounds.set(w - size - margin, margin, w - margin, margin + size);

        Bitmap pauseIcon = TextureManager.getPauseButtonBitmap();
        if (pauseIcon != null) {
            canvas.drawBitmap(pauseIcon, null, iconBounds, bitmapPaint);
        } else {
            btnPaint.setColor(Color.argb(140, 20, 20, 30));
            canvas.drawRoundRect(iconBounds, 16f, 16f, btnPaint);
            btnPaint.setColor(Color.WHITE);
            canvas.drawRect(iconBounds.left + 28f, iconBounds.top + 22f, iconBounds.left + 42f, iconBounds.bottom - 22f, btnPaint);
            canvas.drawRect(iconBounds.right - 42f, iconBounds.top + 22f, iconBounds.right - 28f, iconBounds.bottom - 22f, btnPaint);
        }
    }

    public void renderMenu(Canvas canvas, int w, int h) {
        if (!paused) return;

        overlayPaint.setColor(Color.argb(185, 10, 12, 18));
        canvas.drawRect(0, 0, w, h, overlayPaint);

        float cx = w / 2f;
        float btnW = Math.min(440f, w * 0.7f);
        float btnH = 88f;
        float gap = 28f;
        float startY = h * 0.34f;

        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(54f);
        canvas.drawText("PAUSED", cx, startY - 50f, textPaint);

        btnContinue.set(cx - btnW / 2f, startY, cx + btnW / 2f, startY + btnH);
        drawButton(canvas, btnContinue, "CONTINUE", Color.rgb(40, 140, 90));

        float y2 = startY + btnH + gap;
        btnSettings.set(cx - btnW / 2f, y2, cx + btnW / 2f, y2 + btnH);
        drawButton(canvas, btnSettings, "SETTINGS", Color.rgb(50, 95, 150));

        float y3 = y2 + btnH + gap;
        btnExtra.set(cx - btnW / 2f, y3, cx + btnW / 2f, y3 + btnH);
        drawButton(canvas, btnExtra, "MAIN MENU", Color.rgb(140, 50, 50));
    }

    private void drawButton(Canvas canvas, RectF rect, String label, int color) {
        btnPaint.setColor(color);
        canvas.drawRoundRect(rect, 18f, 18f, btnPaint);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(34f);
        float textY = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(label, rect.centerX(), textY, textPaint);
    }

    public boolean handleHudTap(float x, float y) {
        if (!paused && iconBounds.contains(x, y)) {
            paused = true;
            return true;
        }
        return false;
    }

    public boolean handleMenuTap(float x, float y, PauseListener listener) {
        if (!paused) return false;

        if (btnContinue.contains(x, y)) {
            paused = false;
            if (listener != null) listener.onContinue();
            return true;
        }
        if (btnSettings.contains(x, y)) {
            if (listener != null) listener.onOpenSettings();
            return true;
        }
        if (btnExtra.contains(x, y)) {
            if (listener != null) listener.onThirdButton();
            return true;
        }
        return true;
    }
}
