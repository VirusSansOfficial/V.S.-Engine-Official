package com.VirSans.VsEngine;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

public class Settings {
    public boolean visible = false;
    public boolean showDevTab = true;

    public enum Tab { VISUAL, CONTROLS, AUDIO, DEV }
    private Tab activeTab = Tab.VISUAL;

    // Visual tab variables
    public float sensitivityX = 0.005f;
    public float sensitivityY = 0.005f;

    // Audio tab variables (0.0 to 1.0)
    public float masterVolume = 0.80f;

    // Dev / Engine variables
    public int rayStep = 4;
    public boolean showHudStats = true;

    // Layout rects
    private final RectF windowRect = new RectF();
    private final RectF[] tabRects = new RectF[] {
        new RectF(), new RectF(), new RectF(), new RectF()
    };
    private final String[] tabNames = { "VISUAL", "CONTROLS", "AUDIO", "DEV" };

    // Interactive control hitboxes
    private final RectF sensXBar = new RectF();
    private final RectF sensYBar = new RectF();
    private final RectF volumeBar = new RectF();
    private final RectF rayStepBtn = new RectF();
    private final RectF hudToggleBtn = new RectF();
    private final RectF consoleBtn = new RectF();
    private final RectF backBtn = new RectF();

    private int draggingSlider = 0;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public interface SettingsListener {
        void onOpenConsole();
        void onCloseSettings();
    }

    public Settings() {
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
    }

    public void open(boolean allowDevTab) {
        this.showDevTab = allowDevTab;
        if (!allowDevTab && activeTab == Tab.DEV) {
            activeTab = Tab.VISUAL;
        }
        this.visible = true;
    }

    public void render(Canvas canvas, int w, int h) {
        if (!visible) return;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(180, 0, 0, 0));
        canvas.drawRect(0, 0, w, h, paint);

        float winW = Math.min(820f, w * 0.88f);
        float winH = Math.min(540f, h * 0.86f);
        float left = (w - winW) / 2f;
        float top = (h - winH) / 2f;
        windowRect.set(left, top, left + winW, top + winH);

        paint.setColor(Color.rgb(42, 45, 48));
        canvas.drawRect(windowRect, paint);

        borderPaint.setColor(Color.rgb(110, 115, 120));
        canvas.drawRect(windowRect, borderPaint);

        textPaint.setColor(Color.rgb(220, 225, 230));
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setTextSize(30f);
        canvas.drawText("OPTIONS", left + 24f, top + 38f, textPaint);

        int tabCount = showDevTab ? 4 : 3;
        float tabTop = top + 54f;
        float tabH = 48f;
        float tabW = (winW - 48f) / tabCount;
        Tab[] tabs = Tab.values();

        for (int i = 0; i < tabCount; i++) {
            float tLeft = left + 24f + i * tabW;
            tabRects[i].set(tLeft, tabTop, tLeft + tabW - 4f, tabTop + tabH);

            boolean selected = (tabs[i] == activeTab);
            paint.setColor(selected ? Color.rgb(62, 66, 70) : Color.rgb(32, 34, 37));
            canvas.drawRect(tabRects[i], paint);

            borderPaint.setColor(selected ? Color.rgb(180, 185, 190) : Color.rgb(75, 80, 85));
            canvas.drawRect(tabRects[i], borderPaint);

            textPaint.setColor(selected ? Color.rgb(255, 210, 80) : Color.rgb(190, 195, 200));
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(24f);
            float ty = tabRects[i].centerY() - (textPaint.descent() + textPaint.ascent()) / 2f;
            canvas.drawText(tabNames[i], tabRects[i].centerX(), ty, textPaint);
        }

        float panelTop = tabTop + tabH;
        float panelBottom = top + winH - 76f;
        RectF contentRect = new RectF(left + 24f, panelTop, left + winW - 24f, panelBottom);
        paint.setColor(Color.rgb(62, 66, 70));
        canvas.drawRect(contentRect, paint);
        borderPaint.setColor(Color.rgb(110, 115, 120));
        canvas.drawRect(contentRect, borderPaint);

        float cLeft = contentRect.left + 28f;
        float cRight = contentRect.right - 28f;
        float cTop = contentRect.top + 36f;

        if (activeTab == Tab.VISUAL) {
            float normX = (sensitivityX - 0.001f) / (0.020f - 0.001f);
            drawSlider(canvas, "Horizontal Sensitivity (X)", String.format("%.3f", sensitivityX), normX, cLeft, cRight, cTop, sensXBar);

            float normY = (sensitivityY - 0.001f) / (0.020f - 0.001f);
            drawSlider(canvas, "Vertical Sensitivity (Y)", String.format("%.3f", sensitivityY), normY, cLeft, cRight, cTop + 115f, sensYBar);

        } else if (activeTab == Tab.CONTROLS) {
            textPaint.setColor(Color.rgb(175, 180, 185));
            textPaint.setTextAlign(Paint.Align.LEFT);
            textPaint.setTextSize(26f);
            canvas.drawText("No keybinds or touch layout options configured yet.", cLeft, cTop + 20f, textPaint);

        } else if (activeTab == Tab.AUDIO) {
            int pct = Math.round(masterVolume * 100f);
            drawSlider(canvas, "Master Volume", pct + "%", masterVolume, cLeft, cRight, cTop, volumeBar);

        } else if (activeTab == Tab.DEV && showDevTab) {
            rayStepBtn.set(cLeft, cTop, cRight, cTop + 62f);
            drawSourceButton(canvas, rayStepBtn, "Ray Step Quality: " + rayStep + "px");

            hudToggleBtn.set(cLeft, cTop + 80f, cRight, cTop + 142f);
            drawSourceButton(canvas, hudToggleBtn, "Debug HUD Overlay: " + (showHudStats ? "ENABLED" : "DISABLED"));

            consoleBtn.set(cLeft, cTop + 160f, cRight, cTop + 222f);
            drawSourceButton(canvas, consoleBtn, "OPEN DEVELOPER CONSOLE");
        }

        float btnW = 160f;
        backBtn.set(left + winW - 24f - btnW, top + winH - 62f, left + winW - 24f, top + winH - 14f);
        drawSourceButton(canvas, backBtn, "OK");
    }

    private void drawSlider(Canvas canvas, String label, String valueText, float norm, float left, float right, float top, RectF outBarRect) {
        norm = Math.max(0f, Math.min(1f, norm));

        textPaint.setColor(Color.rgb(225, 230, 235));
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setTextSize(25f);
        canvas.drawText(label, left, top, textPaint);

        textPaint.setTextAlign(Paint.Align.RIGHT);
        textPaint.setColor(Color.rgb(255, 210, 80));
        canvas.drawText(valueText, right, top, textPaint);

        float barTop = top + 18f;
        float barH = 34f;
        outBarRect.set(left, barTop, right, barTop + barH);

        paint.setColor(Color.rgb(28, 30, 33));
        canvas.drawRect(outBarRect, paint);
        borderPaint.setColor(Color.rgb(95, 100, 105));
        canvas.drawRect(outBarRect, borderPaint);

        float fillRight = left + (right - left) * norm;
        paint.setColor(Color.rgb(190, 145, 45));
        canvas.drawRect(left + 2f, barTop + 2f, Math.max(left + 2f, fillRight - 2f), barTop + barH - 2f, paint);

        paint.setColor(Color.rgb(220, 225, 230));
        canvas.drawRect(fillRight - 6f, barTop - 4f, fillRight + 6f, barTop + barH + 4f, paint);
    }

    private void drawSourceButton(Canvas canvas, RectF rect, String label) {
        paint.setColor(Color.rgb(75, 80, 86));
        canvas.drawRect(rect, paint);
        borderPaint.setColor(Color.rgb(130, 135, 140));
        canvas.drawRect(rect, borderPaint);

        textPaint.setColor(Color.rgb(235, 240, 245));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(25f);
        float ty = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(label, rect.centerX(), ty, textPaint);
    }

    public boolean handleTouch(int action, float x, float y, SettingsListener listener) {
        if (!visible) return false;

        if (draggingSlider != 0) {
            if (action == 2) {
                updateSliderFromX(draggingSlider, x);
                return true;
            } else if (action == 1 || action == 3) {
                draggingSlider = 0;
                return true;
            }
        }

        if (action == 0) {
            int tabCount = showDevTab ? 4 : 3;
            Tab[] tabs = Tab.values();
            for (int i = 0; i < tabCount; i++) {
                if (tabRects[i].contains(x, y)) {
                    activeTab = tabs[i];
                    return true;
                }
            }

            if (activeTab == Tab.VISUAL) {
                if (isNearBar(sensXBar, x, y)) {
                    draggingSlider = 1;
                    updateSliderFromX(1, x);
                    return true;
                }
                if (isNearBar(sensYBar, x, y)) {
                    draggingSlider = 2;
                    updateSliderFromX(2, x);
                    return true;
                }
            } else if (activeTab == Tab.AUDIO) {
                if (isNearBar(volumeBar, x, y)) {
                    draggingSlider = 3;
                    updateSliderFromX(3, x);
                    return true;
                }
            } else if (activeTab == Tab.DEV && showDevTab) {
                if (rayStepBtn.contains(x, y)) {
                    rayStep = (rayStep == 4) ? 2 : (rayStep == 2 ? 6 : 4);
                    return true;
                }
                if (hudToggleBtn.contains(x, y)) {
                    showHudStats = !showHudStats;
                    return true;
                }
                if (consoleBtn.contains(x, y)) {
                    if (listener != null) listener.onOpenConsole();
                    return true;
                }
            }

            if (backBtn.contains(x, y)) {
                visible = false;
                draggingSlider = 0;
                if (listener != null) listener.onCloseSettings();
                return true;
            }
        }
        return true;
    }

    private boolean isNearBar(RectF bar, float x, float y) {
        return x >= bar.left - 20f && x <= bar.right + 20f && y >= bar.top - 20f && y <= bar.bottom + 20f;
    }

    private void updateSliderFromX(int sliderId, float x) {
        RectF bar = (sliderId == 1) ? sensXBar : (sliderId == 2 ? sensYBar : volumeBar);
        if (bar.width() <= 0) return;
        float norm = Math.max(0f, Math.min(1f, (x - bar.left) / bar.width()));

        if (sliderId == 1) {
            sensitivityX = 0.001f + norm * (0.020f - 0.001f);
        } else if (sliderId == 2) {
            sensitivityY = 0.001f + norm * (0.020f - 0.001f);
        } else if (sliderId == 3) {
            masterVolume = norm;
        }
    }
}
