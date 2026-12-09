package com.VirSans.VsEngine; // Replace with your actual package name

import android.graphics.Canvas;
import android.view.SurfaceHolder;

public class GameLoop extends Thread {
    private final SurfaceHolder surfaceHolder;
    private final EngineView engineView;
    private boolean running = false;

    public GameLoop(SurfaceHolder surfaceHolder, EngineView engineView) {
        this.surfaceHolder = surfaceHolder;
        this.engineView = engineView;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();

        while (running) {
            long now = System.nanoTime();
            float dt = (now - lastTime) / 1_000_000_000.0f;
            lastTime = now;

            // Clamp dt to prevent huge physics jumps if the phone lags
            if (dt > 0.05f) dt = 0.05f;

            engineView.update(dt);

            Canvas canvas = null;
            try {
                canvas = surfaceHolder.lockCanvas();
                if (canvas != null) {
                    synchronized (surfaceHolder) {
                        engineView.render(canvas);
                    }
                }
            } finally {
                if (canvas != null) {
                    surfaceHolder.unlockCanvasAndPost(canvas);
                }
            }
        }
    }
}
