package com.VirSans.VsEngine.graphics;

public class SpriteAnimator {
    public enum Mode { LOOP, ONCE, PING_PONG, STATIC }

    public Mode mode = Mode.LOOP;
    public float fps = 6.0f;
    private float timer = 0f;
    private int currentFrame = 0;
    private int pingPongDir = 1;

    public void update(float dt, int totalFrames) {
        if (totalFrames <= 1 || mode == Mode.STATIC) {
            currentFrame = 0;
            return;
        }

        timer += dt;
        float frameDuration = 1.0f / Math.max(0.1f, fps);

        while (timer >= frameDuration) {
            timer -= frameDuration;
            advanceFrame(totalFrames);
        }
    }

    private void advanceFrame(int totalFrames) {
        if (mode == Mode.LOOP) {
            currentFrame = (currentFrame + 1) % totalFrames;
        } else if (mode == Mode.ONCE) {
            if (currentFrame < totalFrames - 1) {
                currentFrame++;
            }
        } else if (mode == Mode.PING_PONG) {
            currentFrame += pingPongDir;
            if (currentFrame >= totalFrames - 1) {
                currentFrame = totalFrames - 1;
                pingPongDir = -1;
            } else if (currentFrame <= 0) {
                currentFrame = 0;
                pingPongDir = 1;
            }
        }
    }

    public int getFrameIndex(int totalFrames) {
        if (totalFrames <= 1) return 0;
        return Math.max(0, Math.min(totalFrames - 1, currentFrame));
    }

    public void reset() {
        timer = 0f;
        currentFrame = 0;
        pingPongDir = 1;
    }
}
