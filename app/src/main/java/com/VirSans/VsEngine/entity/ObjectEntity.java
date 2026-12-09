package com.VirSans.VsEngine.entity;

import java.util.List;

public class ObjectEntity extends Entity {
    public enum ObjectType { DECORATION, PICKUP, INTERACTABLE }

    public ObjectType type;
    public boolean collected = false;
    public boolean pushable = false;

    public ObjectEntity(String id, double x, double y, ObjectType type, boolean solid, int color) {
        super(id, x, y, color);
        this.type = type;
        this.solid = solid;
    }

    @Override
    public void update(float dt, int[][] worldMap, List<Entity> entities) {
    }

    public boolean tryPush(double pushX, double pushY, int[][] worldMap, List<Entity> entities) {
        if (!pushable || worldMap == null || worldMap.length == 0) return false;

        double nextX = x + pushX;
        double nextY = y + pushY;
        double padX = pushX > 0 ? radius : -radius;
        double padY = pushY > 0 ? radius : -radius;

        int curX = (int) x;
        int curY = (int) y;
        int checkX = (int) (nextX + padX);
        int checkY = (int) (nextY + padY);

        boolean moved = false;
        if (checkX >= 0 && checkX < worldMap.length && curY >= 0 && curY < worldMap[checkX].length) {
            if (worldMap[checkX][curY] == 0 && !collidesWithEntity(nextX, y, entities)) {
                x = nextX;
                curX = (int) x;
                moved = true;
            }
        }
        if (curX >= 0 && curX < worldMap.length && checkY >= 0 && checkY < worldMap[curX].length) {
            if (worldMap[curX][checkY] == 0 && !collidesWithEntity(x, nextY, entities)) {
                y = nextY;
                moved = true;
            }
        }
        return moved;
    }


    private boolean collidesWithEntity(double testX, double testY, List<Entity> entities) {
        if (entities == null) return false;
        for (Entity other : entities) {
            if (other == this || !other.active || !other.solid) continue;
            if (Math.hypot(testX - other.x, testY - other.y) < (radius + other.radius)) {
                return true;
            }
        }
        return false;
    }

    public void onInteract(ActiveEntity actor) {
        if (type == ObjectType.PICKUP && !collected) {
            collected = true;
            active = false;
        }
    }

    public ObjectEntity copyAt(double spawnX, double spawnY) {
        ObjectEntity copy = new ObjectEntity(id, spawnX, spawnY, type, solid, color);
        copy.pushable = this.pushable;
        copy.radius = this.radius;
        return copy;
    }
}
