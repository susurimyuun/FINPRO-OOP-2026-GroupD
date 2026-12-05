package com.groupd.frontend.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.Main;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.GameManager;
import com.groupd.frontend.core.SaveManager;
import com.groupd.frontend.entity.enemy.ButoIjoBoss;
import com.groupd.frontend.entity.enemy.Enemy;
import com.groupd.frontend.entity.enemy.EnemyType;
import com.groupd.frontend.entity.item.WeaponDrop;
import com.groupd.frontend.entity.player.Player;
import com.groupd.frontend.factory.EnemyFactory;
import com.groupd.frontend.factory.StageWaveGenerator;
import com.groupd.frontend.factory.WeaponDropFactory;
import com.groupd.frontend.input.ReloadCommand;
import com.groupd.frontend.input.ShootCommand;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameEventBus;
import com.groupd.frontend.observer.GameObserver;
import com.groupd.frontend.screen.ui.GameOverOverlay;
import com.groupd.frontend.screen.ui.HudRenderer;
import com.groupd.frontend.screen.ui.VictoryScreen;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.Random;

/**
 * Core gameplay screen implementing the Air/Ground separated arena,
 * Duck Hunt-style crosshair combat, hit-timer approaching enemies,
 * 12-bullet / 1s reload weapon controls, 3-stage progression, and Game Over
 * restart.
 */
public class GameplayScreen extends ScreenAdapter implements GameObserver, ShootCommand.ShotResolver {

    private enum ScreenState {
        STAGE_INTRO,
        PLAYING,
        STAGE_CLEAR,
        GAME_OVER
    }

    private static final float INTRO_LEVEL_DURATION = 1.5f;
    private static final float INTRO_WARNING_DURATION = 1.5f;
    private static final float INTRO_COUNTDOWN_DURATION = 3.0f;
    private static final float INTRO_TOTAL_DURATION =
            INTRO_LEVEL_DURATION + INTRO_WARNING_DURATION + INTRO_COUNTDOWN_DURATION;

    private static class SparkParticle {
        float x;
        float y;
        float vx;
        float vy;
        float life;
        float maxLife;
        float size;
        Color color;
    }

    private final Main game;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final Vector3 mouseWorld;
    private final GlyphLayout layout;

    private final Player player;
    private final EnemyFactory enemyFactory;
    private final WeaponDropFactory weaponDropFactory;
    private final StageWaveGenerator stageWaveGenerator;
    private final HudRenderer hudRenderer;
    private final GameOverOverlay gameOverOverlay;

    private final List<Enemy> activeEnemies;
    private final List<WeaponDrop> activeDrops;
    private final Queue<EnemyType> pendingSpawns;
    private final List<SparkParticle> particles;
    private final Random fxRandom;

    private int stageNumber;
    private StageWaveGenerator.StageDefinition stageDef;
    private ScreenState screenState;

    private float spawnTimer;
    private float stageClearTimer;
    private float introElapsed;
    private float screenShakeTimer;
    private boolean systemCursorHidden;

    private static final Comparator<Enemy> RENDER_DEPTH_COMPARATOR = new Comparator<Enemy>() {
        @Override
        public int compare(Enemy a, Enemy b) {
            return Float.compare(a.getApproachProgress(), b.getApproachProgress());
        }
    };

    public GameplayScreen(Main game, int stageNumber) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera);
        this.mouseWorld = new Vector3();
        this.layout = new GlyphLayout();

        this.player = new Player();
        this.enemyFactory = new EnemyFactory();
        this.weaponDropFactory = new WeaponDropFactory();
        this.stageWaveGenerator = new StageWaveGenerator();
        this.hudRenderer = new HudRenderer();
        this.gameOverOverlay = new GameOverOverlay();

        this.activeEnemies = new ArrayList<Enemy>();
        this.activeDrops = new ArrayList<WeaponDrop>();
        this.pendingSpawns = new ArrayDeque<EnemyType>();
        this.particles = new ArrayList<SparkParticle>();
        this.fxRandom = new Random();

        this.stageNumber = Math.max(GameConfig.MIN_STAGE, Math.min(GameConfig.MAX_STAGE, stageNumber));
        loadStage(this.stageNumber);
    }

    private void loadStage(int stage) {
        this.stageNumber = Math.max(GameConfig.MIN_STAGE, Math.min(GameConfig.MAX_STAGE, stage));
        this.stageDef = stageWaveGenerator.createStage(this.stageNumber);
        this.screenState = ScreenState.STAGE_INTRO;

        // Auto-save current stage progression immediately upon starting/entering the
        // stage
        GameManager.getInstance().setCurrentStage(this.stageNumber);
        SaveManager.getInstance().saveStage(this.stageNumber);

        this.player.reset();
        this.activeEnemies.clear();
        this.activeDrops.clear();
        this.pendingSpawns.clear();
        this.pendingSpawns.addAll(stageDef.getEnemyQueue());
        this.particles.clear();

        this.spawnTimer = stageDef.getSpawnIntervalSeconds();
        this.stageClearTimer = 0f;
        this.introElapsed = 0f;
        this.screenShakeTimer = 0f;
    }

    @Override
    public void show() {
        GameEventBus bus = GameEventBus.getInstance();
        bus.subscribe(this);
        bus.subscribe(hudRenderer);
        setSystemCursorHidden(screenState == ScreenState.PLAYING);
    }

    @Override
    public void hide() {
        GameEventBus bus = GameEventBus.getInstance();
        bus.unsubscribe(this);
        bus.unsubscribe(hudRenderer);
        setSystemCursorHidden(false);
    }

    @Override
    public void dispose() {
        hide();
    }

    @Override
    public void onGameEvent(GameEvent event, Object payload) {
        if (event == GameEvent.PLAYER_DIED) {
            screenState = ScreenState.GAME_OVER;
            screenShakeTimer = 0.35f;
        } else if (event == GameEvent.ENEMY_HIT_PLAYER) {
            screenShakeTimer = 0.25f;
        } else if (event == GameEvent.BOSS_PHASE_CHANGED && payload instanceof ButoIjoBoss) {
            ButoIjoBoss boss = (ButoIjoBoss) payload;
            screenShakeTimer = 0.40f;
            Color burstColor = boss.getCurrentPhase() >= 3
                    ? new Color(1.0f, 0.20f, 0.18f, 1f)
                    : new Color(0.25f, 0.95f, 0.42f, 1f);
            spawnParticles(boss.getCenterX(), boss.getCenterY(), 28, burstColor);
        } else if (event == GameEvent.ENEMY_KILLED && payload instanceof Enemy) {
            Enemy killed = (Enemy) payload;
            GameManager.getInstance().recordKill();
            GameManager.getInstance().addScore(killed.getScoreValue());
            spawnParticles(killed.getCenterX(), killed.getCenterY(), 18, new Color(0.55f, 0.95f, 1f, 1f));

            // 10% chance for regular defeated enemy to drop the temporary power weapon
            if (!killed.getType().isBoss()) {
                WeaponDrop drop = weaponDropFactory.rollAndCreateDrop(killed.getCenterX(), killed.getCenterY());
                if (drop != null) {
                    activeDrops.add(drop);
                    spawnParticles(drop.getCenterX(), drop.getBaseCenterY(), 14, new Color(1f, 0.85f, 0.22f, 1f));
                    GameEventBus.getInstance().publish(GameEvent.WEAPON_DROPPED, drop);
                }
            }
        }
    }

    @Override
    public void resolveShotAt(float worldX, float worldY, int damage) {
        // 1. Check shootable weapon drops first so player can reliably shoot to equip them
        for (WeaponDrop drop : activeDrops) {
            if (drop.containsPoint(worldX, worldY)) {
                if (drop.collectBy(player)) {
                    GameManager.getInstance().recordShotHit();
                    spawnParticles(worldX, worldY, 20, new Color(1f, 0.84f, 0.22f, 1f));
                    return;
                }
            }
        }

        // 2. Prioritize the enemy closest to attacking (largest approach progress) if
        // overlapping
        Enemy closestHit = null;
        float largestProgress = -1f;

        for (Enemy enemy : activeEnemies) {
            if (!enemy.isDead() && enemy.containsPoint(worldX, worldY)) {
                if (enemy.getApproachProgress() > largestProgress) {
                    largestProgress = enemy.getApproachProgress();
                    closestHit = enemy;
                }
            }
        }

        if (closestHit != null) {
            GameManager.getInstance().recordShotHit();
            closestHit.takeShot(damage);
            spawnParticles(worldX, worldY, 9, new Color(1f, 0.85f, 0.30f, 1f));
            GameEventBus.getInstance().publish(GameEvent.SHOT_HIT, closestHit);

            // Spawn balanced Sacred Revolver drops during Buto Ijo boss fight at 25-HP milestones
            if (closestHit instanceof ButoIjoBoss) {
                ButoIjoBoss boss = (ButoIjoBoss) closestHit;
                if (boss.pollPendingWeaponDrop() && activeDrops.size() < 2) {
                    float dropX = boss.getCenterX() > GameConfig.WORLD_WIDTH * 0.5f
                            ? boss.getCenterX() - 210f
                            : boss.getCenterX() + 210f;
                    float dropY = 435f;
                    WeaponDrop bossDrop = weaponDropFactory.createDropAt(dropX, dropY, AssetLoader.getInstance());
                    activeDrops.add(bossDrop);
                    spawnParticles(bossDrop.getCenterX(), bossDrop.getBaseCenterY(), 16,
                            new Color(1f, 0.85f, 0.22f, 1f));
                    GameEventBus.getInstance().publish(GameEvent.WEAPON_DROPPED, bossDrop);
                }
            }
        } else {
            spawnParticles(worldX, worldY, 4, new Color(0.75f, 0.78f, 0.85f, 0.8f));
            GameEventBus.getInstance().publish(GameEvent.SHOT_MISSED, null);
        }
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 0.05f);

        // Project cursor coordinates to virtual world space
        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        viewport.unproject(mouseWorld);

        updateLogic(dt);
        setSystemCursorHidden(screenState == ScreenState.PLAYING);
        renderWorld();
    }

    private void setSystemCursorHidden(boolean hide) {
        if (systemCursorHidden == hide) {
            return;
        }
        systemCursorHidden = hide;
        if (hide) {
            Cursor blankCursor = AssetLoader.getInstance().getBlankCursor();
            if (blankCursor != null) {
                Gdx.graphics.setCursor(blankCursor);
            }
        } else {
            Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
        }
    }

    private void updateLogic(float dt) {
        hudRenderer.update(dt);
        updateParticles(dt);

        if (screenShakeTimer > 0f) {
            screenShakeTimer = Math.max(0f, screenShakeTimer - dt);
        }

        if (screenState == ScreenState.STAGE_INTRO) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                game.setScreen(new MainMenuScreen(game));
                return;
            }
            introElapsed += dt;
            if (introElapsed >= INTRO_TOTAL_DURATION) {
                screenState = ScreenState.PLAYING;
                spawnNextEnemy();
                spawnTimer = stageDef.getSpawnIntervalSeconds();
                GameEventBus.getInstance().publish(GameEvent.STAGE_STARTED, this.stageNumber);
            }
            return;
        }

        if (screenState == ScreenState.GAME_OVER) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                loadStage(stageNumber);
                return;
            }
            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                if (gameOverOverlay.isRestartClicked(mouseWorld.x, mouseWorld.y)) {
                    loadStage(stageNumber);
                    return;
                }
                if (gameOverOverlay.isMenuClicked(mouseWorld.x, mouseWorld.y)) {
                    game.setScreen(new MainMenuScreen(game));
                    return;
                }
            }
            return;
        }

        if (screenState == ScreenState.STAGE_CLEAR) {
            stageClearTimer -= dt;
            if (stageClearTimer <= 0f) {
                if (stageNumber < GameConfig.MAX_STAGE) {
                    loadStage(stageNumber + 1);
                } else {
                    GameEventBus.getInstance().publish(GameEvent.GAME_WON, GameManager.getInstance().getScore());
                    game.setScreen(new VictoryScreen(game));
                }
            }
            return;
        }

        // PLAYING state input handling
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MainMenuScreen(game));
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            new ReloadCommand(player).execute();
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            new ShootCommand(player, this, mouseWorld.x, mouseWorld.y).execute();
        }

        // Update player, weapon reload timer & active temporary weapon countdown
        player.update(dt);

        // Update active weapon drops & remove collected/expired pickups
        Iterator<WeaponDrop> dropIt = activeDrops.iterator();
        while (dropIt.hasNext()) {
            WeaponDrop drop = dropIt.next();
            drop.update(dt);
            if (!drop.isActive()) {
                dropIt.remove();
            }
        }

        // Update active enemies & remove dead ones
        Iterator<Enemy> it = activeEnemies.iterator();
        while (it.hasNext()) {
            Enemy enemy = it.next();
            if (enemy.isDead()) {
                it.remove();
                continue;
            }
            enemy.update(dt, player);
            if (enemy.isDead()) {
                it.remove();
            }
            if (player.isDead()) {
                screenState = ScreenState.GAME_OVER;
                return;
            }
        }

        // Spawn queued enemies respecting maxConcurrent & spawnInterval
        if (!pendingSpawns.isEmpty() && activeEnemies.size() < stageDef.getMaxConcurrentEnemies()) {
            if (activeEnemies.isEmpty() && spawnTimer > 0.65f) {
                spawnTimer = 0.65f;
            }
            spawnTimer -= dt;
            if (spawnTimer <= 0f) {
                spawnNextEnemy();
                spawnTimer = stageDef.getSpawnIntervalSeconds();
            }
        }

        // Check stage completion
        if (activeEnemies.isEmpty() && pendingSpawns.isEmpty() && !player.isDead()) {
            screenState = ScreenState.STAGE_CLEAR;
            stageClearTimer = 2.2f;
            if (stageNumber < GameConfig.MAX_STAGE) {
                // Auto-save next stage immediately upon clearing current stage
                SaveManager.getInstance().saveStage(stageNumber + 1);
            }
            GameEventBus.getInstance().publish(GameEvent.STAGE_CLEARED, stageNumber);
        }
    }

    private void spawnNextEnemy() {
        EnemyType nextType = pendingSpawns.poll();
        if (nextType != null) {
            Enemy spawned = enemyFactory.createEnemy(nextType);
            activeEnemies.add(spawned);
            GameEventBus.getInstance().publish(GameEvent.ENEMY_SPAWNED, spawned);
        }
    }

    private void renderWorld() {
        ScreenUtils.clear(0.03f, 0.04f, 0.08f, 1f);

        // Apply subtle camera shake on damage
        float shakeX = 0f;
        float shakeY = 0f;
        if (screenShakeTimer > 0f) {
            float intensity = (screenShakeTimer / 0.35f) * 8f;
            shakeX = (fxRandom.nextFloat() * 2f - 1f) * intensity;
            shakeY = (fxRandom.nextFloat() * 2f - 1f) * intensity;
        }
        camera.position.set(GameConfig.WORLD_WIDTH * 0.5f + shakeX, GameConfig.WORLD_HEIGHT * 0.5f + shakeY, 0f);
        camera.update();

        SpriteBatch batch = game.getBatch();
        AssetLoader assets = AssetLoader.getInstance();
        Texture pixel = assets.getWhitePixel();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // 1. Air Zone backdrop (top) & Ground Zone backdrop (bottom)
        batch.draw(assets.getSkyBackdrop(), 0f, GameConfig.HORIZON_Y,
                GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT - GameConfig.HORIZON_Y);
        batch.draw(assets.getGroundBackdrop(), 0f, 0f,
                GameConfig.WORLD_WIDTH, GameConfig.HORIZON_Y);

        // Subtle atmospheric horizon line visually separating Air and Ground zones
        batch.setColor(0.35f, 0.50f, 0.45f, 0.35f);
        batch.draw(pixel, 0f, GameConfig.HORIZON_Y - 1f, GameConfig.WORLD_WIDTH, 2f);
        batch.setColor(Color.WHITE);

        // 2. Render enemies sorted from farthest (smallest scale) to closest (largest
        // scale)
        Collections.sort(activeEnemies, RENDER_DEPTH_COMPARATOR);
        for (Enemy enemy : activeEnemies) {
            enemy.render(batch, assets.getWarningRingTex());
        }

        // 2b. Render glowing shootable weapon drops on top so they are always easy to spot & shoot
        for (WeaponDrop drop : activeDrops) {
            drop.render(batch, assets.getGoldRingTex(), assets.getSmallFont());
        }

        // 3. Render hit/kill particles
        for (SparkParticle p : particles) {
            float alpha = Math.max(0f, p.life / p.maxLife);
            batch.setColor(p.color.r, p.color.g, p.color.b, alpha);
            batch.draw(pixel, p.x - p.size * 0.5f, p.y - p.size * 0.5f, p.size, p.size);
        }
        batch.setColor(Color.WHITE);

        // 4. Render HUD, Boss Bar & Crosshair
        int remainingEnemies = activeEnemies.size() + pendingSpawns.size();
        ButoIjoBoss activeBoss = findActiveBoss();
        hudRenderer.render(
                batch,
                player,
                activeBoss,
                stageNumber,
                stageDef.getTitle(),
                remainingEnemies,
                mouseWorld.x,
                mouseWorld.y,
                screenState == ScreenState.PLAYING);

        // 5. Pre-level intro sequence ("LEVEL X" -> "THE GHOSTS ARE COMING" -> 3..2..1)
        if (screenState == ScreenState.STAGE_INTRO) {
            renderStageIntroBanner(batch, pixel, assets);
        }

        // 6. Stage Clear Banner
        if (screenState == ScreenState.STAGE_CLEAR) {
            batch.setColor(0.03f, 0.08f, 0.06f, 0.75f);
            batch.draw(pixel, 0f, 290f, GameConfig.WORLD_WIDTH, 140f);
            batch.setColor(Color.WHITE);

            BitmapFont titleFont = assets.getTitleFont();
            BitmapFont bodyFont = assets.getBodyFont();
            String msg = stageNumber < GameConfig.MAX_STAGE
                    ? "STAGE " + stageNumber + " CLEARED!"
                    : "FINAL STAGE CLEARED!";
            titleFont.setColor(0.45f, 0.98f, 0.62f, 1f);
            layout.setText(titleFont, msg);
            titleFont.draw(batch, msg, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 405f);

            String sub = stageNumber < GameConfig.MAX_STAGE
                    ? "Progress Auto-Saved! Entering Stage " + (stageNumber + 1) + "..."
                    : "Calculating Final Exorcist Score...";
            bodyFont.setColor(Color.WHITE);
            layout.setText(bodyFont, sub);
            bodyFont.draw(batch, sub, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 330f);
        }

        // 7. Game Over Overlay
        if (screenState == ScreenState.GAME_OVER) {
            gameOverOverlay.render(batch, stageNumber, mouseWorld.x, mouseWorld.y);
        }

        batch.end();
    }

    private void renderStageIntroBanner(SpriteBatch batch, Texture pixel, AssetLoader assets) {
        batch.setColor(0.03f, 0.04f, 0.08f, 0.78f);
        batch.draw(pixel, 0f, 285f, GameConfig.WORLD_WIDTH, 150f);
        batch.setColor(0.32f, 0.36f, 0.48f, 0.75f);
        batch.draw(pixel, 0f, 285f, GameConfig.WORLD_WIDTH, 2f);
        batch.draw(pixel, 0f, 433f, GameConfig.WORLD_WIDTH, 2f);
        batch.setColor(Color.WHITE);

        BitmapFont titleFont = assets.getTitleFont();
        BitmapFont bodyFont = assets.getBodyFont();

        String mainText;
        String subText;
        if (introElapsed < INTRO_LEVEL_DURATION) {
            mainText = "LEVEL " + stageNumber;
            subText = stageDef.getTitle();
            titleFont.setColor(0.98f, 0.86f, 0.42f, 1f);
        } else if (introElapsed < INTRO_LEVEL_DURATION + INTRO_WARNING_DURATION) {
            mainText = "THE GHOSTS ARE COMING";
            subText = stageDef.getSubtitle();
            titleFont.setColor(1.0f, 0.34f, 0.30f, 1f);
        } else {
            float countdownElapsed = introElapsed - (INTRO_LEVEL_DURATION + INTRO_WARNING_DURATION);
            int remainingCount = Math.max(1, 3 - (int) countdownElapsed);
            mainText = String.valueOf(remainingCount);
            subText = "GET READY!";
            // setColor(r,g,b,a) avoids allocating a new Color object every frame
            if (remainingCount == 1) {
                titleFont.setColor(1.0f, 0.34f, 0.30f, 1f);
            } else {
                titleFont.setColor(0.98f, 0.88f, 0.36f, 1f);
            }
        }

        layout.setText(titleFont, mainText);
        titleFont.draw(batch, mainText, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 405f);

        bodyFont.setColor(0.88f, 0.93f, 0.98f, 1f);
        layout.setText(bodyFont, subText);
        bodyFont.draw(batch, subText, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 332f);

        titleFont.setColor(Color.WHITE);
        bodyFont.setColor(Color.WHITE);
    }

    private ButoIjoBoss findActiveBoss() {
        for (Enemy enemy : activeEnemies) {
            if (enemy instanceof ButoIjoBoss && !enemy.isDead()) {
                return (ButoIjoBoss) enemy;
            }
        }
        return null;
    }

    private void spawnParticles(float x, float y, int count, Color color) {
        for (int i = 0; i < count; i++) {
            SparkParticle p = new SparkParticle();
            double angle = fxRandom.nextDouble() * Math.PI * 2.0;
            float speed = 60f + fxRandom.nextFloat() * 190f;
            p.x = x;
            p.y = y;
            p.vx = (float) Math.cos(angle) * speed;
            p.vy = (float) Math.sin(angle) * speed;
            p.maxLife = 0.22f + fxRandom.nextFloat() * 0.25f;
            p.life = p.maxLife;
            p.size = 4f + fxRandom.nextFloat() * 5f;
            p.color = color;
            particles.add(p);
        }
    }

    private void updateParticles(float dt) {
        Iterator<SparkParticle> it = particles.iterator();
        while (it.hasNext()) {
            SparkParticle p = it.next();
            p.life -= dt;
            if (p.life <= 0f) {
                it.remove();
                continue;
            }
            p.x += p.vx * dt;
            p.y += p.vy * dt;
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
