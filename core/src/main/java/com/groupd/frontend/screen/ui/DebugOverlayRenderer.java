package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.enemy.Enemy;
import com.groupd.frontend.screen.vfx.VfxManager;

import java.util.List;

/**
 * Live F3 diagnostic overlay visualizing Air/Ground zone clamping, enemy
 * hitboxes,
 * FPS, SpriteBatch draw calls, and VfxManager Object Pool telemetry.
 */
public class DebugOverlayRenderer implements Disposable {
    private static final Color AIR_COLOR = new Color(0.25f, 0.85f, 1.0f, 0.85f);
    private static final Color GROUND_COLOR = new Color(0.35f, 1.0f, 0.45f, 0.85f);
    private static final Color HITBOX_COLOR = new Color(1.0f, 0.25f, 0.25f, 0.95f);
    private static final Color TEXT_COLOR = new Color(0.95f, 1.0f, 0.70f, 1.0f);

    private final ShapeRenderer shapes = new ShapeRenderer();
    private boolean enabled = false;

    public void toggle() {
        enabled = !enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void render(OrthographicCamera camera, SpriteBatch batch, BitmapFont font,
            List<Enemy> enemies, VfxManager vfx, int renderCalls) {
        if (!enabled) {
            return;
        }

        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Line);

        shapes.setColor(AIR_COLOR);
        shapes.rect(GameConfig.AIR_ZONE.x, GameConfig.AIR_ZONE.y,
                GameConfig.AIR_ZONE.width, GameConfig.AIR_ZONE.height);

        shapes.setColor(GROUND_COLOR);
        shapes.rect(GameConfig.GROUND_ZONE.x, GameConfig.GROUND_ZONE.y,
                GameConfig.GROUND_ZONE.width, GameConfig.GROUND_ZONE.height);

        shapes.setColor(HITBOX_COLOR);
        int liveEnemies = 0;
        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy = enemies.get(i);
            if (enemy.isDead()) {
                continue;
            }
            liveEnemies++;
            Rectangle bounds = enemy.getBounds();
            if (bounds != null) {
                shapes.rect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        }
        shapes.end();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        font.setColor(TEXT_COLOR);
        font.draw(
                batch,
                "DEBUG [F3]  |  FPS: " + Gdx.graphics.getFramesPerSecond()
                        + "  |  DrawCalls: " + renderCalls
                        + "  |  Enemies: " + liveEnemies
                        + "  |  Sparks(Active/Free): " + vfx.getActiveSparkCount() + "/" + vfx.getFreeSparkCount(),
                18f,
                656f);
        font.setColor(Color.WHITE);
        batch.end();
    }

    @Override
    public void dispose() {
        shapes.dispose();
    }
}
