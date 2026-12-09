// Entity class system, main file

package com.VirSans.VsEngine.entity;

import com.VirSans.VsEngine.entityEntries.Crate;
import com.VirSans.VsEngine.entityEntries.Walker;

import java.util.HashMap;
import java.util.Map;

public class EntityRegistry {
    private static final Map<String, Entity> templates = new HashMap<>();

    static {
        register(new Crate(0, 0));
        register(new Walker(0, 0));
    }

    public static void register(Entity template) {
        templates.put(template.id.toLowerCase(), template);
    }

    public static Entity spawn(String id, double x, double y) {
        if (id == null) return null;
        Entity template = templates.get(id.toLowerCase());
        if (template instanceof ObjectEntity) {
            return ((ObjectEntity) template).copyAt(x, y);
        } else if (template instanceof ActiveEntity) {
            return ((ActiveEntity) template).copyAt(x, y);
        }
        return null;
    }

    public static String getRegisteredIds() {
        return String.join(", ", templates.keySet());
    }
}
