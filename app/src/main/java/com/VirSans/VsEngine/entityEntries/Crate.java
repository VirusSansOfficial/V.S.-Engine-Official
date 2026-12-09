package com.VirSans.VsEngine.entityEntries;

import android.graphics.Color;
import com.VirSans.VsEngine.entity.ObjectEntity;

public class Crate extends ObjectEntity {
    public Crate(double x, double y) {
        super("crate", x, y, ObjectType.DECORATION, true, Color.rgb(175, 115, 50));
        this.radius = 0.28;
        this.pushable = true;
    }

    @Override
    public ObjectEntity copyAt(double spawnX, double spawnY) {
        return new Crate(spawnX, spawnY);
    }
}
