package com.groupd.frontend.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.Main;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.AudioManager;
import com.groupd.frontend.core.GameManager;
import com.groupd.frontend.core.SaveManager;
import com.groupd.frontend.screen.ui.LeaderboardOverlay;
import com.groupd.frontend.screen.ui.StageSelectOverlay;
import com.groupd.frontend.screen.ui.UiButton;
import com.groupd.frontend.screen.vfx.VfxManager;

import java.util.Locale;

/**
 * Main Menu Screen with Start New Game, Continue Last Stage, Unlocked Stage Select,
 * Top-5 Arcade Leaderboard / Name Editor, and Quit.
 */
public class MainMenuScreen extends ScreenAdapter {
    private enum MenuModal {
        NONE,
        STAGE_SELECT,
        LEADERBOARD
    }

    private static final Color START_BTN_COLOR = new Color(0.68f, 0.16f, 0.20f, 0.95f);
    private static final Color CONTINUE_ENABLED_COLOR = new Color(0.16f, 0.44f, 0.56f, 0.95f);
    private static final Color CONTINUE_DISABLED_COLOR = new Color(0.20f, 0.22f, 0.26f, 0.72f);
    private static final Color SECONDARY_BTN_COLOR = new Color(0.22f, 0.32f, 0.46f, 0.95f);
    private static final Color QUIT_BTN_COLOR = new Color(0.24f, 0.24f, 0.30f, 0.95f);

    private final Main game;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final Vector3 mouseWorld;
    private final GlyphLayout layout;
    private final VfxManager ambientVfx;

    private final UiButton startNewGameBtn;
    private final UiButton continueBtn;
    private final UiButton stageSelectBtn;
    private final UiButton leaderboardBtn;
    private final UiButton quitBtn;

    private final StageSelectOverlay stageSelectOverlay;
    private final LeaderboardOverlay leaderboardOverlay;
    private final InputAdapter inputProcessor;

    private MenuModal activeModal;
    private float animTime;
    private String noticeMessage;
    private float noticeTimer;

    public MainMenuScreen(Main game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera);
        this.mouseWorld = new Vector3();
        this.layout = new GlyphLayout();
        this.ambientVfx = new VfxManager();

        float btnW = 440f;
        float btnH = 54f;
        float centerX = (GameConfig.WORLD_WIDTH - btnW) * 0.5f;

        this.startNewGameBtn = new UiButton(centerX, 372f, btnW, btnH, "START NEW GAME", START_BTN_COLOR);
        this.continueBtn = new UiButton(centerX, 304f, btnW, btnH, "CONTINUE LAST STAGE", CONTINUE_ENABLED_COLOR);
        this.stageSelectBtn = new UiButton(centerX, 236f, btnW, btnH, "STAGE SELECT", SECONDARY_BTN_COLOR);
        this.leaderboardBtn = new UiButton(centerX, 168f, btnW, btnH, "TOP SCORES", SECONDARY_BTN_COLOR);
        this.quitBtn = new UiButton(centerX, 100f, btnW, btnH, "QUIT", QUIT_BTN_COLOR);

        this.stageSelectOverlay = new StageSelectOverlay();
        this.leaderboardOverlay = new LeaderboardOverlay();
        this.inputProcessor = createInputProcessor();

        this.activeModal = MenuModal.NONE;
        this.animTime = 0f;
        this.noticeMessage = "";
        this.noticeTimer = 0f;
    }

    private InputAdapter createInputProcessor() {
        return new InputAdapter() {
            @Override
            public boolean keyTyped(char character) {
                if (activeModal == MenuModal.LEADERBOARD) {
                    leaderboardOverlay.handleCharTyped(character);
                    return true;
                }
                return false;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (game.isTransitioning()) {
                    return false;
                }
                if (activeModal != MenuModal.NONE) {
                    if (keycode == Input.Keys.ESCAPE
                            || (activeModal == MenuModal.LEADERBOARD && keycode == Input.Keys.ENTER)) {
                        if (activeModal == MenuModal.LEADERBOARD) {
                            leaderboardOverlay.commitName();
                        }
                        playClick();
                        activeModal = MenuModal.NONE;
                        return true;
                    }
                    return false;
                }
                if (keycode == Input.Keys.M) {
                    AudioManager am = game.getAudioManager();
                    if (am != null) {
                        am.toggleMute();
                        showNotice(am.isMuted() ? "Audio Muted" : "Audio Unmuted", 1.5f);
                    }
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (game.isTransitioning() || button != Input.Buttons.LEFT) {
                    return false;
                }
                mouseWorld.set(screenX, screenY, 0f);
                viewport.unproject(mouseWorld);

                if (activeModal == MenuModal.STAGE_SELECT) {
                    int selected = stageSelectOverlay.handleClick(mouseWorld.x, mouseWorld.y);
                    if (selected == -1) {
                        playClick();
                        activeModal = MenuModal.NONE;
                    } else if (selected >= GameConfig.MIN_STAGE) {
                        playClick();
                        GameManager.getInstance().resetSession(selected);
                        game.transitionTo(new GameplayScreen(game, selected));
                    } else if (stageSelectOverlay.isLockedStageClicked(mouseWorld.x, mouseWorld.y)) {
                        showNotice("Clear earlier stages to unlock this stage!", 2.0f);
                    }
                    return true;
                }
                if (activeModal == MenuModal.LEADERBOARD) {
                    if (leaderboardOverlay.isCloseClicked(mouseWorld.x, mouseWorld.y)) {
                        playClick();
                        leaderboardOverlay.commitName();
                        activeModal = MenuModal.NONE;
                    }
                    return true;
                }

                SaveManager saveManager = SaveManager.getInstance();
                if (startNewGameBtn.contains(mouseWorld.x, mouseWorld.y)) {
                    playClick();
                    saveManager.overwriteNewGame();
                    GameManager.getInstance().resetSession(GameConfig.MIN_STAGE);
                    game.transitionTo(new GameplayScreen(game, GameConfig.MIN_STAGE));
                    return true;
                } else if (continueBtn.contains(mouseWorld.x, mouseWorld.y)) {
                    playClick();
                    if (saveManager.hasSaveData()) {
                        int lastStage = saveManager.loadLastStage();
                        GameManager.getInstance().resetSession(lastStage);
                        game.transitionTo(new GameplayScreen(game, lastStage));
                    } else {
                        showNotice("No auto-save found yet! Click 'Start New Game' to begin Stage 1.", 2.5f);
                    }
                    return true;
                } else if (stageSelectBtn.contains(mouseWorld.x, mouseWorld.y)) {
                    playClick();
                    activeModal = MenuModal.STAGE_SELECT;
                    return true;
                } else if (leaderboardBtn.contains(mouseWorld.x, mouseWorld.y)) {
                    playClick();
                    leaderboardOverlay.open();
                    activeModal = MenuModal.LEADERBOARD;
                    return true;
                } else if (quitBtn.contains(mouseWorld.x, mouseWorld.y)) {
                    playClick();
                    Gdx.app.exit();
                    return true;
                }
                return false;
            }
        };
    }

    private void playClick() {
        AudioManager am = game.getAudioManager();
        if (am != null) {
            am.playUiClick();
        }
    }

    private void showNotice(String msg, float duration) {
        this.noticeMessage = msg;
        this.noticeTimer = duration;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(inputProcessor);
        AudioManager am = game.getAudioManager();
        if (am != null) {
            am.playMusic(AudioManager.MusicTrack.MAIN_MENU);
        }
    }

    @Override
    public void hide() {
        if (Gdx.input.getInputProcessor() == inputProcessor) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {
        hide();
        ambientVfx.clear();
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 0.05f);
        animTime += dt;
        ambientVfx.update(dt, 1);
        if (noticeTimer > 0f) {
            noticeTimer = Math.max(0f, noticeTimer - dt);
        }

        ScreenUtils.clear(0.03f, 0.04f, 0.08f, 1f);
        viewport.apply();
        camera.update();

        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        viewport.unproject(mouseWorld);

        SpriteBatch batch = game.getBatch();
        AssetLoader assets = AssetLoader.getInstance();
        Texture pixel = assets.getWhitePixel();
        BitmapFont titleFont = assets.getTitleFont();
        BitmapFont headingFont = assets.getHeadingFont();
        BitmapFont bodyFont = assets.getBodyFont();
        BitmapFont smallFont = assets.getSmallFont();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        batch.draw(assets.getSkyBackdrop(), 0f, GameConfig.HORIZON_Y, GameConfig.WORLD_WIDTH,
                GameConfig.WORLD_HEIGHT - GameConfig.HORIZON_Y);
        batch.draw(assets.getGroundBackdrop(), 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.HORIZON_Y);
        ambientVfx.renderAmbientWisps(batch, pixel);

        // Restrained, eerie background silhouettes (subtle slow drift rather than bouncy motion)
        float floatOffset = MathUtils.sin(animTime * 1.15f) * 5.5f;
        float hopWave = Math.max(0f, MathUtils.sin(animTime * 2.2f));
        float hopOffset = hopWave * hopWave * 6.5f;
        batch.setColor(1f, 1f, 1f, 0.42f);
        batch.draw(assets.getFlyingNormalTex(), 120f, 470f + floatOffset, 88f, 94f);
        batch.draw(assets.getFlyingGlassCannonTex(), 1060f, 490f - floatOffset, 84f, 88f);
        batch.draw(assets.getGroundNormalTex(), 165f, 130f + hopOffset, 76f, 90f);
        batch.draw(assets.getGroundTankTex(), 1020f, 120f, 108f, 108f);
        batch.setColor(Color.WHITE);

        batch.setColor(0.02f, 0.03f, 0.06f, 0.62f);
        batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        batch.setColor(Color.WHITE);

        String title = "KLIWON";
        titleFont.setColor(0.96f, 0.93f, 0.86f, 1f);
        layout.setText(titleFont, title);
        titleFont.draw(batch, title, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 642f);
        titleFont.setColor(Color.WHITE);

        String subtitle = "Indonesian Folklore Exorcist Shooter  |  Group D OOP Final Project";
        bodyFont.setColor(0.76f, 0.84f, 0.92f, 1f);
        layout.setText(bodyFont, subtitle);
        bodyFont.draw(batch, subtitle, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 558f);

        SaveManager saveManager = SaveManager.getInstance();
        boolean hasSave = saveManager.hasSaveData();
        int savedStage = saveManager.loadLastStage();
        int highestUnlocked = saveManager.getHighestStageUnlocked();

        String bestInfo = "Exorcist: " + saveManager.getPlayerName()
                + "   |   Best Score: " + saveManager.getBestScore()
                + (hasSave ? "   |   Auto-Save: Stage " + savedStage : "   |   No Save Data Yet");
        smallFont.setColor(0.95f, 0.82f, 0.45f, 1f);
        layout.setText(smallFont, bestInfo);
        smallFont.draw(batch, bestInfo, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 505f);

        boolean hoverMenu = (activeModal == MenuModal.NONE);
        startNewGameBtn.updateHover(hoverMenu ? mouseWorld.x : -999f, hoverMenu ? mouseWorld.y : -999f);
        startNewGameBtn.render(batch, pixel, headingFont);

        String continueLabel = hasSave
                ? "CONTINUE LAST STAGE (STAGE " + savedStage + ")"
                : "CONTINUE LAST STAGE (NO SAVE)";
        continueBtn.setLabel(continueLabel);
        continueBtn.setEnabled(hasSave);
        continueBtn.setBaseColor(hasSave ? CONTINUE_ENABLED_COLOR : CONTINUE_DISABLED_COLOR);
        continueBtn.updateHover(hoverMenu ? mouseWorld.x : -999f, hoverMenu ? mouseWorld.y : -999f);
        continueBtn.render(batch, pixel, headingFont);

        stageSelectBtn.setLabel("STAGE SELECT (" + highestUnlocked + "/" + GameConfig.MAX_STAGE + " UNLOCKED)");
        stageSelectBtn.updateHover(hoverMenu ? mouseWorld.x : -999f, hoverMenu ? mouseWorld.y : -999f);
        stageSelectBtn.render(batch, pixel, headingFont);

        leaderboardBtn.updateHover(hoverMenu ? mouseWorld.x : -999f, hoverMenu ? mouseWorld.y : -999f);
        leaderboardBtn.render(batch, pixel, headingFont);

        quitBtn.updateHover(hoverMenu ? mouseWorld.x : -999f, hoverMenu ? mouseWorld.y : -999f);
        quitBtn.render(batch, pixel, headingFont);

        if (noticeTimer > 0f && !noticeMessage.isEmpty()) {
            bodyFont.setColor(1f, 0.78f, 0.30f, 1f);
            layout.setText(bodyFont, noticeMessage);
            bodyFont.draw(batch, noticeMessage, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 76f);
        }

        smallFont.setColor(0.75f, 0.80f, 0.86f, 1f);
        String legend = String.format(
                Locale.US,
                "Controls: [LMB] Shoot (%d Rounds)  |  [RMB / R] Reload (%.1fs)  |  [ESC] Pause  |  [M] Mute  |  [F3] Debug",
                GameConfig.WEAPON_MAX_AMMO,
                GameConfig.WEAPON_RELOAD_COOLDOWN);
        layout.setText(smallFont, legend);
        smallFont.draw(batch, legend, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 38f);
        bodyFont.setColor(Color.WHITE);
        smallFont.setColor(Color.WHITE);

        if (activeModal == MenuModal.STAGE_SELECT) {
            stageSelectOverlay.updateHover(mouseWorld.x, mouseWorld.y);
            stageSelectOverlay.render(batch);
        } else if (activeModal == MenuModal.LEADERBOARD) {
            leaderboardOverlay.update(dt, mouseWorld.x, mouseWorld.y);
            leaderboardOverlay.render(batch);
        }

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
