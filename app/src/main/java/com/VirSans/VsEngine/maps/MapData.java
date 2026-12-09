package com.VirSans.VsEngine.maps;

import java.util.ArrayList;
import java.util.List;

public class MapData {
    public static class EntitySpawn {
        public String entityId;
        public double x;
        public double y;

        public EntitySpawn(String entityId, double x, double y) {
            this.entityId = entityId;
            this.x = x;
            this.y = y;
        }
    }

    public String id;
    public String name;
    public int[][] grid;
    public double playerStartX;
    public double playerStartY;
    public double playerDirX = 1.0;
    public double playerDirY = 0.0;
    public final List<EntitySpawn> entitySpawns = new ArrayList<>();

    public MapData(String id, String name, int[][] grid, double startX, double startY) {
        this.id = id;
        this.name = name;
        this.grid = grid;
        this.playerStartX = startX;
        this.playerStartY = startY;
    }

    public MapData addSpawn(String entityId, double x, double y) {
        entitySpawns.add(new EntitySpawn(entityId, x, y));
        return this;
    }

    public int[][] copyGrid() {
        int rows = grid.length;
        int cols = grid[0].length;
        int[][] copy = new int[rows][cols];
        for (int r = 0; r < rows; r++) {
            System.arraycopy(grid[r], 0, copy[r], 0, cols);
        }
        return copy;
    }
}
