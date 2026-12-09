package com.VirSans.VsEngine.entity;

import android.graphics.Color;
import java.util.List;

public class Player extends ActiveEntity {
    public double planeX = 0.0;
    public double planeY = 0.66;
    public double pitch = 0.0; // Vertical horizon offset in pixels

    public Player(double x, double y) {
        super("player", x, y, 3.8, 100, Color.CYAN);
        this.radius = 0.2;
    }

    public void moveWithInput(float forward, float strafe, float dt, int[][] worldMap, List<Entity> entities) {
        if (forward == 0f && strafe == 0f) return;

        double mag = Math.hypot(forward, strafe);
        double scale = mag > 1.0 ? (1.0 / mag) : 1.0;

        double step = maxSpeed * scale * dt;
        double moveX = (dirX * forward + planeX * strafe) * step;
        double moveY = (dirY * forward + planeY * strafe) * step;
        move(moveX, moveY, worldMap, entities);
    }

    @Override
    public void rotate(double angle) {
        super.rotate(angle);
        double oldPlaneX = planeX;
        planeX = planeX * Math.cos(angle) - planeY * Math.sin(angle);
        planeY = oldPlaneX * Math.sin(angle) + planeY * Math.cos(angle);
    }
	
    public void lookVertical(double deltaPixels, int screenHeight) {
        double maxPitch = screenHeight * 0.85;
        pitch = Math.max(-maxPitch, Math.min(maxPitch, pitch + deltaPixels));
    }
}
