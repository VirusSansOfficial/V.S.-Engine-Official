package com.VirSans.VsEngine;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.text.InputType;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.VirSans.VsEngine.entity.ActiveEntity;
import com.VirSans.VsEngine.entity.Entity;
import com.VirSans.VsEngine.entity.EntityRegistry;
import com.VirSans.VsEngine.entity.Player;
import com.VirSans.VsEngine.graphics.SpriteAnimator;
import com.VirSans.VsEngine.graphics.TextureManager;
import com.VirSans.VsEngine.maps.MapData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class EngineView extends SurfaceView implements SurfaceHolder.Callback {
    public enum GameState { MAIN_MENU, PLAYING }
    private GameState gameState = GameState.MAIN_MENU;

    private GameLoop gameLoop;
    private final Paint paint = new Paint();
    private final Paint hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint toastTextPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint spritePaint = new Paint();

    private final MainMenu mainMenu = new MainMenu();
    private final VirtualJoystick joystick = new VirtualJoystick(140f, 60f);
    private boolean joystickPositioned = false;
    private final Pause pauseMenu;
    private final Settings settingsMenu = new Settings();

    private final SpriteAnimator wall1Anim = new SpriteAnimator();
    private final SpriteAnimator wall2Anim = new SpriteAnimator();
    private final SpriteAnimator floorAnim = new SpriteAnimator();
    private final SpriteAnimator ceilingAnim = new SpriteAnimator();

    private MapData currentMap = null;
    private int[][] worldMap = null;
    private final Player player = new Player(1.5, 1.5);
    private final List<Entity> entities = new ArrayList<>();
    private double[] zBuffer = new double[0];
    private int[] frameBuffer = new int[0];
	private Bitmap screenBitmap = null;
    private int bufW = 0;
    private int bufH = 0;
	

    private final Rect srcRect = new Rect();
    private final Rect dstRect = new Rect();

    private int lookPointerId = -1;
    private float lastLookX = 0f;
    private float lastLookY = 0f;

    public EngineView(Context context) {
        super(context);
        TextureManager.init(context);
        getHolder().addCallback(this);
        setFocusable(true);
        pauseMenu = new Pause(context);
    }

    public void loadMap(MapData map) {
        if (map == null) return;
        this.currentMap = map;
        this.worldMap = map.copyGrid();

        player.x = map.playerStartX;
        player.y = map.playerStartY;
        player.dirX = map.playerDirX;
        player.dirY = map.playerDirY;
        player.planeX = 0.0;
        player.planeY = 0.66;
        player.pitch = 0.0;
        player.health = player.maxHealth;

        synchronized (entities) {
            entities.clear();
            for (MapData.EntitySpawn sp : map.entitySpawns) {
                Entity e = EntityRegistry.spawn(sp.entityId, sp.x, sp.y);
                if (e != null) {
                    entities.add(e);
                }
            }
        }
        joystick.reset();
        lookPointerId = -1;
        pauseMenu.paused = false;
        settingsMenu.visible = false;
        gameState = GameState.PLAYING;
    }

    public void returnToMainMenu() {
        gameState = GameState.MAIN_MENU;
        pauseMenu.paused = false;
        settingsMenu.visible = false;
        mainMenu.resetState();
        joystick.reset();
        lookPointerId = -1;
        worldMap = null;
        currentMap = null;
        clearEntities();
    }

    public Player getPlayer() {
        return player;
    }

    public Settings getSettings() {
        return settingsMenu;
    }

    public Entity spawnEntity(String id, double x, double y) {
        Entity e = EntityRegistry.spawn(id, x, y);
        if (e != null) {
            synchronized (entities) {
                entities.add(e);
            }
        }
        return e;
    }

    public void clearEntities() {
        synchronized (entities) {
            entities.clear();
        }
    }

    public void update(float dt) {
        ConsoleRegistry.updateToast(dt);

        if (gameState == GameState.MAIN_MENU) {
            mainMenu.update(dt);
            return;
        }

        if (gameState != GameState.PLAYING || worldMap == null) return;
        if (pauseMenu.paused || settingsMenu.visible) return;

        updateEnvAnimator(wall1Anim, "wall_1", dt);
        updateEnvAnimator(wall2Anim, "wall_2", dt);
        updateEnvAnimator(floorAnim, "floor", dt);
        updateEnvAnimator(ceilingAnim, "ceiling", dt);

        float forward = -joystick.getVertical();
        float strafe = joystick.getHorizontal();

        synchronized (entities) {
            player.moveWithInput(forward, strafe, dt, worldMap, entities);

            Iterator it = entities.iterator();
            while (it.hasNext()) {
                Entity e = (Entity) it.next();
                if (!e.active) {
                    it.remove();
                    continue;
                }
                e.update(dt, worldMap, entities);
                updateEntityAnimation(e, dt);
            }
        }
    }


    private void updateEnvAnimator(SpriteAnimator anim, String key, float dt) {
        TextureManager.AnimationSet set = TextureManager.getEnvSet(key);
        if (set != null) {
            anim.update(dt, set.frameCount());
        }
    }

    private void updateEntityAnimation(Entity e, float dt) {
        String dir = "default";
        if (e instanceof ActiveEntity) {
            dir = ((ActiveEntity) e).resolveDirectionalSuffix(player.x, player.y);
        }
        TextureManager.AnimationSet set = TextureManager.getEntitySet(e.id, dir);
        if (set != null) {
            e.animator.update(dt, set.frameCount());
        }
    }

    private int[] getEnvPixels(String key, SpriteAnimator anim) {
        TextureManager.AnimationSet set = TextureManager.getEnvSet(key);
        if (set == null || set.pixelFrames.isEmpty()) return null;
      return (int[]) set.pixelFrames.get(anim.getFrameIndex(set.pixelFrames.size()));
    }
    public void render(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;

        if (gameState == GameState.MAIN_MENU) {
            mainMenu.render(canvas, w, h);
            if (settingsMenu.visible) {
                settingsMenu.render(canvas, w, h);
            }
            return;
        }

        int[][] map = worldMap;
        if (map == null) return;

        if (zBuffer.length != w) {
            zBuffer = new double[w];
        }

        int rayStep = Math.max(2, settingsMenu.rayStep);
        int cols = Math.max(1, w / rayStep);
        int rows = Math.max(1, h / rayStep);
        ensureScreenBuffer(cols, rows);

        int horizonRow = (rows / 2) + (int) (player.pitch / rayStep);

        int[] floorPixels = getEnvPixels("floor", floorAnim);
        int[] ceilPixels = getEnvPixels("ceiling", ceilingAnim);

        if (floorPixels != null || ceilPixels != null) {
            renderTexturedFloorCeiling(cols, rows, horizonRow, floorPixels, ceilPixels);
        } else {
            int ceilCol = 0xFF23232D;
            int floorCol = 0xFF3C3732;
            int split = Math.max(0, Math.min(rows, horizonRow));
            java.util.Arrays.fill(frameBuffer, 0, split * cols, ceilCol);
            java.util.Arrays.fill(frameBuffer, split * cols, rows * cols, floorCol);
        }

        int[] wall1Pixels = getEnvPixels("wall_1", wall1Anim);
        int[] wall2Pixels = getEnvPixels("wall_2", wall2Anim);
        int texSize = TextureManager.TEX_SIZE;

        for (int c = 0; c != cols; c++) {
            double cameraX = 2.0 * c / (double) cols - 1.0;
            double rayDirX = player.dirX + player.planeX * cameraX;
            double rayDirY = player.dirY + player.planeY * cameraX;

            int mapX = (int) player.x;
            int mapY = (int) player.y;

            double deltaDistX = (rayDirX == 0) ? 1e30 : Math.abs(1.0 / rayDirX);
            double deltaDistY = (rayDirY == 0) ? 1e30 : Math.abs(1.0 / rayDirY);

            double sideDistX, sideDistY;
            int stepX, stepY;

            if (rayDirX < 0) {
                stepX = -1;
                sideDistX = (player.x - mapX) * deltaDistX;
            } else {
                stepX = 1;
                sideDistX = (mapX + 1.0 - player.x) * deltaDistX;
            }
            if (rayDirY < 0) {
                stepY = -1;
                sideDistY = (player.y - mapY) * deltaDistY;
            } else {
                stepY = 1;
                sideDistY = (mapY + 1.0 - player.y) * deltaDistY;
            }

            int hit = 0;
            int side = 0;
            while (hit == 0) {
                if (sideDistX < sideDistY) {
                    sideDistX += deltaDistX;
                    mapX += stepX;
                    side = 0;
                } else {
                    sideDistY += deltaDistY;
                    mapY += stepY;
                    side = 1;
                }
                if (map[mapX][mapY] > 0) hit = map[mapX][mapY];
            }

            double perpWallDist = (side == 0) ? (sideDistX - deltaDistX) : (sideDistY - deltaDistY);

            int screenXStart = c * rayStep;
            for (int bx = screenXStart; bx != screenXStart + rayStep && bx != w; bx++) {
                zBuffer[bx] = perpWallDist;
            }

            int lineHeight = (int) (rows / perpWallDist);
            int rawStart = -lineHeight / 2 + horizonRow;
            int drawStart = Math.max(0, Math.min(rows, rawStart));
            int drawEnd = Math.max(drawStart, Math.min(rows, lineHeight / 2 + horizonRow));

            double shadeD = Math.max(0.15, 1.0 / (1.0 + perpWallDist * 0.25));
            if (side == 1) shadeD *= 0.75;
            int shadeInt = (int) (shadeD * 256.0);

            int[] activeTex = (hit == 1) ? wall1Pixels : wall2Pixels;

            if (activeTex != null && lineHeight > 0) {
                double wallX = (side == 0)
                    ? (player.y + perpWallDist * rayDirY)
                    : (player.x + perpWallDist * rayDirX);
                wallX -= Math.floor(wallX);

                int texX = (int) (wallX * texSize);
                if (side == 0 && rayDirX > 0) texX = texSize - texX - 1;
                if (side == 1 && rayDirY < 0) texX = texSize - texX - 1;
                texX = Math.max(0, Math.min(texSize - 1, texX));

                double step = (double) texSize / lineHeight;
                double texPos = (drawStart - rawStart) * step;

                for (int r = drawStart; r != drawEnd; r++) {
                    int texY = ((int) texPos) & (texSize - 1);
                    texPos += step;

                    int col = activeTex[texY * texSize + texX];
                    int red = (((col >> 16) & 0xFF) * shadeInt) >> 8;
                    int grn = (((col >> 8) & 0xFF) * shadeInt) >> 8;
                    int blu = ((col & 0xFF) * shadeInt) >> 8;
                    frameBuffer[r * cols + c] = 0xFF000000 | (red << 16) | (grn << 8) | blu;
                }
            } else {
                int baseR = (hit == 1) ? 0 : 220;
                int baseG = (hit == 1) ? 200 : 90;
                int baseB = (hit == 1) ? 220 : 60;
                int packed = 0xFF000000
                    | (((baseR * shadeInt) >> 8) << 16)
                    | (((baseG * shadeInt) >> 8) << 8)
                    | ((baseB * shadeInt) >> 8);
                for (int r = drawStart; r != drawEnd; r++) {
                    frameBuffer[r * cols + c] = packed;
                }
            }
        }

        screenBitmap.setPixels(frameBuffer, 0, cols, 0, 0, cols, rows);
        srcRect.set(0, 0, cols, rows);
        dstRect.set(0, 0, w, h);
        canvas.drawBitmap(screenBitmap, srcRect, dstRect, null);

        renderEntities(canvas, w, h, rayStep);

        if (settingsMenu.showHudStats) {
            hudPaint.setColor(Color.WHITE);
            hudPaint.setTextSize(30f);
            String mapLabel = currentMap != null ? currentMap.name : "";
            canvas.drawText(
                String.format("[%s]  HP: %d/%d  |  POS: (%.1f, %.1f)", mapLabel, player.health, player.maxHealth, player.x, player.y),
                28f, 52f, hudPaint
            );
        }

        if (!pauseMenu.paused && !settingsMenu.visible) {
            if (!joystickPositioned) {
                joystick.setPosition(220f, h - 220f);
                joystickPositioned = true;
            }
            joystick.render(canvas);
            pauseMenu.renderHudButton(canvas, w);
        }

        if (settingsMenu.visible) {
            settingsMenu.render(canvas, w, h);
        } else if (pauseMenu.paused) {
            pauseMenu.renderMenu(canvas, w, h);
        }

        renderConsoleToast(canvas, w);
    }

    private void ensureScreenBuffer(int cols, int rows) {
        if (screenBitmap == null || bufW != cols || bufH != rows) {
            bufW = cols;
            bufH = rows;
            frameBuffer = new int[cols * rows];
            screenBitmap = Bitmap.createBitmap(cols, rows, Bitmap.Config.ARGB_8888);
        }
    }

    private void renderTexturedFloorCeiling(int cols, int rows, int horizonRow, int[] floorPixels, int[] ceilPixels) {
        double rayDirX0 = player.dirX - player.planeX;
        double rayDirY0 = player.dirY - player.planeY;
        double rayDirX1 = player.dirX + player.planeX;
        double rayDirY1 = player.dirY + player.planeY;
        double posZ = 0.5 * rows;
        int texSize = TextureManager.TEX_SIZE;

        for (int r = 0; r != rows; r++) {
            boolean isFloor = r >= horizonRow;
            int p = isFloor ? (r - horizonRow) : (horizonRow - r);
            if (p <= 0) p = 1;

            double rowDistance = posZ / p;
            double floorStepX = rowDistance * (rayDirX1 - rayDirX0) / cols;
            double floorStepY = rowDistance * (rayDirY1 - rayDirY0) / cols;

            double floorX = player.x + rowDistance * rayDirX0;
            double floorY = player.y + rowDistance * rayDirY0;

            int shadeInt = (int) Math.max(38, Math.min(256, 256.0 / (1.0 + rowDistance * 0.25)));
            int[] tex = isFloor ? floorPixels : ceilPixels;
            int fallbackColor = isFloor ? 0xFF3C3732 : 0xFF23232D;
            int rowOffset = r * cols;

            if (tex != null) {
                for (int c = 0; c != cols; c++) {
                    int tx = ((int) (floorX * texSize)) & (texSize - 1);
                    int ty = ((int) (floorY * texSize)) & (texSize - 1);
                    int col = tex[ty * texSize + tx];

                    int red = (((col >> 16) & 0xFF) * shadeInt) >> 8;
                    int grn = (((col >> 8) & 0xFF) * shadeInt) >> 8;
                    int blu = ((col & 0xFF) * shadeInt) >> 8;
                    frameBuffer[rowOffset + c] = 0xFF000000 | (red << 16) | (grn << 8) | blu;

                    floorX += floorStepX;
                    floorY += floorStepY;
                }
            }
			else {
                for (int c = 0; c != cols; c++) {
                    frameBuffer[rowOffset + c] = fallbackColor;
                }
            }
        }
    }
	
    private void renderConsoleToast(Canvas canvas, int w) {
        float alpha = ConsoleRegistry.getToastAlpha();
        if (alpha <= 0f) return;

        int a = (int) (255 * alpha);
        int bgA = (int) (200 * alpha);

        toastTextPaint.setColor(Color.argb(a, 255, 220, 90));
        toastTextPaint.setTextSize(26f);

        int maxWidth = (int) (w * 0.84f);
        StaticLayout layout = StaticLayout.Builder.obtain(
            ConsoleRegistry.getToastText(), 0, ConsoleRegistry.getToastText().length(), toastTextPaint, maxWidth
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build();

        float boxLeft = (w - maxWidth) / 2f - 20f;
        float boxTop = 85f;
        float boxRight = boxLeft + maxWidth + 40f;
        float boxBottom = boxTop + layout.getHeight() + 28f;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(bgA, 15, 18, 24));
        canvas.drawRoundRect(boxLeft, boxTop, boxRight, boxBottom, 14f, 14f, paint);

        canvas.save();
        canvas.translate((w - maxWidth) / 2f, boxTop + 14f);
        layout.draw(canvas);
        canvas.restore();
    }

    private void renderEntities(Canvas canvas, int w, int h, int rayStep) {
        List<Entity> renderList;
        synchronized (entities) {
            renderList = new ArrayList<>(entities);
        }

        Collections.sort(renderList, new Comparator<Entity>() {
            @Override
            public int compare(Entity a, Entity b) {
                double distA = Math.pow(player.x - a.x, 2) + Math.pow(player.y - a.y, 2);
                double distB = Math.pow(player.x - b.x, 2) + Math.pow(player.y - b.y, 2);
                return Double.compare(distB, distA);
            }
        });

        double invDet = 1.0 / (player.planeX * player.dirY - player.dirX * player.planeY);
        int horizonY = (h / 2) + (int) player.pitch;

        for (Entity e : renderList) {
            if (!e.active) continue;

            double spriteX = e.x - player.x;
            double spriteY = e.y - player.y;

            double transformX = invDet * (player.dirY * spriteX - player.dirX * spriteY);
            double transformY = invDet * (-player.planeY * spriteX + player.planeX * spriteY);

            if (transformY <= 0.1) continue;

            int spriteScreenX = (int) ((w / 2.0) * (1.0 + transformX / transformY));
            int spriteHeight = Math.abs((int) (h / transformY));
            int spriteWidth = spriteHeight / 2;

            int drawStartY = Math.max(0, -spriteHeight / 2 + horizonY);
            int drawEndY = Math.min(h - 1, spriteHeight / 2 + horizonY);

            int rawStartX = -spriteWidth / 2 + spriteScreenX;
            int drawStartX = Math.max(0, rawStartX);
            int drawEndX = Math.min(w - 1, spriteWidth / 2 + spriteScreenX);

            String dir = "default";
            if (e instanceof ActiveEntity) {
                dir = ((ActiveEntity) e).resolveDirectionalSuffix(player.x, player.y);
            }
            TextureManager.AnimationSet set = TextureManager.getEntitySet(e.id, dir);
            Bitmap spriteBmp = (set != null && !set.isEmpty())
              ? (Bitmap) set.frames.get(e.animator.getFrameIndex(set.frameCount()))
                : null;

            if (spriteBmp != null && spriteWidth > 0) {
                int bmpW = spriteBmp.getWidth();
                int bmpH = spriteBmp.getHeight();
                int unclippedTop = -spriteHeight / 2 + horizonY;
                int unclippedBottom = spriteHeight / 2 + horizonY;

                for (int stripe = drawStartX; stripe < drawEndX; stripe += rayStep) {
                    if (transformY < zBuffer[stripe]) {
                        int texX = (int) (((stripe - rawStartX) / (float) spriteWidth) * bmpW);
                        texX = Math.max(0, Math.min(bmpW - 1, texX));
                        srcRect.set(texX, 0, texX + 1, bmpH);
                        dstRect.set(stripe, unclippedTop, stripe + rayStep, unclippedBottom);
                        canvas.drawBitmap(spriteBmp, srcRect, dstRect, spritePaint);
                    }
                }
            } else {
                float shade = (float) Math.max(0.2, 1.0 / (1.0 + transformY * 0.25));
                int r = (int) (Color.red(e.color) * shade);
                int g = (int) (Color.green(e.color) * shade);
                int b = (int) (Color.blue(e.color) * shade);
                paint.setColor(Color.rgb(r, g, b));

                for (int stripe = drawStartX; stripe < drawEndX; stripe += rayStep) {
                    if (transformY < zBuffer[stripe]) {
                        canvas.drawLine(stripe, drawStartY, stripe, drawEndY, paint);
                    }
                }
            }
        }
    }

    public void openConsoleDialog() {
        post(() -> {
            Context ctx = getContext();
            LinearLayout layout = new LinearLayout(ctx);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(40, 24, 40, 12);

            TextView logView = new TextView(ctx);
            StringBuilder sb = new StringBuilder();
            for (String line : ConsoleRegistry.getLogs()) {
                sb.append(line).append("\n");
            }
            if (sb.length() == 0) sb.append("Type 'help' to show commands for 3s.\n");
            logView.setText(sb.toString());
            logView.setTextSize(14f);
            layout.addView(logView);

            EditText input = new EditText(ctx);
            input.setHint("e.g. help, spawn crate, maxspeed 6");
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            layout.addView(input);

            new AlertDialog.Builder(ctx)
                .setTitle("Dev Console")
                .setView(layout)
                .setPositiveButton("Run", (dialog, which) -> {
                    String cmd = input.getText().toString();
                    ConsoleRegistry.run(cmd, this);
                    if (!cmd.trim().equalsIgnoreCase("help")) {
                        openConsoleDialog();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
        });
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        int index = event.getActionIndex();
        float tx = event.getX(index);
        float ty = event.getY(index);

        if (settingsMenu.visible) {
            settingsMenu.handleTouch(action, tx, ty, new Settings.SettingsListener() {
                @Override
                public void onOpenConsole() {
                    openConsoleDialog();
                }

                @Override
                public void onCloseSettings() {
                }
            });
            return true;
        }

        if (gameState == GameState.MAIN_MENU) {
            if (action == MotionEvent.ACTION_DOWN) {
                mainMenu.handleTap(tx, ty, new MainMenu.MainMenuListener() {
                    @Override
                    public void onSelectMap(MapData map) {
                        loadMap(map);
                    }

                    @Override
                    public void onOpenSettings() {
                        settingsMenu.open(false);
                    }

                    @Override
                    public void onQuit() {
                        Context ctx = getContext();
                        if (ctx instanceof Activity) {
                            ((Activity) ctx).finish();
                        }
                    }
                });
            }
            return true;
        }

        if (pauseMenu.paused) {
            if (action == MotionEvent.ACTION_DOWN) {
                pauseMenu.handleMenuTap(tx, ty, new Pause.PauseListener() {
                    @Override
                    public void onContinue() {
                        joystick.reset();
                        lookPointerId = -1;
                    }

                    @Override
                    public void onOpenSettings() {
                        settingsMenu.open(true);
                    }

                    @Override
                    public void onThirdButton() {
                        returnToMainMenu();
                    }
                });
            }
            return true;
        }

        if (action == MotionEvent.ACTION_DOWN && pauseMenu.handleHudTap(tx, ty)) {
            joystick.reset();
            lookPointerId = -1;
            return true;
        }

        joystick.handleTouch(event);
        int pointerId = event.getPointerId(index);

        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (!joystick.ownsPointer(pointerId) && lookPointerId == -1) {
                    lookPointerId = pointerId;
                    lastLookX = tx;
                    lastLookY = ty;
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (lookPointerId != -1) {
                    if (joystick.ownsPointer(lookPointerId)) {
                        lookPointerId = -1;
                        break;
                    }
                    int ptrIdx = event.findPointerIndex(lookPointerId);
                    if (ptrIdx != -1) {
                        float currentX = event.getX(ptrIdx);
                        float currentY = event.getY(ptrIdx);
                        float deltaX = currentX - lastLookX;
                        float deltaY = currentY - lastLookY;
                        lastLookX = currentX;
                        lastLookY = currentY;

                        if (Math.abs(deltaX) < 300f && Math.abs(deltaY) < 300f) {
                            player.rotate(deltaX * settingsMenu.sensitivityX);
                            player.lookVertical(-deltaY * settingsMenu.sensitivityY * 400.0, getHeight());
                        }
                    } else {
                        lookPointerId = -1;
                    }
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_CANCEL:
                if (pointerId == lookPointerId) {
                    lookPointerId = -1;
                }
                break;
        }

        return true;
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        gameLoop = new GameLoop(getHolder(), this);
        gameLoop.setRunning(true);
        gameLoop.start();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        joystick.setPosition(220f, height - 220f);
        joystickPositioned = true;
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        boolean retry = true;
        gameLoop.setRunning(false);
        while (retry) {
            try {
                gameLoop.join();
                retry = false;
            } catch (InterruptedException ignored) {}
        }
    }
}
