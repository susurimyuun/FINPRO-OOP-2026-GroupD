package com.groupd.frontend.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.Main;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.GameManager;
import com.groupd.frontend.core.SaveManager;

import java.util.Locale;

/**
 * Main Menu Screen with exactly the 3 required buttons:
 * 1. Start New Game -> overwrites any existing save and starts Stage 1.
 * 2. Continue the Last Stage -> loads the player's auto-saved last stage.
 * 3. Quit -> exits the application cleanly.
 */
public class MainMenuScreen extends ScreenAdapter {
    private final Main game;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final Vector3 mouseWorld;
    private final GlyphLayout layout;

    private final Rectangle startNewGameBtn;
    private final Rectangle continueBtn;
    private final Rectangle quitBtn;

    private float animTime;
    private String noticeMessage;
    private float noticeTimer;

    public MainMenuScreen(Main game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera);
        this.mouseWorld = new Vector3();
        this.layout = new GlyphLayout();

        float btnW = 430f;
        float btnH = 62f;
        float centerX = (GameConfig.WORLD_WIDTH - btnW) * 0.5f;

        this.startNewGameBtn = new Rectangle(centerX, 340f, btnW, btnH);
        this.continueBtn = new Rectangle(centerX, 256f, btnW, btnH);
        this.quitBtn = new Rectangle(centerX, 172f, btnW, btnH);
        this.animTime = 0f;
        this.noticeMessage = "";
        this.noticeTimer = 0f;
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 0.05f);
        animTime += dt;
        if (noticeTimer > 0f) {
            noticeTimer = Math.max(0f, noticeTimer - dt);
        }

        ScreenUtils.clear(0.03f, 0.04f, 0.08f, 1f);
        camera.update();

        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        viewport.unproject(mouseWorld);

        if (handleInput()) {
            return;
        }

        SpriteBatch batch = game.getBatch();
        AssetLoader assets = AssetLoader.getInstance();
        Texture pixel = assets.getWhitePixel();
        BitmapFont titleFont = assets.getTitleFont();
        BitmapFont headingFont = assets.getHeadingFont();
        BitmapFont bodyFont = assets.getBodyFont();
        BitmapFont smallFont = assets.getSmallFont();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Atmospheric haunted Air & Ground backdrop
        batch.draw(assets.getSkyBackdrop(), 0f, GameConfig.HORIZON_Y, GameConfig.WORLD_WIDTH,
                GameConfig.WORLD_HEIGHT - GameConfig.HORIZON_Y);
        batch.draw(assets.getGroundBackdrop(), 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.HORIZON_Y);

        // Decorative floating folklore spirits in the background
        float floatOffset = (float) Math.sin(animTime * 2.1f) * 14f;
        batch.setColor(1f, 1f, 1f, 0.45f);
        batch.draw(assets.getFlyingNormalTex(), 120f, 470f + floatOffset, 88f, 94f);
        batch.draw(assets.getFlyingGlassCannonTex(), 1060f, 490f - floatOffset, 84f, 88f);
        batch.draw(assets.getGroundNormalTex(), 165f, 130f, 76f, 90f);
        batch.draw(assets.getGroundTankTex(), 1020f, 120f, 108f, 108f);
        batch.setColor(Color.WHITE);

        // Soft dark vignette for menu legibility
        batch.setColor(0.02f, 0.03f, 0.06f, 0.58f);
        batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        batch.setColor(Color.WHITE);

        // Title & Subtitle
        String title = "KLIWAN";
        titleFont.setColor(0.96f, 0.93f, 0.86f, 1f);
        layout.setText(titleFont, title);
        titleFont.draw(batch, title, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 615f);

        String subtitle = "Indonesian Folklore Exorcist Shooter  |  Group D OOP Final Project";
        bodyFont.setColor(0.76f, 0.84f, 0.92f, 1f);
        layout.setText(bodyFont, subtitle);
        bodyFont.draw(batch, subtitle, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 520f);

        SaveManager saveManager = SaveManager.getInstance();
        boolean hasSave = saveManager.hasSaveData();
        int savedStage = saveManager.loadLastStage();

        String bestInfo = "Best Score: " + saveManager.getBestScore()
                + (hasSave ? "   |   Auto-Save: Stage " + savedStage : "   |   No Save Data Yet");
        smallFont.setColor(0.95f, 0.82f, 0.45f, 1f);
        layout.setText(smallFont, bestInfo);
        smallFont.draw(batch, bestInfo, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 466f);

        // Button 1: Start New Game
        drawMenuButton(
                batch, pixel, headingFont, startNewGameBtn,
                "START NEW GAME",
                startNewGameBtn.contains(mouseWorld.x, mouseWorld.y),
                true,
                new Color(0.68f, 0.16f, 0.20f, 0.95f));

        // Button 2: Continue the Last Stage
        String continueLabel = hasSave
                ? "CONTINUE LAST STAGE (STAGE " + savedStage + ")"
                : "CONTINUE LAST STAGE (NO SAVE)";
        drawMenuButton(
                batch, pixel, headingFont, continueBtn,
                continueLabel,
                continueBtn.contains(mouseWorld.x, mouseWorld.y),
                hasSave,
                hasSave ? new Color(0.16f, 0.44f, 0.56f, 0.95f) : new Color(0.20f, 0.22f, 0.26f, 0.72f));

        // Button 3: Quit
        drawMenuButton(
                batch, pixel, headingFont, quitBtn,
                "QUIT",
                quitBtn.contains(mouseWorld.x, mouseWorld.y),
                true,
                new Color(0.24f, 0.24f, 0.30f, 0.95f));

        // Notice feedback (e.g., if user clicks Continue with no save)
        if (noticeTimer > 0f && !noticeMessage.isEmpty()) {
            bodyFont.setColor(1f, 0.75f, 0.28f, 1f);
            layout.setText(bodyFont, noticeMessage);
            bodyFont.draw(batch, noticeMessage, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 132f);
        }

        // Bottom controls legend
        smallFont.setColor(0.75f, 0.80f, 0.86f, 1f);
        String legend = String.format(
                Locale.US,
                "Controls: [Left Click] Shoot (%d Rounds)   |   [R] Manual Reload (%.1fs, when < %d ammo)   |   Auto-Reload at 0 Ammo",
                GameConfig.WEAPON_MAX_AMMO,
                GameConfig.WEAPON_RELOAD_COOLDOWN,
                GameConfig.WEAPON_MAX_AMMO);
        layout.setText(smallFont, legend);
        smallFont.draw(batch, legend, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 48f);

        batch.end();
    }

    private boolean handleInput() {
        if (!Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            return false;
        }

        SaveManager saveManager = SaveManager.getInstance();

        if (startNewGameBtn.contains(mouseWorld.x, mouseWorld.y)) {
            // Start from Stage 1 and overwrite any previous save
            saveManager.overwriteNewGame();
            GameManager.getInstance().resetSession(GameConfig.MIN_STAGE);
            game.setScreen(new GameplayScreen(game, GameConfig.MIN_STAGE));
            return true;
        } else if (continueBtn.contains(mouseWorld.x, mouseWorld.y)) {
            if (saveManager.hasSaveData()) {
                int lastStage = saveManager.loadLastStage();
                GameManager.getInstance().resetSession(lastStage);
                game.setScreen(new GameplayScreen(game, lastStage));
                return true;
            } else {
                noticeMessage = "No auto-save found yet! Click 'Start New Game' to begin Stage 1.";
                noticeTimer = 2.5f;
            }
        } else if (quitBtn.contains(mouseWorld.x, mouseWorld.y)) {
            Gdx.app.exit();
            return true;
        }
        return false;
    }

    private void drawMenuButton(
            SpriteBatch batch,
            Texture pixel,
            BitmapFont font,
            Rectangle rect,
            String text,
            boolean hovered,
            boolean enabled,
            Color baseColor) {
        if (enabled && hovered) {
            batch.setColor(
                    Math.min(1f, baseColor.r + 0.14f),
                    Math.min(1f, baseColor.g + 0.14f),
                    Math.min(1f, baseColor.b + 0.14f),
                    1f);
        } else {
            batch.setColor(baseColor);
        }
        batch.draw(pixel, rect.x, rect.y, rect.width, rect.height);

        batch.setColor(1f, 1f, 1f, enabled ? (hovered ? 0.95f : 0.45f) : 0.22f);
        batch.draw(pixel, rect.x, rect.y, rect.width, 2f);
        batch.draw(pixel, rect.x, rect.y + rect.height - 2f, rect.width, 2f);
        batch.draw(pixel, rect.x, rect.y, 2f, rect.height);
        batch.draw(pixel, rect.x + rect.width - 2f, rect.y, 2f, rect.height);
        batch.setColor(Color.WHITE);

        font.setColor(enabled ? Color.WHITE : new Color(0.65f, 0.67f, 0.72f, 0.8f));
        layout.setText(font, text);
        // Shrink font slightly if text is wider than button
        float originalScaleX = font.getData().scaleX;
        float originalScaleY = font.getData().scaleY;
        if (layout.width > rect.width - 28f) {
            float factor = (rect.width - 28f) / layout.width;
            font.getData().setScale(originalScaleX * factor, originalScaleY * factor);
            layout.setText(font, text);
        }
        font.draw(batch, text, rect.x + (rect.width - layout.width) * 0.5f,
                rect.y + (rect.height + layout.height) * 0.5f);
        font.getData().setScale(originalScaleX, originalScaleY);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
