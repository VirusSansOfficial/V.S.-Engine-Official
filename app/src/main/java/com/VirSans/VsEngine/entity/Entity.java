package com.VirSans.VsEngine.entity;

import android.graphics.Bitmap;
import com.VirSans.VsEngine.graphics.SpriteAnimator;
import com.VirSans.VsEngine.graphics.TextureManager;
import java.util.List;

public abstract class Entity {
    public String id;
    public double x, y;
    public double radius = 0.25;
    public boolean solid = false;
    public boolean active = true;

    public int spriteId;
    public int color;
    public final SpriteAnimator animator = new SpriteAnimator();

    public Entity(String id, double x, double y, int color) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.color = color;
    }

    public void updateAnimation(float dt) {
        TextureManager.AnimationSet set = TextureManager.getEntitySet(id, getSpriteDirection());
        if (set != null) {
            animator.update(dt, set.frameCount());
        }
    }

    public String getSpriteDirection() {
        return "default";
    }

    public Bitmap getCurrentSprite() {
        TextureManager.AnimationSet set = TextureManager.getEntitySet(id, getSpriteDirection());
        if (set == null || set.isEmpty()) return null;
      return (Bitmap) set.frames.get(animator.getFrameIndex(set.frameCount()));
    }

    public abstract void update(float dt, int[][] worldMap, List<Entity> entities);
}
