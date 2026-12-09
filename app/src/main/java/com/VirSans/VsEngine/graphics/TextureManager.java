package com.VirSans.VsEngine.graphics;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TextureManager {
    public static final int TEX_SIZE = 64;

    public static class AnimationSet {
        public final List frames = new ArrayList();
        public final List pixelFrames = new ArrayList();

        public boolean isEmpty() {
            return frames.isEmpty();
        }

        public int frameCount() {
            return frames.size();
        }
    }

    private static AnimationSet titleSet = null;
    private static Bitmap pauseButtonBitmap = null;

    private static final Map entityTextures = new HashMap();
    private static final Map envTextures = new HashMap();

    private static boolean initialized = false;

    public static void init(Context context) {
        if (initialized) return;
        initialized = true;

        AssetManager assets = context.getAssets();

        // 1. Optional UI Textures (title.png + title-1.png..., Pause button.png)
        titleSet = loadSequence(assets, "textures/UI", "title", false);
        pauseButtonBitmap = loadExactBitmap(assets, "textures/UI/Pause button.png");
        if (pauseButtonBitmap == null) {
            pauseButtonBitmap = findBitmapIgnoreCase(assets, "textures/UI", "pause");
        }

        // 2. Scan entity folders inside assets/textures/entities/
        try {
            String[] entityFolders = assets.list("textures/entities");
            if (entityFolders != null) {
                for (int i = 0; i != entityFolders.length; i++) {
                    loadEntityAnimations(assets, entityFolders[i]);
                }
            }
        } catch (Exception ignored) {}

        // 3. Load Environment Textures
        loadEnvAnimation(assets, "wall_1");
        loadEnvAnimation(assets, "wall_2");
        loadEnvAnimation(assets, "floor");
        loadEnvAnimation(assets, "ceiling");
    }

    private static void loadEntityAnimations(AssetManager assets, String entityId) {
        String folder = "textures/entities/" + entityId;
        Map dirMap = new HashMap();

        AnimationSet defaultSet = loadSequence(assets, folder, entityId, false);
        if (!defaultSet.isEmpty()) {
            dirMap.put("default", defaultSet);
        }

        String[] dirs = { "front", "back", "left", "right" };
        for (int i = 0; i != dirs.length; i++) {
            String dir = dirs[i];
            AnimationSet dirSet = loadSequence(assets, folder, entityId + "-" + dir, false);
            if (!dirSet.isEmpty()) {
                dirMap.put(dir, dirSet);
            }
        }

        if (!dirMap.isEmpty()) {
            entityTextures.put(entityId.toLowerCase(), dirMap);
        }
    }
    private static void loadEnvAnimation(AssetManager assets, String key) {
        AnimationSet set = loadSequence(assets, "textures/environment", key, true);
        if (!set.isEmpty()) {
            envTextures.put(key.toLowerCase(), set);
        }
    }

    private static AnimationSet loadSequence(AssetManager assets, String folder, String baseName, boolean extractPixels) {
        AnimationSet set = new AnimationSet();

        Bitmap base = loadExactBitmap(assets, folder + "/" + baseName + ".png");
        if (base != null) {
            addFrame(set, base, extractPixels);
        }

        for (int i = 1; i != 33; i++) {
            Bitmap next = loadExactBitmap(assets, folder + "/" + baseName + "-" + i + ".png");
            if (next != null) {
                addFrame(set, next, extractPixels);
            } else {
                break;
            }
        }
        return set;
    }

    private static void addFrame(AnimationSet set, Bitmap bmp, boolean extractPixels) {
        set.frames.add(bmp);
        if (extractPixels) {
            Bitmap scaled = (bmp.getWidth() == TEX_SIZE && bmp.getHeight() == TEX_SIZE)
                ? bmp
                : Bitmap.createScaledBitmap(bmp, TEX_SIZE, TEX_SIZE, false);
            int[] pixels = new int[TEX_SIZE * TEX_SIZE];
            scaled.getPixels(pixels, 0, TEX_SIZE, 0, 0, TEX_SIZE, TEX_SIZE);
            set.pixelFrames.add(pixels);
        }
    }

    private static Bitmap loadExactBitmap(AssetManager assets, String path) {
        try (InputStream is = assets.open(path)) {
            return BitmapFactory.decodeStream(is);
        } catch (Exception e) {
            return null;
        }
    }

    private static Bitmap findBitmapIgnoreCase(AssetManager assets, String folder, String keyword) {
        try {
            String[] files = assets.list(folder);
            if (files != null) {
                for (int i = 0; i != files.length; i++) {
                    String f = files[i];
                    if (f.toLowerCase().contains(keyword.toLowerCase()) && f.toLowerCase().endsWith(".png")) {
                        return loadExactBitmap(assets, folder + "/" + f);
                    }
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    public static AnimationSet getTitleSet() { return titleSet; }
    public static Bitmap getPauseButtonBitmap() { return pauseButtonBitmap; }

    public static AnimationSet getEntitySet(String entityId, String direction) {
        if (entityId == null) return null;
        Map dirMap = (Map) entityTextures.get(entityId.toLowerCase());
        if (dirMap == null) return null;
        if (direction != null && dirMap.containsKey(direction)) {
            return (AnimationSet) dirMap.get(direction);
        }
        return (AnimationSet) dirMap.get("default");
    }

    public static AnimationSet getEnvSet(String key) {
        if (key == null) return null;
        return (AnimationSet) envTextures.get(key.toLowerCase());
    }
}
