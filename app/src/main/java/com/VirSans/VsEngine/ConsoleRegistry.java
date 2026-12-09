package com.VirSans.VsEngine;

import com.VirSans.VsEngine.entity.Entity;
import com.VirSans.VsEngine.entity.EntityRegistry;
import com.VirSans.VsEngine.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConsoleRegistry {
    public interface CommandAction {
        String execute(String[] args, EngineView engine);
    }

    public static class CommandEntry {
        public final String name;
        public final String usage;
        public final CommandAction action;

        public CommandEntry(String name, String usage, CommandAction action) {
            this.name = name;
            this.usage = usage;
            this.action = action;
        }
    }

    private static final Map<String, CommandEntry> commands = new LinkedHashMap<>();
    private static final List<String> logHistory = new ArrayList<>();

    private static volatile String toastText = "";
    private static volatile float toastTimer = 0f;
    private static final float TOAST_DURATION = 3.0f;

    static {
        registerDefaultCommands();
    }

    public static void registerCommand(String name, String usage, CommandAction action) {
        commands.put(name.toLowerCase(), new CommandEntry(name.toLowerCase(), usage, action));
    }

    private static void registerDefaultCommands() {
        registerCommand("help", "help - Show all commands on screen for 3s", (args, engine) -> {
            StringBuilder sb = new StringBuilder();
            for (CommandEntry entry : commands.values()) {
                if (sb.length() > 0) sb.append("  |  ");
                sb.append(entry.usage);
            }
            showToast("COMMANDS: " + sb.toString());
            return "Displayed command list on screen for 3s.";
        });

        registerCommand("entities", "entities - List spawnable entity IDs", (args, engine) ->
            "Entities: " + EntityRegistry.getRegisteredIds()
        );

        registerCommand("hp", "hp <val>", (args, engine) -> {
            if (args.length < 1) return "Usage: hp <amount>";
            try {
                int val = Integer.parseInt(args[0]);
                Player p = engine.getPlayer();
                p.health = Math.max(0, Math.min(p.maxHealth, val));
                return "Player HP: " + p.health + "/" + p.maxHealth;
            } catch (NumberFormatException e) {
                return "Invalid number: " + args[0];
            }
        });

        registerCommand("maxhp", "maxhp <val>", (args, engine) -> {
            if (args.length < 1) return "Usage: maxhp <amount>";
            try {
                int val = Math.max(1, Integer.parseInt(args[0]));
                Player p = engine.getPlayer();
                p.maxHealth = val;
                p.health = val;
                return "Player Max HP: " + val;
            } catch (NumberFormatException e) {
                return "Invalid number: " + args[0];
            }
        });

        registerCommand("maxspeed", "maxspeed <val>", (args, engine) -> {
            if (args.length < 1) return "Usage: maxspeed <value>";
            try {
                double val = Double.parseDouble(args[0]);
                engine.getPlayer().maxSpeed = val;
                return "Max speed: " + val;
            } catch (NumberFormatException e) {
                return "Invalid number: " + args[0];
            }
        });

        registerCommand("sensx", "sensx <val>", (args, engine) -> {
            if (args.length < 1) return "Usage: sensx <0.001-0.020>";
            try {
                engine.getSettings().sensitivityX = Float.parseFloat(args[0]);
                return "X Sensitivity: " + engine.getSettings().sensitivityX;
            } catch (NumberFormatException e) {
                return "Invalid number";
            }
        });

        registerCommand("sensy", "sensy <val>", (args, engine) -> {
            if (args.length < 1) return "Usage: sensy <0.001-0.020>";
            try {
                engine.getSettings().sensitivityY = Float.parseFloat(args[0]);
                return "Y Sensitivity: " + engine.getSettings().sensitivityY;
            } catch (NumberFormatException e) {
                return "Invalid number";
            }
        });

        registerCommand("volume", "volume <0-100>", (args, engine) -> {
            if (args.length < 1) return "Usage: volume <0-100>";
            try {
                engine.getSettings().masterVolume = Math.max(0f, Math.min(1f, Float.parseFloat(args[0]) / 100f));
                return "Volume: " + Math.round(engine.getSettings().masterVolume * 100) + "%";
            } catch (NumberFormatException e) {
                return "Invalid number";
            }
        });

        registerCommand("tp", "tp <x> <y>", (args, engine) -> {
            if (args.length < 2) return "Usage: tp <x> <y>";
            try {
                double tx = Double.parseDouble(args[0]);
                double ty = Double.parseDouble(args[1]);
                engine.getPlayer().x = tx;
                engine.getPlayer().y = ty;
                return "Teleported to (" + tx + ", " + ty + ")";
            } catch (NumberFormatException e) {
                return "Invalid coordinates";
            }
        });

        registerCommand("spawn", "spawn <id> [x] [y]", (args, engine) -> {
            if (args.length < 1) return "Usage: spawn <id> [x] [y]";
            Player p = engine.getPlayer();
            double sx = p.x + p.dirX * 1.5;
            double sy = p.y + p.dirY * 1.5;
            if (args.length >= 3) {
                try {
                    sx = Double.parseDouble(args[1]);
                    sy = Double.parseDouble(args[2]);
                } catch (NumberFormatException e) {
                    return "Invalid spawn coordinates";
                }
            }
            Entity spawned = engine.spawnEntity(args[0], sx, sy);
            return spawned != null
                ? "Spawned " + args[0] + " at (" + String.format("%.1f", sx) + ", " + String.format("%.1f", sy) + ")"
                : "Unknown entity: " + args[0] + " (available: " + EntityRegistry.getRegisteredIds() + ")";
        });

        registerCommand("clear", "clear", (args, engine) -> {
            engine.clearEntities();
            return "Cleared all world entities";
        });
    }

    public static void showToast(String text) {
        toastText = text;
        toastTimer = TOAST_DURATION;
    }

    public static void updateToast(float dt) {
        if (toastTimer > 0f) {
            toastTimer = Math.max(0f, toastTimer - dt);
        }
    }

    public static String getToastText() {
        return toastTimer > 0f ? toastText : "";
    }

    public static float getToastAlpha() {
        if (toastTimer <= 0f) return 0f;
        return Math.min(1f, toastTimer / 1.0f);
    }

    public static String run(String rawInput, EngineView engine) {
        if (rawInput == null || rawInput.trim().isEmpty()) return "";
        String trimmed = rawInput.trim();
        log("> " + trimmed);

        String[] parts = trimmed.split("\\s+");
        String cmdName = parts[0].toLowerCase();
        String[] args = new String[parts.length - 1];
        System.arraycopy(parts, 1, args, 0, args.length);

        CommandEntry entry = commands.get(cmdName);
        String result = (entry != null)
            ? entry.action.execute(args, engine)
            : "Unknown command '" + cmdName + "'. Type 'help'.";

        log(result);
        return result;
    }

    public static void log(String message) {
        if (message == null || message.isEmpty()) return;
        logHistory.add(message);
        if (logHistory.size() > 8) {
            logHistory.remove(0);
        }
    }

    public static List<String> getLogs() {
        return logHistory;
    }
}
