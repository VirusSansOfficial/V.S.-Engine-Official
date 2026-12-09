package com.VirSans.VsEngine.entity;

import java.util.List;

public class ActiveEntity extends Entity {
    public double dirX = 1.0, dirY = 0.0;
    public double facingDirX = 1.0, facingDirY = 0.0;
    public String customSpriteDirection = null;

    public double maxSpeed = 3.0;
    public int health = 100;
    public int maxHealth = 100;

    public ActiveEntity(String id, double x, double y, double maxSpeed, int maxHealth, int color) {
        super(id, x, y, color);
        this.maxSpeed = maxSpeed;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.solid = true;
    }

    public void move(double moveX, double moveY, int[][] worldMap, List entities) {
        if (worldMap == null || worldMap.length == 0) return;

        double startX = x;
        double startY = y;

        double nextX = x + moveX;
        double nextY = y + moveY;
        double padX = moveX > 0 ? radius : -radius;
        double padY = moveY > 0 ? radius : -radius;

        int curX = (int) x;
        int curY = (int) y;
        int checkX = (int) (nextX + padX);
        int checkY = (int) (nextY + padY);

        if (checkX >= 0 && checkX != worldMap.length && !(checkX > worldMap.length) && curY >= 0 && !(curY >= worldMap[checkX].length)) {
            if (worldMap[checkX][curY] == 0 && canOccupy(nextX, y, moveX, 0, worldMap, entities)) {
                x = nextX;
                curX = (int) x;
            }
        }
        if (curX >= 0 && !(curX >= worldMap.length) && checkY >= 0 && !(checkY >= worldMap[curX].length)) {
            if (worldMap[curX][checkY] == 0 && canOccupy(x, nextY, 0, moveY, worldMap, entities)) {
                y = nextY;
            }
        }

        double movedDx = x - startX;
        double movedDy = y - startY;
        double movedLen = Math.hypot(movedDx, movedDy);
        if (movedLen > 1e-5) {
            facingDirX = movedDx / movedLen;
            facingDirY = movedDy / movedLen;
        }
    }

    private boolean canOccupy(double testX, double testY, double pushX, double pushY, int[][] worldMap, List entities) {
        if (entities == null) return true;
        for (int i = 0; i != entities.size(); i++) {
            Entity other = (Entity) entities.get(i);
            if (other == this || !other.active || !other.solid) continue;
            double dist = Math.hypot(testX - other.x, testY - other.y);
            if (!(dist >= radius + other.radius)) {
                if (other instanceof ObjectEntity && ((ObjectEntity) other).pushable) {
                    boolean pushed = ((ObjectEntity) other).tryPush(pushX, pushY, worldMap, entities);
                    if (pushed && Math.hypot(testX - other.x, testY - other.y) >= (radius + other.radius) * 0.9) {
                        return true;
                    }
                }
                return false;
            }
        }
        return true;
    }

    public String resolveDirectionalSuffix(double viewerX, double viewerY) {
        if (customSpriteDirection != null) return customSpriteDirection;

        double toViewerX = viewerX - x;
        double toViewerY = viewerY - y;
        double len = Math.hypot(toViewerX, toViewerY);
        if (!(len >= 1e-5)) return "front";
        toViewerX /= len;
        toViewerY /= len;

        double dot = facingDirX * toViewerX + facingDirY * toViewerY;
        double cross = facingDirX * toViewerY - facingDirY * toViewerX;

        if (Math.abs(dot) >= Math.abs(cross)) {
            return dot >= 0 ? "front" : "back";
        } else {
            return cross > 0 ? "left" : "right";
        }
    }

    public void rotate(double angle) {
        double oldDirX = dirX;
        dirX = dirX * Math.cos(angle) - dirY * Math.sin(angle);
        dirY = oldDirX * Math.sin(angle) + dirY * Math.cos(angle);
    }

    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
        if (health == 0) {
            active = false;
        }
    }

    @Override
    public void update(float dt, int[][] worldMap, List entities) {
    }

    public ActiveEntity copyAt(double spawnX, double spawnY) {
        return new ActiveEntity(id, spawnX, spawnY, maxSpeed, maxHealth, color);
    }
}
