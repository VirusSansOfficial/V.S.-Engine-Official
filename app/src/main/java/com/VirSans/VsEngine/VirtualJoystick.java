package com.VirSans.VsEngine;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;

public class VirtualJoystick {
    private float baseX, baseY;
    private float knobX, knobY;
    private final float outerRadius;
    private final float innerRadius;

    private volatile int activePointerId = -1;
    private volatile float outX = 0f; // -1 (strafe left) to +1 (strafe right)
    private volatile float outY = 0f; // -1 (forward) to +1 (backward)

    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public VirtualJoystick(float outerRadius, float innerRadius) {
        this.outerRadius = outerRadius;
        this.innerRadius = innerRadius;

        basePaint.setColor(Color.argb(90, 255, 255, 255));
        basePaint.setStyle(Paint.Style.FILL);

        knobPaint.setColor(Color.argb(190, 0, 220, 240));
        knobPaint.setStyle(Paint.Style.FILL);
    }

    public void setPosition(float x, float y) {
        this.baseX = x;
        this.baseY = y;
        if (activePointerId == -1) {
            this.knobX = x;
            this.knobY = y;
        }
    }

    public void handleTouch(MotionEvent event) {
        int action = event.getActionMasked();
        int index = event.getActionIndex();
        int pointerId = event.getPointerId(index);

        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (activePointerId == -1) {
                    float tx = event.getX(index);
                    float ty = event.getY(index);
                    // Generous 2x grab radius so thumb touches always connect
                    if (Math.hypot(tx - baseX, ty - baseY) <= outerRadius * 2.0f) {
                        activePointerId = pointerId;
                        updateKnob(tx, ty);
                    }
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (activePointerId != -1) {
                    int ptrIdx = event.findPointerIndex(activePointerId);
                    if (ptrIdx != -1) {
                        updateKnob(event.getX(ptrIdx), event.getY(ptrIdx));
                    }
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_CANCEL:
                if (pointerId == activePointerId) {
                    reset();
                }
                break;
        }
    }

    private void updateKnob(float touchX, float touchY) {
        float dx = touchX - baseX;
        float dy = touchY - baseY;
        float dist = (float) Math.hypot(dx, dy);

        if (dist > outerRadius) {
            dx = (dx / dist) * outerRadius;
            dy = (dy / dist) * outerRadius;
        }

        knobX = baseX + dx;
        knobY = baseY + dy;

        float normX = dx / outerRadius;
        float normY = dy / outerRadius;
        outX = Math.abs(normX) < 0.1f ? 0f : normX;
        outY = Math.abs(normY) < 0.1f ? 0f : normY;
    }

    public void reset() {
        activePointerId = -1;
        knobX = baseX;
        knobY = baseY;
        outX = 0f;
        outY = 0f;
    }

    public void render(Canvas canvas) {
        canvas.drawCircle(baseX, baseY, outerRadius, basePaint);
        canvas.drawCircle(knobX, knobY, innerRadius, knobPaint);
    }

    public float getHorizontal() { return outX; }
    public float getVertical() { return outY; }

    public boolean ownsPointer(int pointerId) {
        return activePointerId != -1 && activePointerId == pointerId;
    }
}
