package com.groupd.frontend.screen;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.Main;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.AudioManager;
import com.groupd.frontend.core.GameManager;
import com.groupd.frontend.core.SaveManager;
import com.groupd.frontend.core.VisualEffectsAssets;
import com.groupd.frontend.network.ScoreBackendClient;
import com.groupd.frontend.network.ScoreEntry;
import com.groupd.frontend.screen.ui.KliwonTheme;
import com.groupd.frontend.screen.ui.LeaderboardOverlay;
import com.groupd.frontend.screen.ui.MenuAnimations;
import com.groupd.frontend.screen.ui.StageSelectOverlay;

/**
 * Analog-Horror Confidential Dossier Main Menu composed from 8 independent
 * high-resolution mipmapped layers ({@code assets/ui/menu/*.png}):
 * {@code bg.png}, {@code logo.png}, {@code file.png}, {@code play.png},
 * {@code exit.png}, {@code portrait.png}, {@code ghost.png}, and {@code mystery.png}.
 *
 * Incorporates the choreographed staggered pop-in entrance, gentle frame sway
 * and polaroid float ({@link MenuAnimations}), opposing left/right parallax,
 * authentic Cutive Mono typewriter {@code NAME:} input on {@code file.png},
 * smooth fade-to-black exit curtain, and diegetic navigation to Stage Select,
 * Top-5 Hall of Exorcists, and folklore evidence notes.
 */
public class MainMenuScreen extends ScreenAdapter {
    private enum MenuModal {
        NONE,
        STAGE_SELECT,
        LEADERBOARD
    }

    // Layered 1280x720 composition (scaled 4:3 cleanly from the 960x540 design)
    private static final float LOGO_X = 376f;
    private static final float LOGO_Y = 539f;
    private static final float LOGO_W = 533f;
    private static final float LOGO_H = 169f;

    private static final float PORTRAIT_X = 67f;
    private static final float PORTRAIT_Y = 141f;
    private static final float PORTRAIT_W = 307f;
    private static final float PORTRAIT_H = 393f;

    private static final float FILE_X = 437f;
    private static final float FILE_Y = 19f;
    private static final float FILE_W = 400f;
    private static final float FILE_H = 523f;

    // play.png & exit.png are 840x418; visible torn paper+tape fills bottom 61%
    private static final float PLAY_DRAW_X = 517f;
    private static final float PLAY_DRAW_Y = 215f;
    private static final float PLAY_DRAW_W = 240f;
    private static final float PLAY_DRAW_H = 119f;

    private static final float EXIT_DRAW_X = 517f;
    private static final float EXIT_DRAW_Y = 108f;
    private static final float EXIT_DRAW_W = 240f;
    private static final float EXIT_DRAW_H = 119f;

    private static final float GHOST_X = 1013f;
    private static final float GHOST_Y = 280f;
    private static final float GHOST_W = 207f;
    private static final float GHOST_H = 307f;
    private static final float GHOST_BASE_ROT = 5f;

    private static final float MYSTERY_X = 933f;
    private static final float MYSTERY_Y = 53f;
    private static final float MYSTERY_W = 253f;
    private static final float MYSTERY_H = 180f;
    private static final float MYSTERY_BASE_ROT = -7f;

    // Opposing parallax amplitudes (scaled from 3px portrait / 6px photos at 960x540)
    private static final float BG_PARALLAX = 5f;
    private static final float PORTRAIT_PARALLAX = 4f;
    private static final float PHOTO_PARALLAX = 8f;

    // Staggered pop-in choreography delays & rises
    private static final float LOGO_DELAY = 0.05f;
    private static final float PORTRAIT_DELAY = 0.20f;
    private static final float FILE_DELAY = 0.28f;
    private static final float GHOST_DELAY = 0.42f;
    private static final float MYSTERY_DELAY = 0.55f;
    private static final float PLAY_DELAY = 0.60f;
    private static final float EXIT_DELAY = 0.73f;

    // Interactive world-space hitboxes aligned to visible opaque bounds
    private static final Rectangle NAME_FIELD_BOUNDS = new Rectangle(488f, 344f, 274f, 38f);
    private static final Rectangle PLAY_BOUNDS = new Rectangle(519f, 217f, 226f, 72f);
    private static final Rectangle EXIT_BOUNDS = new Rectangle(519f, 110f, 226f, 72f);
    private static final Rectangle CONFIDENTIAL_BOUNDS = new Rectangle(645f, 416f, 126f, 62f);
    private static final Rectangle PORTRAIT_BOUNDS = new Rectangle(PORTRAIT_X + 6f, PORTRAIT_Y + 6f,
            PORTRAIT_W - 12f, PORTRAIT_H - 12f);
    private static final Rectangle GHOST_BOUNDS = new Rectangle(1005f, 274f, 222f, 318f);
    private static final Rectangle MYSTERY_BOUNDS = new Rectangle(926f, 48f, 266f, 190f);

    // Ambient lighting focal points aligned to artwork layers
    private static final float EYE_CENTER_X = 762f;
    private static final float EYE_CENTER_Y = 600f;
    private static final float PORTRAIT_GLOW_X = 222f;
    private static final float PORTRAIT_GLOW_Y = 347f;
    private static final float ROSE_EYE_X = 1094f;
    private static final float ROSE_EYE_Y = 440f;
    private static final float PENTAGRAM_X = 715f;
    private static final float PENTAGRAM_Y = 168f;

    // Inline Cutive Mono typewriter NAME: coordinates on file.png
    private static final float NAME_LABEL_X = 493f;
    private static final float NAME_VALUE_X = 582f;
    private static final float NAME_TEXT_TOP_Y = 374f;
    private static final float NAME_LINE_Y = 353f;
    private static final float NAME_LINE_END_X = 758f;
    private static final float NAME_MAX_WIDTH = 172f;
    private static final float FOOTER_RIGHT_MAX_WIDTH = 405f;
    private static final float EXIT_FADE_DURATION = 0.40f;

    private static final Color NAME_LINE_COLOR = new Color(0.416f, 0.290f, 0.145f, 0.62f);
    private static final Color NAME_CARET_COLOR = KliwonTheme.RED_VELVET;
    private static final Color TAG_BG_COLOR = new Color(0.102f, 0.098f, 0.090f, 0.88f);
    private static final Color STAMP_TAG_COLOR = KliwonTheme.RED_VELVET;
    private static final Color FOOTER_MUTED_COLOR = new Color(0.733f, 0.651f, 0.569f, 0.62f);
    private static final Color FOOTER_HINT_COLOR = new Color(0.706f, 0.573f, 0.427f, 0.92f);
    private static final Color NOTICE_COLOR = KliwonTheme.REAL_BUTTERCREAM;

    private static final String[] EVIDENCE_NOTES = {
        "CASE #01: KUNTILANAK SWOOPS FROM ABOVE...",
        "CASE #02: POCONG HOPS IN THE COURTYARD...",
        "CASE #03: STAGE 3 IS A 3:1 ELITE SWARM...",
        "CASE #04: SHOOT MEDKIT OR ADDERALL..."
    };

    private static final int DUST_MOTE_COUNT = 18;

    private final Main game;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final Vector3 mouseWorld;
    private final GlyphLayout layout;

    private final StageSelectOverlay stageSelectOverlay;
    private final LeaderboardOverlay leaderboardOverlay;
    private final InputAdapter inputProcessor;

    private final StringBuilder nameBuffer;
    private boolean editingName;

    private final float[] moteX;
    private final float[] moteY;
    private final float[] moteSpeedY;
    private final float[] moteSize;
    private final float[] motePhase;

    private MenuModal activeModal;
    private float animTime;
    private float bgOffsetX;
    private float leftGroupX;
    private float rightGroupX;
    private float vignetteX;
    private float vignetteY;

    private float playHover;
    private float exitHover;
    private float nameHover;
    private float confidentialHover;
    private float portraitHover;
    private float ghostHover;
    private float mysteryHover;
    private float evidenceFlickerTimer;
    private int evidenceIndex;

    private boolean exitingGame;
    private float exitFadeAlpha;

    private String noticeMessage;
    private float noticeTimer;

    public MainMenuScreen(Main game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera);
        this.mouseWorld = new Vector3();
        this.layout = new GlyphLayout();

        this.stageSelectOverlay = new StageSelectOverlay();
        this.leaderboardOverlay = new LeaderboardOverlay();
        this.nameBuffer = new StringBuilder();
        syncNameFromSave();
        this.editingName = false;

        this.moteX = new float[DUST_MOTE_COUNT];
        this.moteY = new float[DUST_MOTE_COUNT];
        this.moteSpeedY = new float[DUST_MOTE_COUNT];
        this.moteSize = new float[DUST_MOTE_COUNT];
        this.motePhase = new float[DUST_MOTE_COUNT];
        for (int i = 0; i < DUST_MOTE_COUNT; i++) {
            moteX[i] = MathUtils.random(20f, GameConfig.WORLD_WIDTH - 20f);
            moteY[i] = MathUtils.random(20f, GameConfig.WORLD_HEIGHT - 20f);
            moteSpeedY[i] = MathUtils.random(6f, 16f);
            moteSize[i] = MathUtils.random(1.8f, 3.4f);
            motePhase[i] = MathUtils.random(0f, MathUtils.PI2);
        }

        this.inputProcessor = createInputProcessor();
        this.activeModal = MenuModal.NONE;
        this.animTime = 0f;
        this.bgOffsetX = 0f;
        this.leftGroupX = 0f;
        this.rightGroupX = 0f;
        this.vignetteX = GameConfig.WORLD_WIDTH * 0.5f;
        this.vignetteY = GameConfig.WORLD_HEIGHT * 0.5f;
        this.evidenceFlickerTimer = 0f;
        this.evidenceIndex = 0;
        this.exitingGame = false;
        this.exitFadeAlpha = 0f;
        this.noticeMessage = "";
        this.noticeTimer = 0f;
    }

    private void syncNameFromSave() {
        nameBuffer.setLength(0);
        nameBuffer.append(SaveManager.getInstance().getPlayerName());
    }

    private void commitInlineName() {
        if (!editingName) {
            return;
        }
        SaveManager.getInstance().setPlayerName(nameBuffer.toString());
        syncNameFromSave();
        editingName = false;
    }

    private void triggerPlayAction() {
        if (exitingGame || game.isTransitioning()) {
            return;
        }
        commitInlineName();
        playClick();
        SaveManager saveManager = SaveManager.getInstance();
        boolean hasProgress = saveManager.hasSaveData()
                && (saveManager.getHighestStageUnlocked() > GameConfig.MIN_STAGE
                || saveManager.loadLastStage() > GameConfig.MIN_STAGE);
        if (hasProgress) {
            activeModal = MenuModal.STAGE_SELECT;
        } else {
            startStageRun(GameConfig.MIN_STAGE, true);
        }
    }

    private void triggerExitAction() {
        if (exitingGame || game.isTransitioning()) {
            return;
        }
        commitInlineName();
        playClick();
        if (Gdx.app != null && Gdx.app.getType() == Application.ApplicationType.WebGL) {
            showNotice("CLOSE BROWSER TAB TO EXIT", 2.5f);
            return;
        }
        exitingGame = true;
        exitFadeAlpha = 0f;
    }

    private void startStageRun(int stage, boolean overwriteNewGame) {
        if (overwriteNewGame) {
            SaveManager.getInstance().overwriteNewGame();
        }
        GameManager.getInstance().resetSession(stage);
        game.transitionTo(new GameplayScreen(game, stage));
    }

    private InputAdapter createInputProcessor() {
        return new InputAdapter() {
            @Override
            public boolean keyTyped(char character) {
                if (game.isTransitioning() || exitingGame) {
                    return false;
                }
                if (activeModal == MenuModal.LEADERBOARD) {
                    leaderboardOverlay.handleCharTyped(character);
                    return true;
                }
                if (activeModal == MenuModal.NONE && editingName) {
                    if (character == '\b') {
                        if (nameBuffer.length() > 0) {
                            nameBuffer.deleteCharAt(nameBuffer.length() - 1);
                        }
                        return true;
                    }
                    if (nameBuffer.length() < 14 && ((character >= 'A' && character <= 'Z')
                            || (character >= 'a' && character <= 'z')
                            || (character >= '0' && character <= '9')
                            || character == '_' || character == '-' || character == ' ')) {
                        nameBuffer.append(character);
                        return true;
                    }
                    return true;
                }
                return false;
            }

            @Override
            public boolean keyDown(int keycode) {
                AudioManager unlockAm = game.getAudioManager();
                if (unlockAm != null) {
                    unlockAm.ensureMusicPlaying();
                }
                if (game.isTransitioning() || exitingGame) {
                    return false;
                }
                if (activeModal != MenuModal.NONE) {
                    if (keycode == Input.Keys.ESCAPE
                            || (activeModal == MenuModal.LEADERBOARD && keycode == Input.Keys.ENTER)) {
                        if (activeModal == MenuModal.LEADERBOARD) {
                            leaderboardOverlay.commitName();
                            syncNameFromSave();
                        }
                        playClick();
                        activeModal = MenuModal.NONE;
                        return true;
                    }
                    return false;
                }
                if (editingName) {
                    if (keycode == Input.Keys.ENTER || keycode == Input.Keys.ESCAPE) {
                        commitInlineName();
                        playClick();
                        showNotice("Exorcist Name Saved: " + SaveManager.getInstance().getPlayerName(), 1.8f);
                        return true;
                    }
                    // Consume keys while typing so hotkeys (such as M) do not trigger
                    return true;
                }
                if (keycode == Input.Keys.M) {
                    AudioManager am = game.getAudioManager();
                    if (am != null) {
                        am.toggleMute();
                        showNotice(am.isMuted() ? "Audio Muted" : "Audio Unmuted", 1.5f);
                    }
                    return true;
                }
                if (keycode == Input.Keys.ENTER && MenuAnimations.isButtonReady(animTime, PLAY_DELAY)) {
                    triggerPlayAction();
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                AudioManager unlockAm = game.getAudioManager();
                if (unlockAm != null) {
                    unlockAm.ensureMusicPlaying();
                }
                if (game.isTransitioning() || exitingGame || button != Input.Buttons.LEFT) {
                    return false;
                }
                mouseWorld.set(screenX, screenY, 0f);
                viewport.unproject(mouseWorld);

                if (activeModal == MenuModal.STAGE_SELECT) {
                    int action = stageSelectOverlay.handleClick(mouseWorld.x, mouseWorld.y);
                    if (action == StageSelectOverlay.ACTION_CLOSE) {
                        playClick();
                        activeModal = MenuModal.NONE;
                    } else if (action == StageSelectOverlay.ACTION_NEW_GAME) {
                        playClick();
                        startStageRun(GameConfig.MIN_STAGE, true);
                    } else if (action == StageSelectOverlay.ACTION_CONTINUE) {
                        playClick();
                        int lastStage = SaveManager.getInstance().loadLastStage();
                        startStageRun(lastStage, false);
                    } else if (action >= GameConfig.MIN_STAGE) {
                        playClick();
                        startStageRun(action, false);
                    } else if (stageSelectOverlay.isLockedStageClicked(mouseWorld.x, mouseWorld.y)) {
                        showNotice("Clear earlier stages to unlock this case!", 2.0f);
                    }
                    return true;
                }

                if (activeModal == MenuModal.LEADERBOARD) {
                    if (leaderboardOverlay.isCloseClicked(mouseWorld.x, mouseWorld.y)) {
                        playClick();
                        leaderboardOverlay.commitName();
                        syncNameFromSave();
                        activeModal = MenuModal.NONE;
                    }
                    return true;
                }

                float wx = mouseWorld.x;
                float wy = mouseWorld.y;

                if (MenuAnimations.isButtonReady(animTime, FILE_DELAY) && NAME_FIELD_BOUNDS.contains(wx, wy)) {
                    if (!editingName) {
                        playClick();
                        editingName = true;
                        syncNameFromSave();
                    }
                    return true;
                }

                if (editingName) {
                    commitInlineName();
                }

                if (MenuAnimations.isButtonReady(animTime, PLAY_DELAY) && PLAY_BOUNDS.contains(wx, wy)) {
                    triggerPlayAction();
                    return true;
                }
                if (MenuAnimations.isButtonReady(animTime, EXIT_DELAY) && EXIT_BOUNDS.contains(wx, wy)) {
                    triggerExitAction();
                    return true;
                }
                if (MenuAnimations.isButtonReady(animTime, FILE_DELAY) && CONFIDENTIAL_BOUNDS.contains(wx, wy)) {
                    playClick();
                    activeModal = MenuModal.STAGE_SELECT;
                    return true;
                }
                if (MenuAnimations.isButtonReady(animTime, PORTRAIT_DELAY)
                        && PORTRAIT_BOUNDS.contains(wx - leftGroupX, wy)) {
                    playClick();
                    leaderboardOverlay.open(game.getBackendClient());
                    activeModal = MenuModal.LEADERBOARD;
                    return true;
                }
                if ((MenuAnimations.isButtonReady(animTime, GHOST_DELAY)
                        && GHOST_BOUNDS.contains(wx - rightGroupX, wy))
                        || (MenuAnimations.isButtonReady(animTime, MYSTERY_DELAY)
                        && MYSTERY_BOUNDS.contains(wx - rightGroupX, wy))) {
                    playClick();
                    evidenceFlickerTimer = 0.24f;
                    showNotice(EVIDENCE_NOTES[evidenceIndex], 3.2f);
                    evidenceIndex = (evidenceIndex + 1) % EVIDENCE_NOTES.length;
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
        syncNameFromSave();
        editingName = false;
        exitingGame = false;
        exitFadeAlpha = 0f;
        animTime = 0f;
        ScoreBackendClient client = game.getBackendClient();
        if (client != null) {
            client.fetchHighestScoreAsync(new ScoreBackendClient.ScoreEntryCallback() {
                @Override
                public void onSuccess(ScoreEntry entry) {
                    if (entry != null) {
                        SaveManager.getInstance().updateBestScore(entry.getPoint());
                    }
                }

                @Override
                public void onFailure(String reason) {
                    // Offline fallback: keep local best score
                }
            });
        }
        Gdx.input.setInputProcessor(inputProcessor);
        AudioManager am = game.getAudioManager();
        if (am != null) {
            am.playMusic(AudioManager.MusicTrack.MAIN_MENU);
        }
    }

    @Override
    public void hide() {
        commitInlineName();
        if (Gdx.input.getInputProcessor() == inputProcessor) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {
        hide();
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 0.05f);
        animTime += dt;
        if (noticeTimer > 0f) {
            noticeTimer = Math.max(0f, noticeTimer - dt);
        }
        if (evidenceFlickerTimer > 0f) {
            evidenceFlickerTimer = Math.max(0f, evidenceFlickerTimer - dt);
        }
        updateDustMotes(dt);

        if (exitingGame) {
            exitFadeAlpha = Math.min(1f, exitFadeAlpha + dt / EXIT_FADE_DURATION);
            if (exitFadeAlpha >= 1f) {
                Gdx.app.exit();
                return;
            }
        }

        ScreenUtils.clear(KliwonTheme.BACKGROUND.r, KliwonTheme.BACKGROUND.g, KliwonTheme.BACKGROUND.b, 1f);
        viewport.apply();
        camera.update();

        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        viewport.unproject(mouseWorld);

        boolean interactive = (activeModal == MenuModal.NONE) && !exitingGame;
        float mouseNorm = interactive
                ? MathUtils.clamp((mouseWorld.x / GameConfig.WORLD_WIDTH - 0.5f) * 2f, -1f, 1f)
                : 0f;
        float parallaxSmooth = Math.min(1f, dt * 3.5f);
        bgOffsetX = MathUtils.lerp(bgOffsetX, -mouseNorm * BG_PARALLAX, parallaxSmooth);
        leftGroupX = MathUtils.lerp(leftGroupX, -mouseNorm * PORTRAIT_PARALLAX, parallaxSmooth);
        rightGroupX = MathUtils.lerp(rightGroupX, mouseNorm * PHOTO_PARALLAX, parallaxSmooth);

        float hx = interactive ? mouseWorld.x : -999f;
        float hy = interactive ? mouseWorld.y : -999f;
        float hoverRate = Math.min(1f, dt * 12f);

        boolean playHoverNow = MenuAnimations.isButtonReady(animTime, PLAY_DELAY) && PLAY_BOUNDS.contains(hx, hy);
        boolean exitHoverNow = MenuAnimations.isButtonReady(animTime, EXIT_DELAY) && EXIT_BOUNDS.contains(hx, hy);
        boolean nameHoverNow = editingName
                || (MenuAnimations.isButtonReady(animTime, FILE_DELAY) && NAME_FIELD_BOUNDS.contains(hx, hy));
        boolean confHoverNow = MenuAnimations.isButtonReady(animTime, FILE_DELAY)
                && CONFIDENTIAL_BOUNDS.contains(hx, hy);
        boolean portHoverNow = MenuAnimations.isButtonReady(animTime, PORTRAIT_DELAY)
                && PORTRAIT_BOUNDS.contains(hx - leftGroupX, hy);
        boolean ghostHoverNow = MenuAnimations.isButtonReady(animTime, GHOST_DELAY)
                && GHOST_BOUNDS.contains(hx - rightGroupX, hy);
        boolean mystHoverNow = MenuAnimations.isButtonReady(animTime, MYSTERY_DELAY)
                && MYSTERY_BOUNDS.contains(hx - rightGroupX, hy);

        playHover = MathUtils.lerp(playHover, playHoverNow ? 1f : 0f, hoverRate);
        exitHover = MathUtils.lerp(exitHover, exitHoverNow ? 1f : 0f, hoverRate);
        nameHover = MathUtils.lerp(nameHover, nameHoverNow ? 1f : 0f, hoverRate);
        confidentialHover = MathUtils.lerp(confidentialHover, confHoverNow ? 1f : 0f, hoverRate);
        portraitHover = MathUtils.lerp(portraitHover, portHoverNow ? 1f : 0f, hoverRate);
        ghostHover = MathUtils.lerp(ghostHover, ghostHoverNow ? 1f : 0f, hoverRate);
        mysteryHover = MathUtils.lerp(mysteryHover, mystHoverNow ? 1f : 0f, hoverRate);

        float targetVigX = MathUtils.lerp(GameConfig.WORLD_WIDTH * 0.5f,
                MathUtils.clamp(mouseWorld.x, 120f, GameConfig.WORLD_WIDTH - 120f), 0.35f);
        float targetVigY = MathUtils.lerp(GameConfig.WORLD_HEIGHT * 0.5f,
                MathUtils.clamp(mouseWorld.y, 80f, GameConfig.WORLD_HEIGHT - 80f), 0.35f);
        vignetteX = MathUtils.lerp(vignetteX, targetVigX, Math.min(1f, dt * 5f));
        vignetteY = MathUtils.lerp(vignetteY, targetVigY, Math.min(1f, dt * 5f));

        SpriteBatch batch = game.getBatch();
        AssetLoader assets = AssetLoader.getInstance();
        Texture pixel = assets.getWhitePixel();
        BitmapFont smallFont = assets.getSmallFont();
        BitmapFont typewriterFont = assets.getTypewriterFont();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // 1. Newspaper wall background
        renderBackgroundLayer(batch, assets);

        // 2. Left framed portrait (gentleSway + opposing left parallax + Top Scores)
        renderPortraitLayer(batch, assets, pixel, smallFont);

        // 3. Right pinned polaroids (ghost +5 deg & mystery -7 deg, gentleFloat + right parallax)
        renderPolaroidLayers(batch, assets, pixel, smallFont);

        // 4. Center confidential dossier folder + inline Cutive Mono NAME: + PLAY & EXIT? strips
        renderDossierLayer(batch, assets, pixel, smallFont, typewriterFont);

        // 5. Top KLIWON horror logo + breathing crimson eye glow
        renderLogoLayer(batch, assets);

        // 6. Sparse dust motes & gentle mood vignette
        renderDustMotes(batch, pixel);
        renderSoftMoodVignette(batch, assets, pixel);

        // 7. Minimalist edge footer (completely clear of dossier, portrait, and polaroids)
        renderEdgeFooter(batch, smallFont, hx, hy);

        // 8. Active modals styled to match the confidential dossier
        if (activeModal == MenuModal.STAGE_SELECT) {
            stageSelectOverlay.updateHover(mouseWorld.x, mouseWorld.y);
            stageSelectOverlay.render(batch);
        } else if (activeModal == MenuModal.LEADERBOARD) {
            leaderboardOverlay.update(dt, mouseWorld.x, mouseWorld.y);
            leaderboardOverlay.render(batch);
        }

        // 9. Smooth fade-to-black curtain on EXIT?
        if (exitingGame && exitFadeAlpha > 0.005f) {
            batch.setColor(0f, 0f, 0f, exitFadeAlpha);
            batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
            batch.setColor(Color.WHITE);
        }

        batch.end();
    }

    private void renderBackgroundLayer(SpriteBatch batch, AssetLoader assets) {
        Texture bg = assets.getMenuBgTex();
        batch.setColor(Color.WHITE);
        if (bg != null) {
            batch.draw(bg, -12f + bgOffsetX, -6f,
                    GameConfig.WORLD_WIDTH + 24f, GameConfig.WORLD_HEIGHT + 12f);
        } else {
            batch.draw(assets.getSkyBackdrop(), 0f, GameConfig.HORIZON_Y,
                    GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT - GameConfig.HORIZON_Y);
            batch.draw(assets.getGroundBackdrop(), 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.HORIZON_Y);
        }
    }

    private void renderLogoLayer(SpriteBatch batch, AssetLoader assets) {
        float alpha = MenuAnimations.popInAlpha(animTime, LOGO_DELAY);
        if (alpha <= 0.005f) {
            return;
        }
        float riseY = MenuAnimations.popInOffsetY(animTime, LOGO_DELAY, 29f);
        float scale = MenuAnimations.popInScale(animTime, LOGO_DELAY)
                * (1f + 0.007f * MathUtils.sin(animTime * 1.5f));

        Texture logo = assets.getMenuLogoTex();
        if (logo != null) {
            batch.setColor(0f, 0f, 0f, 0.44f * alpha);
            drawTransformed(batch, logo,
                    LOGO_X + 4f, LOGO_Y + riseY - 5f,
                    LOGO_W * 0.5f, LOGO_H * 0.5f, LOGO_W, LOGO_H, scale, scale, 0f);
            batch.setColor(1f, 1f, 1f, alpha);
            drawTransformed(batch, logo,
                    LOGO_X, LOGO_Y + riseY,
                    LOGO_W * 0.5f, LOGO_H * 0.5f, LOGO_W, LOGO_H, scale, scale, 0f);
            batch.setColor(Color.WHITE);
        }

        Texture ring = assets.getGoldRingTex();
        if (ring != null) {
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            float eyePulse = 0.5f + 0.5f * MathUtils.sin(animTime * 2.1f);
            float eyeAlpha = (0.11f + 0.08f * eyePulse + 0.18f * exitHover) * alpha;
            float eyeSize = 86f + 10f * eyePulse + 14f * exitHover;
            batch.setColor(0.88f, 0.06f, 0.05f, eyeAlpha);
            batch.draw(ring,
                    EYE_CENTER_X - eyeSize * 0.5f,
                    EYE_CENTER_Y + riseY - eyeSize * 0.5f,
                    eyeSize, eyeSize);
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            batch.setColor(Color.WHITE);
        }
    }

    private void renderPortraitLayer(SpriteBatch batch, AssetLoader assets, Texture pixel, BitmapFont smallFont) {
        float alpha = MenuAnimations.popInAlpha(animTime, PORTRAIT_DELAY);
        if (alpha <= 0.005f) {
            return;
        }
        float riseY = MenuAnimations.popInOffsetY(animTime, PORTRAIT_DELAY, 17f);
        float swayDeg = MenuAnimations.gentleSwayAngle(animTime, 0.8f, 2.8f);
        float scale = MenuAnimations.popInScale(animTime, PORTRAIT_DELAY) * (1f + 0.03f * portraitHover);
        float rot = swayDeg - 0.9f * portraitHover;
        float px = PORTRAIT_X + leftGroupX;
        float py = PORTRAIT_Y + riseY + 3f * portraitHover;

        Texture portrait = assets.getMenuPortraitTex();
        if (portrait != null) {
            batch.setColor(0f, 0f, 0f, (0.40f + 0.14f * portraitHover) * alpha);
            drawTransformed(batch, portrait,
                    px + 7f + 3f * portraitHover, py - 8f - 2f * portraitHover,
                    PORTRAIT_W * 0.5f, PORTRAIT_H * 0.5f, PORTRAIT_W, PORTRAIT_H,
                    scale, scale, rot);

            float bright = 0.96f + 0.04f * portraitHover;
            batch.setColor(bright, bright, bright, alpha);
            drawTransformed(batch, portrait,
                    px, py,
                    PORTRAIT_W * 0.5f, PORTRAIT_H * 0.5f, PORTRAIT_W, PORTRAIT_H,
                    scale, scale, rot);
            batch.setColor(Color.WHITE);
        }

        Texture ring = assets.getGoldRingTex();
        if (ring != null) {
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            float starPulse = 0.5f + 0.5f * MathUtils.sin(animTime * 1.7f + 1.2f);
            float starAlpha = (0.10f + 0.07f * starPulse + 0.18f * portraitHover) * alpha;
            float starSize = 112f + 14f * starPulse + 20f * portraitHover;
            batch.setColor(1.0f, 0.94f, 0.78f, starAlpha);
            batch.draw(ring,
                    PORTRAIT_GLOW_X + leftGroupX - starSize * 0.5f,
                    PORTRAIT_GLOW_Y + riseY + 3f * portraitHover - starSize * 0.5f,
                    starSize, starSize);
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            batch.setColor(Color.WHITE);
        }

        if (portraitHover > 0.01f) {
            drawDarkTag(batch, pixel, smallFont, "TOP SCORES",
                    px + PORTRAIT_W * 0.5f, PORTRAIT_Y - 16f, portraitHover * alpha);
        }
    }

    private void renderPolaroidLayers(SpriteBatch batch, AssetLoader assets, Texture pixel, BitmapFont smallFont) {
        Texture ring = assets.getGoldRingTex();

        // Top Polaroid: ghost.png ("WHO IS SHE?!") tilted +5 deg with gentleFloat
        float gAlpha = MenuAnimations.popInAlpha(animTime, GHOST_DELAY);
        if (gAlpha > 0.005f) {
            float gRise = MenuAnimations.popInOffsetY(animTime, GHOST_DELAY, 19f);
            float gFloat = MenuAnimations.gentleFloatOffset(animTime, 3.3f, 2.6f);
            float gScale = MenuAnimations.popInScale(animTime, GHOST_DELAY) * (1f + 0.032f * ghostHover);
            float gRot = GHOST_BASE_ROT + 1.2f * ghostHover;
            float gx = GHOST_X + rightGroupX;
            float gy = GHOST_Y + gRise + gFloat + 2f * ghostHover;

            Texture ghost = assets.getMenuGhostTex();
            if (ghost != null) {
                batch.setColor(0f, 0f, 0f, (0.38f + 0.14f * ghostHover) * gAlpha);
                drawTransformed(batch, ghost,
                        gx + 7f + 2f * ghostHover, gy - 8f - 2f * ghostHover,
                        GHOST_W * 0.5f, GHOST_H * 0.5f, GHOST_W, GHOST_H, gScale, gScale, gRot);

                batch.setColor(1f, 1f, 1f, gAlpha);
                drawTransformed(batch, ghost,
                        gx, gy,
                        GHOST_W * 0.5f, GHOST_H * 0.5f, GHOST_W, GHOST_H, gScale, gScale, gRot);
                batch.setColor(Color.WHITE);
            }

            if (ring != null) {
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
                float rosePulse = 0.5f + 0.5f * MathUtils.sin(animTime * 1.9f + 2.6f);
                float roseAlpha = (0.06f + 0.05f * rosePulse + 0.18f * ghostHover
                        + (evidenceFlickerTimer > 0f ? 0.25f : 0f)) * gAlpha;
                float roseSize = 68f + 8f * rosePulse + 14f * ghostHover;
                batch.setColor(0.88f, 0.08f, 0.12f, roseAlpha);
                batch.draw(ring,
                        ROSE_EYE_X + rightGroupX - roseSize * 0.5f,
                        ROSE_EYE_Y + gRise + gFloat + 2f * ghostHover - roseSize * 0.5f,
                        roseSize, roseSize);
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
                batch.setColor(Color.WHITE);
            }
        }

        // Bottom Polaroid: mystery.png ("WHY?!") tilted -7 deg with gentleFloat
        float mAlpha = MenuAnimations.popInAlpha(animTime, MYSTERY_DELAY);
        if (mAlpha > 0.005f) {
            float mRise = MenuAnimations.popInOffsetY(animTime, MYSTERY_DELAY, 19f);
            float mFloat = MenuAnimations.gentleFloatOffset(animTime, 2.4f, 3.2f);
            float mScale = MenuAnimations.popInScale(animTime, MYSTERY_DELAY) * (1f + 0.032f * mysteryHover);
            float mRot = MYSTERY_BASE_ROT - 1.4f * mysteryHover;
            float mx = MYSTERY_X + rightGroupX;
            float my = MYSTERY_Y + mRise + mFloat + 2f * mysteryHover;

            Texture mystery = assets.getMenuMysteryTex();
            if (mystery != null) {
                batch.setColor(0f, 0f, 0f, (0.38f + 0.14f * mysteryHover) * mAlpha);
                drawTransformed(batch, mystery,
                        mx + 7f + 2f * mysteryHover, my - 8f - 2f * mysteryHover,
                        MYSTERY_W * 0.5f, MYSTERY_H * 0.5f, MYSTERY_W, MYSTERY_H, mScale, mScale, mRot);

                batch.setColor(1f, 1f, 1f, mAlpha);
                drawTransformed(batch, mystery,
                        mx, my,
                        MYSTERY_W * 0.5f, MYSTERY_H * 0.5f, MYSTERY_W, MYSTERY_H, mScale, mScale, mRot);
                batch.setColor(Color.WHITE);
            }
        }

        float polHover = Math.max(ghostHover, mysteryHover);
        if (polHover > 0.01f && mAlpha > 0.01f) {
            drawDarkTag(batch, pixel, smallFont, "EVIDENCE",
                    MYSTERY_X + rightGroupX + MYSTERY_W * 0.5f, MYSTERY_Y - 12f, polHover * mAlpha);
        }
    }

    private void renderDossierLayer(SpriteBatch batch, AssetLoader assets,
            Texture pixel, BitmapFont smallFont, BitmapFont typewriterFont) {
        float fileAlpha = MenuAnimations.popInAlpha(animTime, FILE_DELAY);
        if (fileAlpha <= 0.005f) {
            return;
        }
        float fileRise = MenuAnimations.popInOffsetY(animTime, FILE_DELAY, 21f);
        float fileScale = MenuAnimations.popInScale(animTime, FILE_DELAY);

        Texture fileTex = assets.getMenuFileTex();
        if (fileTex != null) {
            batch.setColor(0f, 0f, 0f, 0.42f * fileAlpha);
            drawTransformed(batch, fileTex,
                    FILE_X + 8f, FILE_Y + fileRise - 9f,
                    FILE_W * 0.5f, FILE_H * 0.5f, FILE_W, FILE_H, fileScale, fileScale, 0f);
            batch.setColor(1f, 1f, 1f, fileAlpha);
            drawTransformed(batch, fileTex,
                    FILE_X, FILE_Y + fileRise,
                    FILE_W * 0.5f, FILE_H * 0.5f, FILE_W, FILE_H, fileScale, fileScale, 0f);
            batch.setColor(Color.WHITE);
        }

        // Subtle crimson pentagram pulse behind EXIT? when EXIT? is hovered
        Texture ring = assets.getGoldRingTex();
        if (ring != null && exitHover > 0.02f) {
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            float pentSize = 86f + 10f * MathUtils.sin(animTime * 5f);
            batch.setColor(0.86f, 0.08f, 0.06f, 0.28f * exitHover * fileAlpha);
            batch.draw(ring,
                    PENTAGRAM_X - pentSize * 0.5f,
                    PENTAGRAM_Y + fileRise - pentSize * 0.5f,
                    pentSize, pentSize);
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            batch.setColor(Color.WHITE);
        }

        // CONFIDENTIAL stamp hover feedback (Stage Select)
        if (confidentialHover > 0.01f) {
            batch.setColor(0.62f, 0.10f, 0.08f, 0.15f * confidentialHover * fileAlpha);
            batch.draw(pixel,
                    CONFIDENTIAL_BOUNDS.x + 4f, CONFIDENTIAL_BOUNDS.y + fileRise + 4f,
                    CONFIDENTIAL_BOUNDS.width - 8f, CONFIDENTIAL_BOUNDS.height - 8f);
            batch.setColor(Color.WHITE);

            drawScaledText(batch, smallFont, "STAGE SELECT",
                    CONFIDENTIAL_BOUNDS.x + CONFIDENTIAL_BOUNDS.width * 0.5f,
                    410f + fileRise,
                    0.76f, STAMP_TAG_COLOR.r, STAMP_TAG_COLOR.g, STAMP_TAG_COLOR.b,
                    confidentialHover * 0.95f * fileAlpha);
        }

        // Inline Cutive Mono typewriter NAME: field on file.png
        renderNameField(batch, pixel, typewriterFont, fileRise, fileAlpha);

        // Staggered pop-in taped PLAY & EXIT? button layers with 1.07x hover spring
        renderTapedButton(batch, assets.getMenuPlayTex(),
                PLAY_DRAW_X, PLAY_DRAW_Y + fileRise, PLAY_DRAW_W, PLAY_DRAW_H,
                PLAY_DELAY, playHover, 1.15f, false);
        renderTapedButton(batch, assets.getMenuExitTex(),
                EXIT_DRAW_X, EXIT_DRAW_Y + fileRise, EXIT_DRAW_W, EXIT_DRAW_H,
                EXIT_DELAY, exitHover, -1.25f, true);
    }

    private void renderTapedButton(SpriteBatch batch, Texture tex,
            float x, float y, float w, float h,
            float delay, float hover, float hoverTiltDeg, boolean danger) {
        if (tex == null) {
            return;
        }
        float alpha = MenuAnimations.popInAlpha(animTime, delay);
        if (alpha <= 0.005f) {
            return;
        }
        float btnRise = MenuAnimations.popInOffsetY(animTime, delay, 19f);
        float scale = MenuAnimations.popInScale(animTime, delay) * MenuAnimations.hoverScale(hover);
        float rot = hoverTiltDeg * hover;
        float liftY = 2.5f * hover;

        // Pivot around the visible paper+tape center (lower 61% of the 840x418 texture)
        float originX = w * 0.5f;
        float originY = h * 0.305f;

        batch.setColor(0f, 0f, 0f, (0.24f + 0.26f * hover) * alpha);
        drawTransformed(batch, tex,
                x + 3f + 4f * hover, y + btnRise - 3f - 4f * hover,
                originX, originY, w, h, scale, scale, rot);

        if (danger) {
            batch.setColor(1f, 1f - 0.12f * hover, 1f - 0.14f * hover, alpha);
        } else {
            batch.setColor(1f, 0.98f + 0.02f * hover, 0.94f + 0.04f * hover, alpha);
        }
        drawTransformed(batch, tex,
                x, y + btnRise + liftY,
                originX, originY, w, h, scale, scale, rot);
        batch.setColor(Color.WHITE);
    }

    private void renderNameField(SpriteBatch batch, Texture pixel, BitmapFont font,
            float fileRise, float alpha) {
        if (nameHover > 0.01f) {
            float bgAlpha = (editingName ? 0.14f : 0.09f * nameHover) * alpha;
            batch.setColor(0.45f, 0.10f, 0.08f, bgAlpha);
            batch.draw(pixel, 488f, 348f + fileRise, 274f, 30f);
            batch.setColor(Color.WHITE);
        }

        // Vintage dotted typewriter baseline across the confidential dossier
        float lineY = NAME_LINE_Y + fileRise;
        if (editingName) {
            batch.setColor(0.46f, 0.08f, 0.07f, 0.85f * alpha);
            batch.draw(pixel, NAME_VALUE_X - 4f, lineY, NAME_LINE_END_X - (NAME_VALUE_X - 4f), 2f);
        } else {
            batch.setColor(NAME_LINE_COLOR.r, NAME_LINE_COLOR.g, NAME_LINE_COLOR.b, NAME_LINE_COLOR.a * alpha);
            for (float dx = NAME_VALUE_X - 4f; dx < NAME_LINE_END_X; dx += 6f) {
                batch.draw(pixel, dx, lineY, 3f, 1.5f);
            }
        }
        batch.setColor(Color.WHITE);

        float origScaleX = font.getData().scaleX;
        float origScaleY = font.getData().scaleY;

        // "NAME:" label in authentic Cutive Mono sepia ink
        font.setColor(KliwonTheme.INK.r, KliwonTheme.INK.g, KliwonTheme.INK.b, alpha);
        font.draw(batch, "NAME:", NAME_LABEL_X, NAME_TEXT_TOP_Y + fileRise);

        boolean empty = nameBuffer.length() == 0;
        String displayText = empty ? "YOUR NAME" : nameBuffer.toString();
        layout.setText(font, displayText);
        if (layout.width > NAME_MAX_WIDTH && layout.width > 0f) {
            float fit = NAME_MAX_WIDTH / layout.width;
            font.getData().setScale(origScaleX * fit, origScaleY * fit);
            layout.setText(font, displayText);
        }

        Color textColor = empty ? KliwonTheme.PLACEHOLDER_INK : KliwonTheme.INK;
        font.setColor(textColor.r, textColor.g, textColor.b, textColor.a * alpha);
        font.draw(batch, displayText, NAME_VALUE_X, NAME_TEXT_TOP_Y + fileRise);
        font.setColor(Color.WHITE);

        if (editingName && (((int) (animTime * 2.6f)) % 2 == 0)) {
            float caretX = NAME_VALUE_X + (empty ? 0f : layout.width) + 2f;
            batch.setColor(NAME_CARET_COLOR.r, NAME_CARET_COLOR.g, NAME_CARET_COLOR.b, NAME_CARET_COLOR.a * alpha);
            batch.draw(pixel, caretX, lineY + 4f, 2f, 18f);
            batch.setColor(Color.WHITE);
        }

        font.getData().setScale(origScaleX, origScaleY);
    }

    private void drawTransformed(SpriteBatch batch, Texture tex,
            float x, float y, float originX, float originY,
            float width, float height, float scaleX, float scaleY, float rotationDeg) {
        batch.draw(tex, x, y, originX, originY, width, height, scaleX, scaleY,
                rotationDeg, 0, 0, tex.getWidth(), tex.getHeight(), false, false);
    }

    private void drawDarkTag(SpriteBatch batch, Texture pixel, BitmapFont font,
            String text, float centerX, float centerY, float alpha) {
        AssetLoader assets = AssetLoader.getInstance();
        Texture labelPaper = assets.getHudLabelPaper();
        BitmapFont tagFont = (assets.getTypewriterFont() != null) ? assets.getTypewriterFont() : font;
        float origScaleX = tagFont.getData().scaleX;
        float origScaleY = tagFont.getData().scaleY;
        float relScale = (tagFont == font) ? 0.80f : 0.72f;
        tagFont.getData().setScale(origScaleX * relScale, origScaleY * relScale);
        layout.setText(tagFont, text);

        float padX = 20f;
        float boxW = layout.width + padX * 2f;
        float boxH = 30f;
        float boxX = centerX - boxW * 0.5f;
        float boxY = centerY - boxH * 0.5f;

        if (labelPaper != null) {
            batch.setColor(0f, 0f, 0f, 0.36f * alpha);
            batch.draw(labelPaper, boxX + 3f, boxY - 3f, boxW, boxH);
            batch.setColor(0.94f, 0.90f, 0.84f, alpha);
            batch.draw(labelPaper, boxX, boxY, boxW, boxH);
            batch.setColor(Color.WHITE);
            tagFont.setColor(KliwonTheme.INK.r, KliwonTheme.INK.g, KliwonTheme.INK.b, alpha);
        } else {
            batch.setColor(TAG_BG_COLOR.r, TAG_BG_COLOR.g, TAG_BG_COLOR.b, TAG_BG_COLOR.a * alpha);
            batch.draw(pixel, boxX, boxY, boxW, boxH);
            batch.setColor(Color.WHITE);
            tagFont.setColor(KliwonTheme.TEXT.r, KliwonTheme.TEXT.g, KliwonTheme.TEXT.b, alpha);
        }

        tagFont.draw(batch, text, centerX - layout.width * 0.5f, centerY + layout.height * 0.5f);
        tagFont.setColor(Color.WHITE);
        tagFont.getData().setScale(origScaleX, origScaleY);
    }

    private void drawScaledText(SpriteBatch batch, BitmapFont font, String text,
            float centerX, float topY, float relScale, float r, float g, float b, float a) {
        float origScaleX = font.getData().scaleX;
        float origScaleY = font.getData().scaleY;
        font.getData().setScale(origScaleX * relScale, origScaleY * relScale);
        layout.setText(font, text);
        font.setColor(r, g, b, a);
        font.draw(batch, text, centerX - layout.width * 0.5f, topY);
        font.setColor(Color.WHITE);
        font.getData().setScale(origScaleX, origScaleY);
    }

    private void updateDustMotes(float dt) {
        for (int i = 0; i < DUST_MOTE_COUNT; i++) {
            moteY[i] += moteSpeedY[i] * dt;
            moteX[i] += MathUtils.sin(animTime * 0.7f + motePhase[i]) * 7f * dt;
            if (moteY[i] > GameConfig.WORLD_HEIGHT + 12f) {
                moteY[i] = -10f;
                moteX[i] = MathUtils.random(20f, GameConfig.WORLD_WIDTH - 20f);
            }
        }
    }

    private void renderDustMotes(SpriteBatch batch, Texture pixel) {
        for (int i = 0; i < DUST_MOTE_COUNT; i++) {
            float flicker = 0.55f + 0.45f * MathUtils.sin(animTime * 1.4f + motePhase[i]);
            batch.setColor(0.84f, 0.78f, 0.70f, 0.13f * flicker);
            batch.draw(pixel, moteX[i], moteY[i], moteSize[i], moteSize[i]);
        }
        batch.setColor(Color.WHITE);
    }

    private void renderSoftMoodVignette(SpriteBatch batch, AssetLoader assets, Texture pixel) {
        VisualEffectsAssets vfx = assets.getVfxAssets();
        if (vfx != null && vfx.getFlashlightOverlay() != null) {
            float size = GameConfig.WORLD_WIDTH * 2.35f;
            batch.setColor(1f, 1f, 1f, 0.28f);
            batch.draw(vfx.getFlashlightOverlay(),
                    vignetteX - size * 0.5f, vignetteY - size * 0.5f, size, size);
            batch.setColor(Color.WHITE);
        }
        if (evidenceFlickerTimer > 0f) {
            float flashAlpha = (evidenceFlickerTimer / 0.24f) * 0.20f;
            batch.setColor(0.55f, 0.04f, 0.04f, flashAlpha);
            batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
            batch.setColor(Color.WHITE);
        }
    }

    private void renderEdgeFooter(SpriteBatch batch, BitmapFont font, float hx, float hy) {
        float origScaleX = font.getData().scaleX;
        float origScaleY = font.getData().scaleY;
        font.getData().setScale(origScaleX * 0.78f, origScaleY * 0.78f);

        AudioManager am = game.getAudioManager();
        boolean muted = (am != null && am.isMuted());
        SaveManager saveManager = SaveManager.getInstance();
        String leftStatus = "[M] AUDIO: " + (muted ? "MUTED" : "ON")
                + "   |   BEST: " + saveManager.getBestScore();
        font.setColor(FOOTER_MUTED_COLOR);
        font.draw(batch, leftStatus, 18f, 24f);

        String rightText;
        Color rightColor;
        if (noticeTimer > 0f && !noticeMessage.isEmpty()) {
            rightText = noticeMessage;
            rightColor = NOTICE_COLOR;
        } else if (editingName) {
            rightText = "TYPING NAME...  [ENTER] SAVE";
            rightColor = FOOTER_HINT_COLOR;
        } else if (PLAY_BOUNDS.contains(hx, hy)) {
            boolean hasProgress = saveManager.hasSaveData()
                    && (saveManager.getHighestStageUnlocked() > GameConfig.MIN_STAGE
                    || saveManager.loadLastStage() > GameConfig.MIN_STAGE);
            rightText = hasProgress ? "OPEN CASE FILES / CONTINUE" : "BEGIN INVESTIGATION";
            rightColor = FOOTER_HINT_COLOR;
        } else if (EXIT_BOUNDS.contains(hx, hy)) {
            rightText = "ABANDON CASE (EXIT)";
            rightColor = FOOTER_HINT_COLOR;
        } else if (NAME_FIELD_BOUNDS.contains(hx, hy)) {
            rightText = "CLICK TO EDIT EXORCIST NAME";
            rightColor = FOOTER_HINT_COLOR;
        } else if (CONFIDENTIAL_BOUNDS.contains(hx, hy)) {
            rightText = "CASE FILES (STAGE SELECT)";
            rightColor = FOOTER_HINT_COLOR;
        } else if (PORTRAIT_BOUNDS.contains(hx - leftGroupX, hy)) {
            rightText = "HALL OF EXORCISTS (TOP SCORES)";
            rightColor = FOOTER_HINT_COLOR;
        } else if (GHOST_BOUNDS.contains(hx - rightGroupX, hy)
                || MYSTERY_BOUNDS.contains(hx - rightGroupX, hy)) {
            rightText = "INSPECT CASE EVIDENCE";
            rightColor = FOOTER_HINT_COLOR;
        } else {
            rightText = "CONFIDENTIAL: STAGES   |   PORTRAIT: SCORES";
            rightColor = FOOTER_MUTED_COLOR;
        }

        layout.setText(font, rightText);
        if (layout.width > FOOTER_RIGHT_MAX_WIDTH && layout.width > 0f) {
            float fit = FOOTER_RIGHT_MAX_WIDTH / layout.width;
            font.getData().setScale(origScaleX * 0.78f * fit, origScaleY * 0.78f * fit);
            layout.setText(font, rightText);
        }
        font.setColor(rightColor);
        font.draw(batch, rightText, GameConfig.WORLD_WIDTH - layout.width - 18f, 24f);

        font.setColor(Color.WHITE);
        font.getData().setScale(origScaleX, origScaleY);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
