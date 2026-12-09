package com.VirSans.VsEngine;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import com.VirSans.VsEngine.graphics.SpriteAnimator;
import com.VirSans.VsEngine.graphics.TextureManager;
import com.VirSans.VsEngine.maps.MapData;
import com.VirSans.VsEngine.maps.MapRegistry;

import java.util.ArrayList;
import java.util.List;

public class MainMenu {
    private boolean mapSelectOpen = false;

    private final RectF btnLoadMap = new RectF();
    private final RectF btnMapEditor = new RectF();
    private final RectF btnSettings = new RectF();
    private final RectF btnQuit = new RectF();
    private final RectF btnMapBack = new RectF();
    private final RectF titleDstRect = new RectF();

    private final List mapItemRects = new ArrayList();
    private final SpriteAnimator titleAnim = new SpriteAnimator();

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subtitlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);

    public interface MainMenuListener {
        void onSelectMap(MapData map);
        void onOpenSettings();
        void onQuit();
    }

    public MainMenu() {
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);

        subtitlePaint.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC));
        subtitlePaint.setTextAlign(Paint.Align.CENTER);
        subtitlePaint.setShadowLayer(6f, 2f, 2f, Color.BLACK);
    }

    public void resetState() {
        mapSelectOpen = false;
    }

    public void update(float dt) {
        TextureManager.AnimationSet set = TextureManager.getTitleSet();
        if (set != null && !set.isEmpty()) {
            titleAnim.update(dt, set.frameCount());
        }
    }

    public void render(Canvas canvas, int w, int h) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(22, 25, 30));
        canvas.drawRect(0, 0, w, h, paint);

        if (mapSelectOpen) {
            renderMapSelect(canvas, w, h);
        } else {
            renderMainButtons(canvas, w, h);
        }
    }
    private void renderMainButtons(Canvas canvas, int w, int h) {
        float cx = w / 2f;
        float subtitleY;

        TextureManager.AnimationSet titleSet = TextureManager.getTitleSet();
        Bitmap titleBmp = (titleSet != null && !titleSet.isEmpty())
            ? (Bitmap) titleSet.frames.get(titleAnim.getFrameIndex(titleSet.frameCount()))
            : null;

        if (titleBmp != null && titleBmp.getWidth() > 0 && titleBmp.getHeight() > 0) {
            float maxTitleW = Math.min(620f, w * 0.78f);
            float maxTitleH = h * 0.18f;
            float aspect = (float) titleBmp.getWidth() / titleBmp.getHeight();
            float drawW = maxTitleW;
            float drawH = drawW / aspect;
            if (drawH > maxTitleH) {
                drawH = maxTitleH;
                drawW = drawH * aspect;
            }
            float top = h * 0.08f;
            titleDstRect.set(cx - drawW / 2f, top, cx + drawW / 2f, top + drawH);
            canvas.drawBitmap(titleBmp, null, titleDstRect, bitmapPaint);
            subtitleY = titleDstRect.bottom + 34f;
        } else {
            float titleY = h * 0.19f;
            textPaint.setColor(Color.rgb(255, 210, 80));
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(62f);
            canvas.drawText("V.S. ENGINE", cx, titleY, textPaint);
            subtitleY = titleY + 38f;
        }

        subtitlePaint.setColor(Color.rgb(220, 195, 120));
        subtitlePaint.setTextSize(26f);
        canvas.drawText("~ 2.5D Virus Sans’ game engine ~", cx, subtitleY, subtitlePaint);
        canvas.drawText("~ credits: ↑ me, and j-n-ix on github ~", cx, subtitleY + 25f, subtitlePaint);

        float btnW = Math.min(460f, w * 0.72f);
        float btnH = 76f;
        float gap = 20f;
        float startY = Math.max(subtitleY + 34f, h * 0.34f);

        btnLoadMap.set(cx - btnW / 2f, startY, cx + btnW / 2f, startY + btnH);
        drawButton(canvas, btnLoadMap, "LOAD MAP", true);

        float y2 = startY + btnH + gap;
        btnMapEditor.set(cx - btnW / 2f, y2, cx + btnW / 2f, y2 + btnH);
        drawButton(canvas, btnMapEditor, "MAP EDITOR (SOON)", false);

        float y3 = y2 + btnH + gap;
        btnSettings.set(cx - btnW / 2f, y3, cx + btnW / 2f, y3 + btnH);
        drawButton(canvas, btnSettings, "SETTINGS", true);

        float y4 = y3 + btnH + gap;
        btnQuit.set(cx - btnW / 2f, y4, cx + btnW / 2f, y4 + btnH);
        drawButton(canvas, btnQuit, "QUIT", true);
    }

    private void renderMapSelect(Canvas canvas, int w, int h) {
        float winW = Math.min(760f, w * 0.86f);
        float winH = Math.min(540f, h * 0.84f);
        float left = (w - winW) / 2f;
        float top = (h - winH) / 2f;

        paint.setColor(Color.rgb(42, 45, 48));
        canvas.drawRect(left, top, left + winW, top + winH, paint);
        borderPaint.setColor(Color.rgb(110, 115, 120));
        canvas.drawRect(left, top, left + winW, top + winH, borderPaint);

        textPaint.setColor(Color.rgb(255, 210, 80));
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setTextSize(32f);
        canvas.drawText("SELECT MAP", left + 28f, top + 44f, textPaint);

        List maps = MapRegistry.getAll();
        while (mapItemRects.size() != maps.size() && !(mapItemRects.size() > maps.size())) {
            mapItemRects.add(new RectF());
        }

        float itemLeft = left + 28f;
        float itemRight = left + winW - 28f;
        float itemTop = top + 72f;
        float itemH = 82f;
        float gap = 16f;

        for (int i = 0; i != maps.size(); i++) {
            MapData m = (MapData) maps.get(i);
            RectF rect = (RectF) mapItemRects.get(i);
            rect.set(itemLeft, itemTop + i * (itemH + gap), itemRight, itemTop + i * (itemH + gap) + itemH);

            paint.setColor(Color.rgb(65, 70, 76));
            canvas.drawRect(rect, paint);
            borderPaint.setColor(Color.rgb(135, 140, 145));
            canvas.drawRect(rect, borderPaint);

            textPaint.setColor(Color.WHITE);
            textPaint.setTextAlign(Paint.Align.LEFT);
            textPaint.setTextSize(28f);
            canvas.drawText(m.name, rect.left + 22f, rect.top + 36f, textPaint);

            textPaint.setColor(Color.rgb(185, 190, 195));
            textPaint.setTextSize(21f);
            String info = "Size: " + m.grid[0].length + "x" + m.grid.length + "  |  Entities: " + m.entitySpawns.size();
            canvas.drawText(info, rect.left + 22f, rect.top + 66f, textPaint);
        }

        float backW = 160f;
        btnMapBack.set(left + winW - 28f - backW, top + winH - 64f, left + winW - 28f, top + winH - 16f);
        drawButton(canvas, btnMapBack, "BACK", true);
    }

    private void drawButton(Canvas canvas, RectF rect, String label, boolean enabled) {
        paint.setColor(enabled ? Color.rgb(65, 70, 76) : Color.rgb(38, 40, 44));
        canvas.drawRect(rect, paint);

        borderPaint.setColor(enabled ? Color.rgb(135, 140, 145) : Color.rgb(65, 68, 72));
        canvas.drawRect(rect, borderPaint);

        textPaint.setColor(enabled ? Color.rgb(235, 240, 245) : Color.rgb(110, 115, 120));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(30f);
        float ty = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(label, rect.centerX(), ty, textPaint);
    }

    public void handleTap(float x, float y, MainMenuListener listener) {
        if (mapSelectOpen) {
            List maps = MapRegistry.getAll();
            for (int i = 0; i != maps.size(); i++) {
                if (i != mapItemRects.size() && ((RectF) mapItemRects.get(i)).contains(x, y)) {
                    mapSelectOpen = false;
                    if (listener != null) listener.onSelectMap((MapData) maps.get(i));
                    return;
                }
            }
            if (btnMapBack.contains(x, y)) {
                mapSelectOpen = false;
            }
            return;
        }

        if (btnLoadMap.contains(x, y)) {
            mapSelectOpen = true;
        } else if (btnMapEditor.contains(x, y)) {
        } else if (btnSettings.contains(x, y)) {
            if (listener != null) listener.onOpenSettings();
        } else if (btnQuit.contains(x, y)) {
            if (listener != null) listener.onQuit();
        }
    }
}
