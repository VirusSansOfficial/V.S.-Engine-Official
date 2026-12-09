package com.VirSans.VsEngine.entityEntries;

import android.graphics.Color;
import com.VirSans.VsEngine.entity.ActiveEntity;
import com.VirSans.VsEngine.entity.Entity;

import java.util.List;
import java.util.Random;

public class Walker extends ActiveEntity {
    private float turnTimer = 0f;
    private final Random rng = new Random();

    public Walker(double x, double y) {
        super("walker", x, y, 1.8, 60, Color.rgb(220, 50, 50));
        this.radius = 0.25;
        pickRandomDirection();
    }

    private void pickRandomDirection() {
        double angle = rng.nextDouble() * Math.PI * 2.0;
        dirX = Math.cos(angle);
        dirY = Math.sin(angle);
        turnTimer = 1.5f + rng.nextFloat() * 2.5f;
    }
	
    @Override
    public void update(float dt, int[][] worldMap, List entities) {
        turnTimer -= dt;

        double prevX = x;
        double prevY = y;
        move(dirX * maxSpeed * dt, dirY * maxSpeed * dt, worldMap, entities);

        boolean blocked = Math.hypot(x - prevX, y - prevY) < (maxSpeed * dt * 0.25);
        if (turnTimer <= 0f || blocked) {
            pickRandomDirection();
        }
    }

    @Override
    public ActiveEntity copyAt(double spawnX, double spawnY) {
        return new Walker(spawnX, spawnY);
    }
}
