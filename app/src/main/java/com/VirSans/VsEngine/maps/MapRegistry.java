package com.VirSans.VsEngine.maps;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MapRegistry {
    private static final Map<String, MapData> maps = new LinkedHashMap<>();

    static {
        registerDefaultMaps();
    }

    public static void register(MapData map) {
        maps.put(map.id.toLowerCase(), map);
    }

    public static MapData get(String id) {
        if (id == null) return null;
        return maps.get(id.toLowerCase());
    }

    public static List<MapData> getAll() {
        return new ArrayList<>(maps.values());
    }

    private static void registerDefaultMaps() {
        // Map 1: Original test corridor
        int[][] corridorGrid = {
            {1,1,1,1,1,1,1,1,1,1,1,1},
            {1,0,0,0,0,0,0,0,0,0,0,1},
            {1,0,2,2,0,0,0,2,0,0,0,1},
            {1,0,2,0,0,0,0,2,0,0,0,1},
            {1,0,0,0,0,1,0,0,0,2,0,1},
            {1,0,0,0,0,1,0,0,0,0,0,1},
            {1,0,2,0,0,0,0,1,1,0,0,1},
            {1,0,0,0,0,0,0,0,0,0,0,1},
            {1,1,1,1,1,1,1,1,1,1,1,1}
        };
        MapData map1 = new MapData("corridor", "Test Corridor", corridorGrid, 1.5, 1.5)
            .addSpawn("crate", 3.5, 1.5)
            .addSpawn("walker", 6.5, 3.5);
        register(map1);

        // Map 2: Larger warehouse room with pillars and multiple entities
        int[][] warehouseGrid = {
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1},
            {1,0,0,0,0,0,0,0,0,0,0,0,0,1},
            {1,0,0,2,0,0,0,0,0,2,0,0,0,1},
            {1,0,0,0,0,0,1,1,0,0,0,0,0,1},
            {1,0,0,0,0,0,1,1,0,0,0,0,0,1},
            {1,0,0,2,0,0,0,0,0,2,0,0,0,1},
            {1,0,0,0,0,0,0,0,0,0,0,0,0,1},
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1}
        };
        MapData map2 = new MapData("warehouse", "Storage Bay", warehouseGrid, 1.5, 1.5)
            .addSpawn("crate", 3.5, 1.5)
            .addSpawn("crate", 4.5, 4.5)
            .addSpawn("walker", 4.5, 5.5)
            .addSpawn("walker", 4.5, 3.5);
        register(map2);
    }
}
