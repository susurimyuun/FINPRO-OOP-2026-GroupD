package com.groupd.frontend.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.Main;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.AudioManager;
import com.groupd.frontend.core.ComboTracker;
import com.groupd.frontend.core.GameManager;
import com.groupd.frontend.core.SaveManager;
import com.groupd.frontend.core.VisualEffectsAssets;
import com.groupd.frontend.entity.enemy.Enemy;
import com.groupd.frontend.entity.enemy.EnemyType;
import com.groupd.frontend.entity.item.TacticalPickup;
import com.groupd.frontend.entity.item.WeaponDrop;
import com.groupd.frontend.entity.player.Player;
import com.groupd.frontend.factory.EnemyFactory;
import com.groupd.frontend.factory.StageWaveGenerator;
import com.groupd.frontend.factory.TacticalPickupFactory;
import com.groupd.frontend.factory.WeaponDropFactory;
import com.groupd.frontend.input.ReloadCommand;
import com.groupd.frontend.input.ShootCommand;
import com.groupd.frontend.network.ScoreBackendClient;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameEventBus;
import com.groupd.frontend.observer.GameObserver;
import com.groupd.frontend.screen.ui.DebugOverlayRenderer;
import com.groupd.frontend.screen.ui.GameOverOverlay;
import com.groupd.frontend.screen.ui.HudRenderer;
import com.groupd.frontend.screen.ui.KliwonTheme;
import com.groupd.frontend.screen.ui.PauseOverlay;
import com.groupd.frontend.screen.ui.VictoryScreen;
import com.groupd.frontend.screen.vfx.VfxManager;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Queue;

/**
 * Core gameplay screen implementing the Air/Ground separated arena,
 * Duck Hunt-style crosshair combat, 15-bullet / 0.5s reload weapon controls,
 * 3-stage progression (ending with the Stage 3 Elite Swarm), Pause menu,
 * Memento-backed stage restarts, object-pooled VFX, hitstop, and live F3 debug
 * view.
 */
public class GameplayScreen extends ScreenAdapter implements GameObserver, ShootCommand.ShotResolver {

    private enum ScreenState {
        STAGE_INTRO,
        PLAYING,
        PAUSED,
        STAGE_CLEAR,
        GAME_OVER
    }

    private static final float INTRO_LEVEL_DURATION = 1.5f;
    private static final float INTRO_WARNING_DURATION = 1.5f;
    private static final float INTRO_COUNTDOWN_START = INTRO_LEVEL_DURATION + INTRO_WARNING_DURATION;
    private static final float INTRO_COUNTDOWN_DURATION = 3.0f;
    private static final float INTRO_TOTAL_DURATION = INTRO_COUNTDOWN_START + INTRO_COUNTDOWN_DURATION;

    private static final Color[] STAGE_SKY_TINTS = {
            new Color(0.88f, 0.94f, 1.00f, 1f),
            new Color(0.86f, 0.76f, 1.00f, 1f),
            new Color(1.00f, 0.70f, 0.68f, 1f)
    };

    private static final Color[] STAGE_GROUND_TINTS = {
            new Color(0.95f, 0.97f, 1.00f, 1f),
            new Color(0.90f, 0.85f, 0.98f, 1f),
            new Color(1.00f, 0.84f, 0.82f, 1f)
    };

    private static final Color SPARK_HIT_COLOR = new Color(1f, 0.85f, 0.30f, 1f);
    private static final Color SPARK_MISS_COLOR = new Color(0.75f, 0.78f, 0.85f, 0.8f);
    private static final Color SPARK_KILL_COLOR = new Color(0.95f, 0.36f, 0.08f, 0.92f);
    private static final Color SPARK_GOLD_COLOR = new Color(1f, 0.85f, 0.22f, 1f);
    private static final Color POPUP_SCORE_COLOR = new Color(0.96f, 0.98f, 0.72f, 1f);
    private static final Color POPUP_COMBO_COLOR = new Color(1.0f, 0.76f, 0.22f, 1f);
    private static final Color POPUP_HEAL_COLOR = new Color(0.32f, 0.98f, 0.56f, 1f);
    private static final Color POPUP_SLOW_COLOR = new Color(0.35f, 0.92f, 1.0f, 1f);
    private static final Color BANNER_VEIL_COLOR = new Color(0.055f, 0.052f, 0.048f, 0.44f);
    private static final Color BANNER_PAPER_NEUTRAL = new Color(0.94f, 0.90f, 0.84f, 1f);
    private static final Color BANNER_PAPER_WARN = new Color(0.92f, 0.87f, 0.81f, 1f);
    private static final Color BANNER_PAPER_CLEAR = new Color(0.93f, 0.89f, 0.82f, 1f);
    private static final Color BANNER_TITLE_LEVEL = KliwonTheme.CHARCOAL_SOOT;
    private static final Color BANNER_TITLE_WARN = KliwonTheme.RED_VELVET;
    private static final Color BANNER_TITLE_COUNT = KliwonTheme.CHARCOAL_SOOT;
    private static final Color BANNER_TITLE_CLEAR = KliwonTheme.AGED_BRASS;
    private static final Color BANNER_INK_MAIN = KliwonTheme.CHARCOAL_SOOT;
    private static final Color BANNER_INK_SUB = KliwonTheme.AGED_BRASS;
    private static final Color BANNER_INK_BONUS = KliwonTheme.RED_VELVET;
    private static final Color BANNER_RULE_INK = new Color(0.416f, 0.290f, 0.145f, 0.48f);

    private final Main game;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final Vector3 mouseWorld;
    private final GlyphLayout layout;

    private final Player player;
    private final EnemyFactory enemyFactory;
    private final WeaponDropFactory weaponDropFactory;
    private final TacticalPickupFactory tacticalPickupFactory;
    private final StageWaveGenerator stageWaveGenerator;
    private final HudRenderer hudRenderer;
    private final GameOverOverlay gameOverOverlay;
    private final PauseOverlay pauseOverlay;
    private final DebugOverlayRenderer debugOverlay;
    private final VfxManager vfxManager;
    private final ComboTracker comboTracker;

    private final ShootCommand shootCommand;
    private final ReloadCommand reloadCommand;
    private final InputAdapter inputProcessor;

    private final List<Enemy> activeEnemies;
    private final List<WeaponDrop> activeDrops;
    private final List<TacticalPickup> activeTacticalPickups;
    private final Queue<EnemyType> pendingSpawns;

    private int stageNumber;
    private StageWaveGenerator.StageDefinition stageDef;
    private ScreenState screenState;
    private ScreenState stateBeforePause;

    private float spawnTimer;
    private float stageClearTimer;
    private float introElapsed;
    private int lastCountdownBeep;
    private float cameraTrauma;
    private float hitstopTimer;
    private float spiritBellTimer;
    private float mistScrollU;
    private boolean systemCursorHidden;
    private boolean stageDamageTaken;
    private int stageEntryShotsFired;
    private int stageEntryShotsHit;
    private String stageBonusSummary;
    private boolean runScoreSubmitted;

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
        this.tacticalPickupFactory = new TacticalPickupFactory();
        this.stageWaveGenerator = new StageWaveGenerator();
        this.hudRenderer = new HudRenderer();
        this.gameOverOverlay = new GameOverOverlay();
        this.pauseOverlay = new PauseOverlay();
        this.debugOverlay = new DebugOverlayRenderer();
        this.vfxManager = new VfxManager();
        this.comboTracker = new ComboTracker();

        this.shootCommand = new ShootCommand(this.player, this);
        this.reloadCommand = new ReloadCommand(this.player);
        this.inputProcessor = createInputProcessor();

        this.activeEnemies = new ArrayList<Enemy>();
        this.activeDrops = new ArrayList<WeaponDrop>();
        this.activeTacticalPickups = new ArrayList<TacticalPickup>();
        this.pendingSpawns = new ArrayDeque<EnemyType>();

        this.stageNumber = Math.max(GameConfig.MIN_STAGE, Math.min(GameConfig.MAX_STAGE, stageNumber));
        loadStage(this.stageNumber, false);
    }

    private InputAdapter createInputProcessor() {
        return new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (game.isTransitioning()) {
                    return false;
                }
                if (keycode == Input.Keys.F3) {
                    debugOverlay.toggle();
                    return true;
                }
                if (keycode == Input.Keys.M) {
                    AudioManager am = game.getAudioManager();
                    if (am != null) {
                        am.toggleMute();
                        hudRenderer.showToast(am.isMuted() ? "AUDIO MUTED" : "AUDIO UNMUTED", 1.1f);
                    }
                    return true;
                }

                if (screenState == ScreenState.STAGE_INTRO) {
                    if ((keycode == Input.Keys.SPACE || keycode == Input.Keys.ENTER)
                            && introElapsed >= 0.2f
                            && introElapsed < INTRO_COUNTDOWN_START) {
                        introElapsed = INTRO_COUNTDOWN_START;
                        return true;
                    }
                    if (keycode == Input.Keys.ESCAPE) {
                        stateBeforePause = ScreenState.STAGE_INTRO;
                        screenState = ScreenState.PAUSED;
                        return true;
                    }
                    return false;
                }

                if (screenState == ScreenState.PAUSED) {
                    if (keycode == Input.Keys.ESCAPE) {
                        screenState = stateBeforePause;
                        return true;
                    }
                    return false;
                }

                if (screenState == ScreenState.GAME_OVER) {
                    if (keycode == Input.Keys.ENTER || keycode == Input.Keys.SPACE) {
                        loadStage(stageNumber, true);
                        return true;
                    }
                    if (keycode == Input.Keys.ESCAPE) {
                        finalizeAbandonedRun();
                        game.transitionTo(new MainMenuScreen(game));
                        return true;
                    }
                    return false;
                }

                if (screenState == ScreenState.PLAYING) {
                    if (keycode == Input.Keys.ESCAPE) {
                        stateBeforePause = ScreenState.PLAYING;
                        screenState = ScreenState.PAUSED;
                        return true;
                    }
                    if (keycode == Input.Keys.R) {
                        reloadCommand.execute();
                        return true;
                    }
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (game.isTransitioning()) {
                    return false;
                }
                resetCameraToCanonical();
                mouseWorld.set(screenX, screenY, 0f);
                viewport.unproject(mouseWorld);

                if (screenState == ScreenState.STAGE_INTRO) {
                    return false;
                }

                if (screenState == ScreenState.PAUSED && button == Input.Buttons.LEFT) {
                    handlePauseAction(pauseOverlay.handleClick(mouseWorld.x, mouseWorld.y));
                    return true;
                }

                if (screenState == ScreenState.GAME_OVER && button == Input.Buttons.LEFT) {
                    if (gameOverOverlay.isRestartClicked(mouseWorld.x, mouseWorld.y)) {
                        loadStage(stageNumber, true);
                        return true;
                    }
                    if (gameOverOverlay.isMenuClicked(mouseWorld.x, mouseWorld.y)) {
                        finalizeAbandonedRun();
                        game.transitionTo(new MainMenuScreen(game));
                        return true;
                    }
                    return false;
                }

                if (screenState == ScreenState.PLAYING) {
                    if (button == Input.Buttons.LEFT) {
                        AudioManager am = game.getAudioManager();
                        if (am != null) {
                            am.setShotContext(mouseWorld.x, player.isSpecialWeaponActive());
                            am.setComboStreak(comboTracker.getStreak());
                        }
                        shootCommand.executeAt(mouseWorld.x, mouseWorld.y);
                        return true;
                    }
                    if (button == Input.Buttons.RIGHT) {
                        reloadCommand.execute();
                        return true;
                    }
                }
                return false;
            }
        };
    }

    private void handlePauseAction(PauseOverlay.Action action) {
        AudioManager am = game.getAudioManager();
        if (action != PauseOverlay.Action.NONE && am != null) {
            am.playUiClick();
        }
        if (action == PauseOverlay.Action.RESUME) {
            screenState = stateBeforePause;
        } else if (action == PauseOverlay.Action.RESTART_STAGE) {
            loadStage(stageNumber, true);
        } else if (action == PauseOverlay.Action.TOGGLE_MUTE) {
            if (am != null) {
                am.toggleMute();
            }
        } else if (action == PauseOverlay.Action.CYCLE_SFX_VOL) {
            if (am != null) {
                am.cycleSfxVolume();
            }
        } else if (action == PauseOverlay.Action.CYCLE_BGM_VOL) {
            if (am != null) {
                am.cycleBgmVolume();
            }
        } else if (action == PauseOverlay.Action.MAIN_MENU) {
            finalizeAbandonedRun();
            game.transitionTo(new MainMenuScreen(game));
        }
    }

    private void finalizeAbandonedRun() {
        GameManager gm = GameManager.getInstance();
        gm.commitBestScore();
        if (gm.getScore() > 0) {
            SaveManager sm = SaveManager.getInstance();
            sm.recordLeaderboardScore(
                    sm.getPlayerName(),
                    gm.getScore(),
                    stageNumber,
                    gm.getAccuracyPercent(),
                    gm.getBestCombo());
            submitRunScoreToCloudOnce(sm.getPlayerName(), gm.getScore());
        }
    }

    private void submitRunScoreToCloudOnce(String playerName, int score) {
        if (runScoreSubmitted || score <= 0) {
            return;
        }
        runScoreSubmitted = true;
        ScoreBackendClient client = game.getBackendClient();
        if (client != null) {
            client.submitScoreAsync(playerName, score, stageNumber, null);
        }
    }

    private void loadStage(int stage, boolean isRetry) {
        this.stageNumber = Math.max(GameConfig.MIN_STAGE, Math.min(GameConfig.MAX_STAGE, stage));
        this.stageDef = stageWaveGenerator.createStage(this.stageNumber);
        this.screenState = ScreenState.STAGE_INTRO;
        this.stateBeforePause = ScreenState.STAGE_INTRO;

        GameManager gm = GameManager.getInstance();
        if (isRetry) {
            gm.restoreStageSnapshot();
        } else {
            gm.captureStageSnapshot();
        }
        gm.setCurrentStage(this.stageNumber);
        SaveManager.getInstance().saveStage(this.stageNumber);

        this.player.reset();
        this.hudRenderer.reset();
        if (isRetry) {
            this.comboTracker.reset();
        }
        AudioManager am = game.getAudioManager();
        if (am != null) {
            am.setShotContext(GameConfig.WORLD_WIDTH * 0.5f, false);
            am.setComboStreak(this.comboTracker.getStreak());
            am.playMusic(AudioManager.MusicTrack.NIGHT);
        }
        this.activeEnemies.clear();
        this.activeDrops.clear();
        this.activeTacticalPickups.clear();
        this.pendingSpawns.clear();
        this.pendingSpawns.addAll(stageDef.getEnemyQueue());
        this.vfxManager.clear();

        this.spawnTimer = stageDef.getSpawnIntervalSeconds();
        this.stageClearTimer = 0f;
        this.introElapsed = 0f;
        this.lastCountdownBeep = 4;
        this.cameraTrauma = 0f;
        this.hitstopTimer = 0f;
        this.spiritBellTimer = 0f;
        this.stageDamageTaken = false;
        this.stageEntryShotsFired = gm.getShotsFired();
        this.stageEntryShotsHit = gm.getShotsHit();
        this.stageBonusSummary = "";
        this.runScoreSubmitted = false;
    }

    private void resetCameraToCanonical() {
        camera.position.set(GameConfig.WORLD_WIDTH * 0.5f, GameConfig.WORLD_HEIGHT * 0.5f, 0f);
        camera.update();
    }

    private void addTrauma(float amount) {
        cameraTrauma = MathUtils.clamp(cameraTrauma + amount, 0f, 1f);
    }

    private void triggerHitstop(float seconds) {
        hitstopTimer = Math.max(hitstopTimer, seconds);
    }

    @Override
    public void show() {
        GameEventBus bus = GameEventBus.getInstance();
        bus.subscribe(this);
        bus.subscribe(hudRenderer);
        bus.subscribe(comboTracker);
        Gdx.input.setInputProcessor(inputProcessor);
        setSystemCursorHidden(screenState == ScreenState.PLAYING);
    }

    @Override
    public void hide() {
        GameEventBus bus = GameEventBus.getInstance();
        bus.unsubscribe(this);
        bus.unsubscribe(hudRenderer);
        bus.unsubscribe(comboTracker);
        if (Gdx.input.getInputProcessor() == inputProcessor) {
            Gdx.input.setInputProcessor(null);
        }
        setSystemCursorHidden(false);
    }

    @Override
    public void dispose() {
        hide();
        vfxManager.clear();
        debugOverlay.dispose();
    }

    @Override
    public void onGameEvent(GameEvent event, Object payload) {
        if (event == GameEvent.PLAYER_DAMAGED) {
            stageDamageTaken = true;
        } else if (event == GameEvent.PLAYER_DIED) {
            stageDamageTaken = true;
            screenState = ScreenState.GAME_OVER;
            addTrauma(0.95f);
            GameManager gm = GameManager.getInstance();
            gm.commitBestScore();
            if (gm.getScore() > 0) {
                submitRunScoreToCloudOnce(SaveManager.getInstance().getPlayerName(), gm.getScore());
            }
        } else if (event == GameEvent.ENEMY_HIT_PLAYER) {
            addTrauma(0.65f);
        } else if (event == GameEvent.SHOT_HIT) {
            GameManager.getInstance().recordBestCombo(comboTracker.getBestStreak());
        } else if (event == GameEvent.ENEMY_KILLED && payload instanceof Enemy) {
            Enemy killed = (Enemy) payload;
            GameManager.getInstance().recordKill();
            int awarded = comboTracker.applyMultiplier(killed.getScoreValue());
            GameManager.getInstance().addScore(awarded);
            GameManager.getInstance().recordBestCombo(comboTracker.getBestStreak());

            triggerHitstop(0.035f);
            addTrauma(0.28f);

            vfxManager.spawnDisintegration(
                    killed.getTexture(),
                    killed.getCenterX(),
                    killed.getCenterY(),
                    killed.getScaledWidth(),
                    killed.getScaledHeight(),
                    killed.isFacingLeft());
            vfxManager.spawnSparkBurst(killed.getCenterX(), killed.getCenterY(),
                    10, SPARK_KILL_COLOR, 45f, 165f);

            float mult = comboTracker.getMultiplier();
            String scorePopup = mult > 1.0f
                    ? String.format(Locale.US, "+%d (%.1fx)", awarded, mult)
                    : "+" + awarded;
            vfxManager.spawnFloatingText(
                    scorePopup,
                    killed.getCenterX(),
                    killed.getCenterY() + 26f,
                    mult > 1.0f ? POPUP_COMBO_COLOR : POPUP_SCORE_COLOR);

            WeaponDrop drop = weaponDropFactory.rollAndCreateDrop(killed.getCenterX(), killed.getCenterY());
            if (drop != null) {
                activeDrops.add(drop);
                vfxManager.spawnSparkBurst(drop.getCenterX(), drop.getBaseCenterY(), 14, SPARK_GOLD_COLOR, 60f,
                        210f);
                GameEventBus.getInstance().publish(GameEvent.WEAPON_DROPPED, drop);
            } else if (activeTacticalPickups.size() < 2) {
                TacticalPickup relic = tacticalPickupFactory.rollAndCreateDrop(
                        killed.getCenterX(), killed.getCenterY(), player, stageNumber, AssetLoader.getInstance());
                if (relic != null) {
                    activeTacticalPickups.add(relic);
                    vfxManager.spawnSparkBurst(relic.getCenterX(), relic.getBaseCenterY(), 14,
                            relic.getKind().getTint(), 55f, 195f);
                    GameEventBus.getInstance().publish(GameEvent.TACTICAL_PICKUP_DROPPED, relic);
                }
            }
        }
    }

    @Override
    public void resolveShotAt(float worldX, float worldY, int damage) {
        addTrauma(player.isSpecialWeaponActive() ? 0.16f : 0.08f);

        for (WeaponDrop drop : activeDrops) {
            if (drop.containsPoint(worldX, worldY)) {
                if (drop.collectBy(player)) {
                    GameManager.getInstance().recordShotHit();
                    vfxManager.spawnSparkBurst(worldX, worldY, 22, SPARK_GOLD_COLOR, 80f, 280f);
                    vfxManager.spawnFloatingText("2x SPECIAL GUN!", worldX, worldY + 24f, POPUP_COMBO_COLOR);
                    GameEventBus.getInstance().publish(GameEvent.SHOT_HIT, drop);
                    return;
                }
            }
        }

        for (TacticalPickup relic : activeTacticalPickups) {
            if (relic.containsPoint(worldX, worldY) && relic.collect()) {
                GameManager.getInstance().recordShotHit();
                if (relic.getKind() == TacticalPickup.Kind.HOLY_TALISMAN) {
                    int healed = player.heal(GameConfig.HOLY_TALISMAN_HEAL);
                    String txt = healed > 0 ? ("+" + healed + " HP MEDKIT!") : "MEDKIT FULL HP! +100 PTS";
                    if (healed == 0) {
                        GameManager.getInstance().addScore(100);
                    }
                    vfxManager.spawnSparkBurst(worldX, worldY, 22, POPUP_HEAL_COLOR, 75f, 250f);
                    vfxManager.spawnFloatingText(txt, worldX, worldY + 24f, POPUP_HEAL_COLOR);
                    hudRenderer.showToast(txt, 1.8f);
                } else {
                    spiritBellTimer = GameConfig.SPIRIT_BELL_DURATION;
                    vfxManager.spawnSparkBurst(worldX, worldY, 24, POPUP_SLOW_COLOR, 85f, 270f);
                    vfxManager.spawnFloatingText("ADDERALL! TIME SLOW!", worldX, worldY + 24f, POPUP_SLOW_COLOR);
                    hudRenderer.showToast("ADDERALL ACTIVE! ENEMIES SLOWED!", 2.0f);
                }
                GameEventBus.getInstance().publish(GameEvent.TACTICAL_PICKUP_COLLECTED, relic);
                GameEventBus.getInstance().publish(GameEvent.SHOT_HIT, relic);
                return;
            }
        }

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
            boolean killed = closestHit.takeShot(damage);
            vfxManager.spawnSparkBurst(worldX, worldY, 10,
                    damage >= 2 ? SPARK_GOLD_COLOR : SPARK_HIT_COLOR, 70f, 240f);
            if (killed) {
                activeEnemies.remove(closestHit);
            }
        } else {
            vfxManager.spawnSparkBurst(worldX, worldY, 4, SPARK_MISS_COLOR, 40f, 120f);
            GameEventBus.getInstance().publish(GameEvent.SHOT_MISSED, null);
        }
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 0.05f);

        resetCameraToCanonical();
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
        try {
            if (hide) {
                Cursor blankCursor = AssetLoader.getInstance().getBlankCursor();
                if (blankCursor != null) {
                    Gdx.graphics.setCursor(blankCursor);
                }
            } else {
                Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
            }
        } catch (Throwable ignored) {
            // Gracefully ignore if browser restricts custom cursor switching
        }
    }

    private void updateLogic(float dt) {
        if (screenState == ScreenState.PAUSED) {
            pauseOverlay.updateHover(mouseWorld.x, mouseWorld.y);
            return;
        }

        hudRenderer.update(dt);
        vfxManager.update(dt, stageNumber);
        mistScrollU = (mistScrollU + dt * 0.045f) % 1f;

        if (cameraTrauma > 0f) {
            cameraTrauma = Math.max(0f, cameraTrauma - dt * 2.1f);
        }

        if (screenState == ScreenState.STAGE_INTRO) {
            introElapsed += dt;
            if (introElapsed >= INTRO_COUNTDOWN_START && introElapsed < INTRO_TOTAL_DURATION) {
                int currentCount = MathUtils.clamp(3 - (int) (introElapsed - INTRO_COUNTDOWN_START), 1, 3);
                if (currentCount < lastCountdownBeep) {
                    lastCountdownBeep = currentCount;
                    GameEventBus.getInstance().publish(GameEvent.COUNTDOWN_TICK, Integer.valueOf(currentCount));
                }
            }
            if (introElapsed >= INTRO_TOTAL_DURATION) {
                screenState = ScreenState.PLAYING;
                spawnNextEnemy();
                spawnTimer = stageDef.getSpawnIntervalSeconds();
                GameEventBus.getInstance().publish(GameEvent.STAGE_STARTED, this.stageNumber);
            }
            return;
        }

        if (screenState == ScreenState.GAME_OVER) {
            return;
        }

        if (screenState == ScreenState.STAGE_CLEAR) {
            stageClearTimer -= dt;
            if (stageClearTimer <= 0f) {
                if (stageNumber < GameConfig.MAX_STAGE) {
                    loadStage(stageNumber + 1, false);
                } else if (!game.isTransitioning()) {
                    GameEventBus.getInstance().publish(GameEvent.GAME_WON, GameManager.getInstance().getScore());
                    game.transitionTo(new VictoryScreen(game));
                }
            }
            return;
        }

        if (hitstopTimer > 0f) {
            hitstopTimer = Math.max(0f, hitstopTimer - dt);
            return;
        }

        if (spiritBellTimer > 0f) {
            spiritBellTimer = Math.max(0f, spiritBellTimer - dt);
        }
        float enemyDt = spiritBellTimer > 0f ? dt * GameConfig.SPIRIT_BELL_TIME_SCALE : dt;

        player.update(dt);

        Iterator<WeaponDrop> dropIt = activeDrops.iterator();
        while (dropIt.hasNext()) {
            WeaponDrop drop = dropIt.next();
            drop.update(dt);
            if (!drop.isActive()) {
                dropIt.remove();
            }
        }

        Iterator<TacticalPickup> relicIt = activeTacticalPickups.iterator();
        while (relicIt.hasNext()) {
            TacticalPickup relic = relicIt.next();
            relic.update(dt);
            if (!relic.isActive()) {
                relicIt.remove();
            }
        }

        Iterator<Enemy> it = activeEnemies.iterator();
        while (it.hasNext()) {
            Enemy enemy = it.next();
            if (enemy.isDead()) {
                it.remove();
                continue;
            }
            enemy.update(enemyDt, player);
            if (enemy.isDead()) {
                it.remove();
            }
            if (player.isDead()) {
                screenState = ScreenState.GAME_OVER;
                return;
            }
        }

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

        if (activeEnemies.isEmpty() && pendingSpawns.isEmpty() && !player.isDead()) {
            screenState = ScreenState.STAGE_CLEAR;
            stageClearTimer = 2.6f;
            awardStageClearBonuses();
            GameManager.getInstance().commitBestScore();
            if (stageNumber < GameConfig.MAX_STAGE) {
                SaveManager.getInstance().saveStage(stageNumber + 1);
            }
            GameEventBus.getInstance().publish(GameEvent.STAGE_CLEARED, stageNumber);
        }
    }

    private void awardStageClearBonuses() {
        GameManager gm = GameManager.getInstance();
        int bonusTotal = 0;
        StringBuilder summary = new StringBuilder();

        if (!stageDamageTaken) {
            bonusTotal += GameConfig.NO_DAMAGE_STAGE_BONUS;
            summary.append("NO DAMAGE +").append(GameConfig.NO_DAMAGE_STAGE_BONUS);
        }

        int stageShots = gm.getShotsFired() - stageEntryShotsFired;
        int stageHits = gm.getShotsHit() - stageEntryShotsHit;
        float stageAcc = stageShots > 0 ? (stageHits * 100f) / stageShots : 0f;
        if (stageShots >= 5 && stageAcc >= GameConfig.HIGH_ACCURACY_THRESHOLD) {
            bonusTotal += GameConfig.HIGH_ACCURACY_STAGE_BONUS;
            if (summary.length() > 0) {
                summary.append("   |   ");
            }
            summary.append(String.format(Locale.US, "SHARP AIM (%.0f%%) +%d",
                    stageAcc, GameConfig.HIGH_ACCURACY_STAGE_BONUS));
        }

        if (bonusTotal > 0) {
            gm.addScore(bonusTotal);
            stageBonusSummary = summary.toString();
            GameEventBus.getInstance().publish(GameEvent.STAGE_BONUS_AWARDED, stageBonusSummary);
        } else {
            stageBonusSummary = "";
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
        viewport.apply();

        float shake = cameraTrauma * cameraTrauma * 14f;
        float shakeX = shake > 0.01f ? MathUtils.random(-shake, shake) : 0f;
        float shakeY = shake > 0.01f ? MathUtils.random(-shake, shake) : 0f;
        camera.position.set(GameConfig.WORLD_WIDTH * 0.5f + shakeX, GameConfig.WORLD_HEIGHT * 0.5f + shakeY, 0f);
        camera.update();

        SpriteBatch batch = game.getBatch();
        AssetLoader assets = AssetLoader.getInstance();
        VisualEffectsAssets vfxAssets = assets.getVfxAssets();
        Texture pixel = assets.getWhitePixel();

        int stageIdx = MathUtils.clamp(stageNumber - 1, 0, STAGE_SKY_TINTS.length - 1);
        float overscan = 16f;

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        Texture photoBackdrop = assets.getGameplayPhotoBackdrop();
        if (photoBackdrop != null) {
            Color skyTint = STAGE_SKY_TINTS[stageIdx];
            batch.setColor(skyTint.r * 0.68f, skyTint.g * 0.69f, skyTint.b * 0.73f, 1f);
            batch.draw(photoBackdrop, -overscan, -overscan,
                    GameConfig.WORLD_WIDTH + overscan * 2f, GameConfig.WORLD_HEIGHT + overscan * 2f);
        } else {
            batch.setColor(STAGE_SKY_TINTS[stageIdx]);
            batch.draw(assets.getSkyBackdrop(), -overscan, GameConfig.HORIZON_Y,
                    GameConfig.WORLD_WIDTH + overscan * 2f, GameConfig.WORLD_HEIGHT - GameConfig.HORIZON_Y + overscan);

            batch.setColor(STAGE_GROUND_TINTS[stageIdx]);
            batch.draw(assets.getGroundBackdrop(), -overscan, -overscan,
                    GameConfig.WORLD_WIDTH + overscan * 2f, GameConfig.HORIZON_Y + overscan);
        }
        batch.setColor(Color.WHITE);

        if (vfxAssets != null && vfxAssets.getHorizonMist() != null) {
            Texture mist = vfxAssets.getHorizonMist();
            batch.setColor(STAGE_SKY_TINTS[stageIdx].r, STAGE_SKY_TINTS[stageIdx].g, STAGE_SKY_TINTS[stageIdx].b,
                    0.72f);
            batch.draw(mist, -overscan, GameConfig.HORIZON_Y - 26f, GameConfig.WORLD_WIDTH + overscan * 2f, 52f,
                    mistScrollU, 0f, mistScrollU + 3.0f, 1f);
            batch.setColor(Color.WHITE);
        }

        vfxManager.renderAmbientWisps(batch, pixel);
        vfxManager.renderGhosts(batch);

        Collections.sort(activeEnemies, RENDER_DEPTH_COMPARATOR);
        for (Enemy enemy : activeEnemies) {
            enemy.render(batch, assets.getWarningRingTex());
        }

        for (WeaponDrop drop : activeDrops) {
            drop.render(batch, assets.getGoldRingTex(), assets.getSmallFont());
        }

        for (TacticalPickup relic : activeTacticalPickups) {
            relic.render(batch, assets.getGoldRingTex(), assets.getSmallFont());
        }

        vfxManager.renderAdditiveSparks(batch, pixel);
        vfxManager.renderFloatingTexts(batch, assets.getBodyFont());
        vfxManager.renderLightningOverlay(batch, pixel, stageNumber);

        if (vfxAssets != null && vfxAssets.getFlashlightOverlay() != null) {
            float lightSize = GameConfig.WORLD_WIDTH * 2.15f;
            float lightX = MathUtils.clamp(mouseWorld.x, 0f, GameConfig.WORLD_WIDTH);
            float lightY = MathUtils.clamp(mouseWorld.y, 0f, GameConfig.WORLD_HEIGHT);
            batch.draw(
                    vfxAssets.getFlashlightOverlay(),
                    lightX - lightSize * 0.5f,
                    lightY - lightSize * 0.5f,
                    lightSize,
                    lightSize);
        }

        // Restore unshaken camera for HUD, overlays, and next-frame input unprojection
        resetCameraToCanonical();
        batch.setProjectionMatrix(camera.combined);

        int remainingEnemies = activeEnemies.size() + pendingSpawns.size();
        hudRenderer.render(
                batch,
                player,
                stageNumber,
                stageDef.getTitle(),
                remainingEnemies,
                comboTracker.getStreak(),
                comboTracker.getMultiplier(),
                spiritBellTimer,
                mouseWorld.x,
                mouseWorld.y,
                screenState == ScreenState.PLAYING);

        if (screenState == ScreenState.STAGE_INTRO) {
            renderStageIntroBanner(batch, pixel, assets);
        }

        if (screenState == ScreenState.STAGE_CLEAR) {
            renderStageClearBanner(batch, pixel, assets);
        }

        if (screenState == ScreenState.PAUSED) {
            AudioManager am = game.getAudioManager();
            boolean muted = am != null && am.isMuted();
            float sfxVol = am != null ? am.getSfxVolume() : 1.0f;
            float bgmVol = am != null ? am.getBgmVolume() : 0.42f;
            pauseOverlay.render(batch, pixel, assets.getHeadingFont(),
                    assets.getBodyFont(), muted, sfxVol, bgmVol);
        }

        if (screenState == ScreenState.GAME_OVER) {
            gameOverOverlay.render(batch, stageNumber, mouseWorld.x, mouseWorld.y);
        }

        int renderCalls = batch.renderCalls;
        batch.end();

        debugOverlay.render(camera, batch, assets.getSmallFont(), activeEnemies, vfxManager, renderCalls);
    }

    private void renderStageIntroBanner(SpriteBatch batch, Texture pixel, AssetLoader assets) {
        float enterT = MathUtils.clamp(introElapsed / 0.24f, 0f, 1f);
        float enterAlpha = Interpolation.sineOut.apply(enterT);
        float riseY = (1f - enterAlpha) * 10f;

        String mainText;
        String subText;
        String footerHint;
        Color paperTint;
        Color titleColor;
        float titleScaleBoost = 1.0f;

        if (introElapsed < INTRO_LEVEL_DURATION) {
            mainText = "LEVEL " + stageNumber;
            subText = stageDef.getTitle();
            footerHint = "[SPACE / ENTER] JUMP TO 3..2..1 COUNTDOWN";
            paperTint = BANNER_PAPER_NEUTRAL;
            titleColor = BANNER_TITLE_LEVEL;
        } else if (introElapsed < INTRO_COUNTDOWN_START) {
            mainText = "THE GHOSTS ARE COMING";
            subText = stageDef.getSubtitle();
            footerHint = "[SPACE / ENTER] JUMP TO 3..2..1 COUNTDOWN";
            paperTint = BANNER_PAPER_WARN;
            titleColor = BANNER_TITLE_WARN;
        } else {
            float countdownElapsed = introElapsed - INTRO_COUNTDOWN_START;
            int remainingCount = MathUtils.clamp(3 - (int) countdownElapsed, 1, 3);
            float beatT = countdownElapsed - (float) Math.floor(countdownElapsed);
            float pop = 1f - Interpolation.pow3Out.apply(MathUtils.clamp(beatT / 0.24f, 0f, 1f));
            titleScaleBoost = 1.0f + 0.18f * pop;
            mainText = String.valueOf(remainingCount);
            subText = "GET READY!";
            footerHint = "PREPARE TO EXORCISE  |  STAGE " + stageNumber + " OF " + GameConfig.MAX_STAGE;
            paperTint = remainingCount == 1 ? BANNER_PAPER_WARN : BANNER_PAPER_NEUTRAL;
            titleColor = remainingCount == 1 ? BANNER_TITLE_WARN : BANNER_TITLE_COUNT;
        }

        drawParchmentBannerBackdrop(batch, pixel, assets, 820f, 210f, riseY, enterAlpha, paperTint);

        float centerX = GameConfig.WORLD_WIDTH * 0.5f;
        float bannerY = (GameConfig.WORLD_HEIGHT - 210f) * 0.5f - riseY;

        BitmapFont titleFont = assets.getTitleFont();
        float origTitleSX = titleFont.getData().scaleX;
        float origTitleSY = titleFont.getData().scaleY;
        titleFont.getData().setScale(origTitleSX * titleScaleBoost, origTitleSY * titleScaleBoost);
        layout.setText(titleFont, mainText);
        if (layout.width > 660f && layout.width > 0f) {
            float fit = 660f / layout.width;
            titleFont.getData().setScale(origTitleSX * titleScaleBoost * fit, origTitleSY * titleScaleBoost * fit);
            layout.setText(titleFont, mainText);
        }
        titleFont.setColor(titleColor.r, titleColor.g, titleColor.b, enterAlpha);
        titleFont.draw(batch, mainText, centerX - layout.width * 0.5f, bannerY + 148f + layout.height * 0.5f);
        titleFont.getData().setScale(origTitleSX, origTitleSY);
        titleFont.setColor(Color.WHITE);

        batch.setColor(BANNER_RULE_INK.r, BANNER_RULE_INK.g, BANNER_RULE_INK.b, BANNER_RULE_INK.a * enterAlpha);
        batch.draw(pixel, centerX - 240f, bannerY + 106f, 480f, 1.5f);
        batch.setColor(Color.WHITE);

        BitmapFont noteFont = assets.getTypewriterFont() != null ? assets.getTypewriterFont() : assets.getBodyFont();
        drawBannerNoteText(batch, noteFont, subText, centerX, bannerY + 89f, 680f, 0.88f,
                BANNER_INK_MAIN, enterAlpha);
        drawBannerNoteText(batch, noteFont, footerHint, centerX, bannerY + 51f, 680f, 0.66f,
                BANNER_INK_SUB, enterAlpha);
    }

    private void renderStageClearBanner(SpriteBatch batch, Texture pixel, AssetLoader assets) {
        float clearElapsed = Math.max(0f, 2.6f - stageClearTimer);
        float enterAlpha = Interpolation.sineOut.apply(MathUtils.clamp(clearElapsed / 0.24f, 0f, 1f));
        float riseY = (1f - enterAlpha) * 10f;

        drawParchmentBannerBackdrop(batch, pixel, assets, 840f, 214f, riseY, enterAlpha, BANNER_PAPER_CLEAR);

        float centerX = GameConfig.WORLD_WIDTH * 0.5f;
        float bannerY = (GameConfig.WORLD_HEIGHT - 214f) * 0.5f - riseY;

        BitmapFont titleFont = assets.getTitleFont();
        String msg = stageNumber < GameConfig.MAX_STAGE
                ? "STAGE " + stageNumber + " CLEARED!"
                : "FINAL STAGE CLEARED!";
        float origTitleSX = titleFont.getData().scaleX;
        float origTitleSY = titleFont.getData().scaleY;
        layout.setText(titleFont, msg);
        if (layout.width > 680f && layout.width > 0f) {
            float fit = 680f / layout.width;
            titleFont.getData().setScale(origTitleSX * fit, origTitleSY * fit);
            layout.setText(titleFont, msg);
        }
        titleFont.setColor(BANNER_TITLE_CLEAR.r, BANNER_TITLE_CLEAR.g, BANNER_TITLE_CLEAR.b, enterAlpha);
        titleFont.draw(batch, msg, centerX - layout.width * 0.5f, bannerY + 151f + layout.height * 0.5f);
        titleFont.getData().setScale(origTitleSX, origTitleSY);
        titleFont.setColor(Color.WHITE);

        batch.setColor(BANNER_RULE_INK.r, BANNER_RULE_INK.g, BANNER_RULE_INK.b, BANNER_RULE_INK.a * enterAlpha);
        batch.draw(pixel, centerX - 245f, bannerY + 109f, 490f, 1.5f);
        batch.setColor(Color.WHITE);

        BitmapFont noteFont = assets.getTypewriterFont() != null ? assets.getTypewriterFont() : assets.getBodyFont();
        if (!stageBonusSummary.isEmpty()) {
            drawBannerNoteText(batch, noteFont, "BONUS: " + stageBonusSummary,
                    centerX, bannerY + 92f, 700f, 0.80f, BANNER_INK_BONUS, enterAlpha);
        }
        String sub = stageNumber < GameConfig.MAX_STAGE
                ? "PROGRESS AUTO-SAVED  |  ENTERING STAGE " + (stageNumber + 1) + "..."
                : "CALCULATING FINAL EXORCIST SCORE...";
        drawBannerNoteText(batch, noteFont, sub, centerX,
                stageBonusSummary.isEmpty() ? bannerY + 76f : bannerY + 54f,
                700f, 0.68f, BANNER_INK_SUB, enterAlpha);
    }

    private void drawParchmentBannerBackdrop(SpriteBatch batch, Texture pixel, AssetLoader assets,
                                             float bannerW, float bannerH, float riseY,
                                             float alpha, Color paperTint) {
        batch.setColor(BANNER_VEIL_COLOR.r, BANNER_VEIL_COLOR.g, BANNER_VEIL_COLOR.b,
                BANNER_VEIL_COLOR.a * alpha);
        batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);

        float bannerX = (GameConfig.WORLD_WIDTH - bannerW) * 0.5f;
        float bannerY = (GameConfig.WORLD_HEIGHT - bannerH) * 0.5f - riseY;
        Texture paperStrip = assets.getHudLabelPaper();
        if (paperStrip != null) {
            batch.setColor(0f, 0f, 0f, 0.54f * alpha);
            batch.draw(paperStrip, bannerX + 7f, bannerY - 9f, bannerW, bannerH);
            batch.setColor(paperTint.r, paperTint.g, paperTint.b, alpha);
            batch.draw(paperStrip, bannerX, bannerY, bannerW, bannerH);
        } else {
            batch.setColor(0.08f, 0.06f, 0.06f, 0.86f * alpha);
            batch.draw(pixel, bannerX, bannerY, bannerW, bannerH);
        }
        batch.setColor(Color.WHITE);
    }

    private void drawBannerNoteText(SpriteBatch batch, BitmapFont font, String text,
                                    float centerX, float topY, float maxW, float relScale,
                                    Color color, float alpha) {
        float origSX = font.getData().scaleX;
        float origSY = font.getData().scaleY;
        font.getData().setScale(origSX * relScale, origSY * relScale);
        layout.setText(font, text);
        if (layout.width > maxW && layout.width > 0f) {
            float fit = maxW / layout.width;
            font.getData().setScale(origSX * relScale * fit, origSY * relScale * fit);
            layout.setText(font, text);
        }
        font.setColor(color.r, color.g, color.b, color.a * alpha);
        font.draw(batch, text, centerX - layout.width * 0.5f, topY);
        font.setColor(Color.WHITE);
        font.getData().setScale(origSX, origSY);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
