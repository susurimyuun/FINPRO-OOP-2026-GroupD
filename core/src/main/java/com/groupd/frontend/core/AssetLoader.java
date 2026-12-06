package com.groupd.frontend.core;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Singleton AssetLoader that loads KLIWON folklore sprites, backdrops, UI
 * textures, custom mipmapped BitmapFont atlas, procedural visual effects,
 * sound effects, and looping night/menu/victory BGM.
 */
public class AssetLoader {
    private static AssetLoader instance;

    private boolean initialized;

    private Texture whitePixel;
    private Texture skyBackdrop;
    private Texture groundBackdrop;
    private Texture gameplayPhotoBackdrop;
    private Texture hudLabelPaper;
    private Texture hudStitchedPanel;
    private Texture hudHeartArtwork;
    private Texture hudHpFrame;
    private Texture hudHpFill;
    private Texture overlayPaperBoard;
    private Texture overlayClipboard;

    private Texture menuBgTex;
    private Texture menuLogoTex;
    private Texture menuFileTex;
    private Texture menuPlayTex;
    private Texture menuExitTex;
    private Texture menuPortraitTex;
    private Texture menuGhostTex;
    private Texture menuMysteryTex;

    private Texture flyingNormalTex;
    private Texture flyingGlassCannonTex;
    private Texture groundNormalTex;
    private Texture groundTankTex;

    private Texture crosshairTex;
    private Texture ammoBoxTex;
    private Texture bulletFullTex;
    private Texture specialBulletFullTex;
    private Texture bulletEmptyTex;
    private Texture heartTex;
    private Texture warningRingTex;
    private Texture goldRingTex;
    private Texture weaponDropTex;
    private Texture holyTalismanTex;
    private Texture spiritBellTex;

    private Texture posterFontAtlasTex;
    private boolean usingCustomFont;
    private BitmapFont titleFont;
    private BitmapFont headingFont;
    private BitmapFont bodyFont;
    private BitmapFont smallFont;
    private BitmapFont typewriterFont;

    private Sound shootSound;
    private Sound monsterHitSound;
    private Sound monsterDeadSound;
    private Sound playerHit1Sound;
    private Sound playerHit2Sound;
    private Sound playerDeadSound;
    private Sound reloadSound;
    private Sound emptyClickSound;
    private Sound countdownTickSound;
    private Sound countdownGoSound;
    private Sound pickupDropSound;
    private Sound pickupEquipSound;
    private Sound uiClickSound;

    private Music bgmMainMenuMusic;
    private Music bgmNightMusic;
    private Music stageClearMusic;

    private Cursor blankCursor;
    private VisualEffectsAssets vfxAssets;

    private AssetLoader() {
        this.initialized = false;
    }

    public static synchronized AssetLoader getInstance() {
        if (instance == null) {
            instance = new AssetLoader();
        }
        return instance;
    }

    public void load() {
        if (initialized) {
            return;
        }

        whitePixel = loadTexture("sprites/ui/white_pixel.png", false);
        skyBackdrop = loadTexture("sprites/backdrops/sky.png", false);
        groundBackdrop = loadTexture("sprites/backdrops/ground.png", false);
        gameplayPhotoBackdrop = loadOptionalMipmapTexture("sprites/backdrops/gameplay_bg.png");
        hudLabelPaper = loadOptionalMipmapTexture("ui/hud/label_paper.png");
        hudStitchedPanel = loadOptionalMipmapTexture("ui/hud/stitched_panel.png");
        hudHeartArtwork = loadOptionalMipmapTexture("ui/hud/heart.png");
        hudHpFrame = loadOptionalMipmapTexture("ui/hud/hp_frame.png");
        hudHpFill = loadOptionalMipmapTexture("ui/hud/hp_fill.png");
        overlayPaperBoard = loadOptionalMipmapTexture("ui/overlays/paper_board.png");
        overlayClipboard = loadOptionalMipmapTexture("ui/overlays/clipboard.png");

        menuBgTex = loadOptionalMipmapTexture("ui/menu/bg.png");
        menuLogoTex = loadOptionalMipmapTexture("ui/menu/logo.png");
        menuFileTex = loadOptionalMipmapTexture("ui/menu/file.png");
        menuPlayTex = loadOptionalMipmapTexture("ui/menu/play.png");
        menuExitTex = loadOptionalMipmapTexture("ui/menu/exit.png");
        menuPortraitTex = loadOptionalMipmapTexture("ui/menu/portrait.png");
        menuGhostTex = loadOptionalMipmapTexture("ui/menu/ghost.png");
        menuMysteryTex = loadOptionalMipmapTexture("ui/menu/mystery.png");

        flyingNormalTex = loadOptionalMipmapTexture("sprites/enemies/kuntilanak.png");
        if (flyingNormalTex == null) flyingNormalTex = loadTexture("sprites/enemies/flying_normal.png", false);
        flyingGlassCannonTex = loadOptionalMipmapTexture("sprites/enemies/kuyang.png");
        if (flyingGlassCannonTex == null) flyingGlassCannonTex = loadTexture("sprites/enemies/flying_glasscannon.png", false);
        groundNormalTex = loadOptionalMipmapTexture("sprites/enemies/pocong.png");
        if (groundNormalTex == null) groundNormalTex = loadTexture("sprites/enemies/ground_normal.png", false);
        groundTankTex = loadOptionalMipmapTexture("sprites/enemies/genderuwo.png");
        if (groundTankTex == null) groundTankTex = loadTexture("sprites/enemies/ground_tank.png", false);

        crosshairTex = loadTexture("sprites/ui/crosshair.png", true);
        ammoBoxTex = loadOptionalMipmapTexture("sprites/ui/ammo.png");
        bulletFullTex = loadMipmapTexture("sprites/ui/bullet_full.png");
        specialBulletFullTex = loadMipmapTexture("sprites/ui/special_bullet_full.png");
        bulletEmptyTex = loadMipmapTexture("sprites/ui/bullet_empty.png");
        heartTex = loadTexture("sprites/ui/heart.png", false);
        warningRingTex = loadTexture("sprites/ui/warning_ring.png", true);
        goldRingTex = loadTexture("sprites/ui/gold_ring.png", true);
        weaponDropTex = loadOptionalMipmapTexture("sprites/items/special_gun.png");
        if (weaponDropTex == null) weaponDropTex = loadTexture("sprites/items/weapon_drop.png", false);
        holyTalismanTex = loadOptionalMipmapTexture("sprites/items/medkit.png");
        if (holyTalismanTex == null) holyTalismanTex = loadOptionalTexture("sprites/items/holy_talisman.png", false);
        spiritBellTex = loadOptionalMipmapTexture("sprites/items/adderal.png");
        if (spiritBellTex == null) spiritBellTex = loadOptionalTexture("sprites/items/spirit_bell.png", false);

        loadFonts();

        shootSound = loadSound("sfx/shoot.wav");
        monsterHitSound = loadSound("sfx/monster_hit.wav");
        monsterDeadSound = loadSound("sfx/monster_dead.wav");
        playerHit1Sound = loadSound("sfx/player_hit1.wav");
        playerHit2Sound = loadSound("sfx/hit2.wav");
        playerDeadSound = loadSound("sfx/player_dead.wav");
        reloadSound = loadOptionalSound("sfx/reload.wav");
        emptyClickSound = loadOptionalSound("sfx/empty_click.wav");
        countdownTickSound = loadOptionalSound("sfx/countdown_tick.wav");
        countdownGoSound = loadOptionalSound("sfx/countdown_go.wav");
        pickupDropSound = loadOptionalSound("sfx/pickup_drop.wav");
        pickupEquipSound = loadOptionalSound("sfx/pickup_equip.wav");
        uiClickSound = loadOptionalSound("sfx/ui_click.wav");

        bgmMainMenuMusic = loadOptionalMusic("sfx/bgm_main_menu.wav");
        bgmNightMusic = loadOptionalMusic("sfx/bgm_night.wav");
        stageClearMusic = loadOptionalMusic("sfx/stage_clear.wav");

        blankCursor = createBlankCursor();
        vfxAssets = new VisualEffectsAssets();

        initialized = true;
    }

    private void loadFonts() {
        FileHandle posterFnt = Gdx.files.internal("fonts/poster.fnt");
        FileHandle posterPng = Gdx.files.internal("fonts/poster.png");
        FileHandle cutiveFnt = Gdx.files.internal("fonts/cutive_mono.fnt");
        FileHandle cutivePng = Gdx.files.internal("fonts/cutive_mono.png");

        boolean hasPoster = posterFnt.exists() && posterPng.exists();
        boolean hasCutive = cutiveFnt.exists() && cutivePng.exists();
        usingCustomFont = hasPoster || hasCutive;

        if (hasPoster) {
            // Unified 80px mipmapped BMFont atlas baked directly from assets/fonts/poster.ttf (Cutive Mono)
            posterFontAtlasTex = new Texture(posterPng, true);
            posterFontAtlasTex.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
            TextureRegion posterRegion = new TextureRegion(posterFontAtlasTex);
            titleFont = createCustomFont(posterFnt, posterRegion, 0.84f);
            headingFont = createCustomFont(posterFnt, posterRegion, 0.44f);
            bodyFont = createCustomFont(posterFnt, posterRegion, 0.35f);
            smallFont = createCustomFont(posterFnt, posterRegion, 0.24f);
            typewriterFont = createCustomFont(posterFnt, posterRegion, 0.34f);
        } else if (hasCutive) {
            posterFontAtlasTex = new Texture(cutivePng, true);
            posterFontAtlasTex.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
            TextureRegion cutiveRegion = new TextureRegion(posterFontAtlasTex);
            titleFont = createCustomFont(cutiveFnt, cutiveRegion, 1.38f);
            headingFont = createCustomFont(cutiveFnt, cutiveRegion, 0.72f);
            bodyFont = createCustomFont(cutiveFnt, cutiveRegion, 0.58f);
            smallFont = createCustomFont(cutiveFnt, cutiveRegion, 0.40f);
            typewriterFont = createCustomFont(cutiveFnt, cutiveRegion, 0.56f);
        } else {
            titleFont = createFallbackFont(3.2f);
            headingFont = createFallbackFont(1.9f);
            bodyFont = createFallbackFont(1.35f);
            smallFont = createFallbackFont(1.05f);
            typewriterFont = createFallbackFont(1.15f);
        }
    }

    private BitmapFont createCustomFont(FileHandle fntFile, TextureRegion region, float scale) {
        BitmapFont font = new BitmapFont(fntFile, region, false);
        font.setOwnsTexture(false);
        font.setUseIntegerPositions(false);
        font.getData().setScale(scale);
        return font;
    }

    private BitmapFont createFallbackFont(float scale) {
        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.getData().setScale(scale);
        return font;
    }

    private Cursor createBlankCursor() {
        try {
            Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pm.setColor(0f, 0f, 0f, 0f);
            pm.fill();
            Cursor cursor = Gdx.graphics.newCursor(pm, 0, 0);
            pm.dispose();
            return cursor;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private boolean canUseNpotMipmaps() {
        return Gdx.app == null
                || Gdx.app.getType() != Application.ApplicationType.WebGL
                || (Gdx.graphics != null && Gdx.graphics.isGL30Available());
    }

    private Texture loadTexture(String internalPath, boolean linearFilter) {
        Texture tex = new Texture(Gdx.files.internal(internalPath));
        Texture.TextureFilter filter = linearFilter
                ? Texture.TextureFilter.Linear
                : Texture.TextureFilter.Nearest;
        tex.setFilter(filter, filter);
        return tex;
    }

    private Texture loadOptionalTexture(String internalPath, boolean linearFilter) {
        FileHandle handle = Gdx.files.internal(internalPath);
        return handle.exists() ? loadTexture(internalPath, linearFilter) : null;
    }

    private Texture loadMipmapTexture(String internalPath) {
        if (canUseNpotMipmaps()) {
            Texture tex = new Texture(Gdx.files.internal(internalPath), true);
            tex.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
            return tex;
        }
        return loadTexture(internalPath, true);
    }

    private Texture loadOptionalMipmapTexture(String internalPath) {
        FileHandle handle = Gdx.files.internal(internalPath);
        if (!handle.exists()) {
            return null;
        }
        if (canUseNpotMipmaps()) {
            Texture tex = new Texture(handle, true);
            tex.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
            return tex;
        }
        return loadTexture(internalPath, true);
    }

    private Sound loadSound(String internalPath) {
        return Gdx.audio.newSound(Gdx.files.internal(internalPath));
    }

    private Sound loadOptionalSound(String internalPath) {
        FileHandle handle = Gdx.files.internal(internalPath);
        return handle.exists() ? Gdx.audio.newSound(handle) : null;
    }

    private Music loadOptionalMusic(String internalPath) {
        FileHandle handle = Gdx.files.internal(internalPath);
        if (!handle.exists()) {
            return null;
        }
        Music music = Gdx.audio.newMusic(handle);
        music.setLooping(true);
        return music;
    }

    public Texture getWhitePixel() { return whitePixel; }
    public Texture getSkyBackdrop() { return skyBackdrop; }
    public Texture getGroundBackdrop() { return groundBackdrop; }
    public Texture getGameplayPhotoBackdrop() { return gameplayPhotoBackdrop; }
    public Texture getHudLabelPaper() { return hudLabelPaper; }
    public Texture getHudStitchedPanel() { return hudStitchedPanel; }
    public Texture getHudHeartArtwork() { return hudHeartArtwork; }
    public Texture getHudHpFrame() { return hudHpFrame; }
    public Texture getHudHpFill() { return hudHpFill; }
    public Texture getOverlayPaperBoard() { return overlayPaperBoard; }
    public Texture getOverlayClipboard() { return overlayClipboard; }
    public Texture getMenuBgTex() { return menuBgTex; }
    public Texture getMenuLogoTex() { return menuLogoTex; }
    public Texture getMenuFileTex() { return menuFileTex; }
    public Texture getMenuPlayTex() { return menuPlayTex; }
    public Texture getMenuExitTex() { return menuExitTex; }
    public Texture getMenuPortraitTex() { return menuPortraitTex; }
    public Texture getMenuGhostTex() { return menuGhostTex; }
    public Texture getMenuMysteryTex() { return menuMysteryTex; }
    public Texture getFlyingNormalTex() { return flyingNormalTex; }
    public Texture getFlyingGlassCannonTex() { return flyingGlassCannonTex; }
    public Texture getGroundNormalTex() { return groundNormalTex; }
    public Texture getGroundTankTex() { return groundTankTex; }
    public Texture getCrosshairTex() { return crosshairTex; }
    public Texture getAmmoBoxTex() { return ammoBoxTex; }
    public Texture getBulletFullTex() { return bulletFullTex; }
    public Texture getSpecialBulletFullTex() { return specialBulletFullTex; }
    public Texture getBulletEmptyTex() { return bulletEmptyTex; }
    public Texture getHeartTex() { return heartTex; }
    public Texture getWarningRingTex() { return warningRingTex; }
    public Texture getGoldRingTex() { return goldRingTex; }
    public Texture getWeaponDropTex() { return weaponDropTex; }
    public Texture getHolyTalismanTex() { return holyTalismanTex; }
    public Texture getSpiritBellTex() { return spiritBellTex; }

    public BitmapFont getTitleFont() { return titleFont; }
    public BitmapFont getHeadingFont() { return headingFont; }
    public BitmapFont getBodyFont() { return bodyFont; }
    public BitmapFont getSmallFont() { return smallFont; }
    public BitmapFont getTypewriterFont() { return typewriterFont; }
    public boolean isUsingCustomFont() { return usingCustomFont; }

    public Sound getShootSound() { return shootSound; }
    public Sound getMonsterHitSound() { return monsterHitSound; }
    public Sound getMonsterDeadSound() { return monsterDeadSound; }
    public Sound getPlayerHit1Sound() { return playerHit1Sound; }
    public Sound getPlayerHit2Sound() { return playerHit2Sound; }
    public Sound getPlayerDeadSound() { return playerDeadSound; }
    public Sound getReloadSound() { return reloadSound; }
    public Sound getEmptyClickSound() { return emptyClickSound; }
    public Sound getCountdownTickSound() { return countdownTickSound; }
    public Sound getCountdownGoSound() { return countdownGoSound; }
    public Sound getPickupDropSound() { return pickupDropSound; }
    public Sound getPickupEquipSound() { return pickupEquipSound; }
    public Sound getUiClickSound() { return uiClickSound; }

    public Music getBgmMainMenuMusic() { return bgmMainMenuMusic; }
    public Music getBgmNightMusic() { return bgmNightMusic; }
    public Music getStageClearMusic() { return stageClearMusic; }

    public Cursor getBlankCursor() { return blankCursor; }
    public VisualEffectsAssets getVfxAssets() { return vfxAssets; }

    public void dispose() {
        if (!initialized) {
            return;
        }
        safeDispose(whitePixel); whitePixel = null;
        safeDispose(skyBackdrop); skyBackdrop = null;
        safeDispose(groundBackdrop); groundBackdrop = null;
        safeDispose(gameplayPhotoBackdrop); gameplayPhotoBackdrop = null;
        safeDispose(hudLabelPaper); hudLabelPaper = null;
        safeDispose(hudStitchedPanel); hudStitchedPanel = null;
        safeDispose(hudHeartArtwork); hudHeartArtwork = null;
        safeDispose(hudHpFrame); hudHpFrame = null;
        safeDispose(hudHpFill); hudHpFill = null;
        safeDispose(overlayPaperBoard); overlayPaperBoard = null;
        safeDispose(overlayClipboard); overlayClipboard = null;
        safeDispose(menuBgTex); menuBgTex = null;
        safeDispose(menuLogoTex); menuLogoTex = null;
        safeDispose(menuFileTex); menuFileTex = null;
        safeDispose(menuPlayTex); menuPlayTex = null;
        safeDispose(menuExitTex); menuExitTex = null;
        safeDispose(menuPortraitTex); menuPortraitTex = null;
        safeDispose(menuGhostTex); menuGhostTex = null;
        safeDispose(menuMysteryTex); menuMysteryTex = null;
        safeDispose(flyingNormalTex); flyingNormalTex = null;
        safeDispose(flyingGlassCannonTex); flyingGlassCannonTex = null;
        safeDispose(groundNormalTex); groundNormalTex = null;
        safeDispose(groundTankTex); groundTankTex = null;
        safeDispose(crosshairTex); crosshairTex = null;
        safeDispose(ammoBoxTex); ammoBoxTex = null;
        safeDispose(bulletFullTex); bulletFullTex = null;
        safeDispose(specialBulletFullTex); specialBulletFullTex = null;
        safeDispose(bulletEmptyTex); bulletEmptyTex = null;
        safeDispose(heartTex); heartTex = null;
        safeDispose(warningRingTex); warningRingTex = null;
        safeDispose(goldRingTex); goldRingTex = null;
        safeDispose(weaponDropTex); weaponDropTex = null;
        safeDispose(holyTalismanTex); holyTalismanTex = null;
        safeDispose(spiritBellTex); spiritBellTex = null;

        if (titleFont != null) { titleFont.dispose(); titleFont = null; }
        if (headingFont != null) { headingFont.dispose(); headingFont = null; }
        if (bodyFont != null) { bodyFont.dispose(); bodyFont = null; }
        if (smallFont != null) { smallFont.dispose(); smallFont = null; }
        if (typewriterFont != null) { typewriterFont.dispose(); typewriterFont = null; }
        safeDispose(posterFontAtlasTex); posterFontAtlasTex = null;

        safeDispose(shootSound); shootSound = null;
        safeDispose(monsterHitSound); monsterHitSound = null;
        safeDispose(monsterDeadSound); monsterDeadSound = null;
        safeDispose(playerHit1Sound); playerHit1Sound = null;
        safeDispose(playerHit2Sound); playerHit2Sound = null;
        safeDispose(playerDeadSound); playerDeadSound = null;
        safeDispose(reloadSound); reloadSound = null;
        safeDispose(emptyClickSound); emptyClickSound = null;
        safeDispose(countdownTickSound); countdownTickSound = null;
        safeDispose(countdownGoSound); countdownGoSound = null;
        safeDispose(pickupDropSound); pickupDropSound = null;
        safeDispose(pickupEquipSound); pickupEquipSound = null;
        safeDispose(uiClickSound); uiClickSound = null;

        safeDispose(bgmMainMenuMusic); bgmMainMenuMusic = null;
        safeDispose(bgmNightMusic); bgmNightMusic = null;
        safeDispose(stageClearMusic); stageClearMusic = null;

        if (blankCursor != null) { blankCursor.dispose(); blankCursor = null; }
        if (vfxAssets != null) { vfxAssets.dispose(); vfxAssets = null; }

        initialized = false;
    }

    private void safeDispose(Texture texture) {
        if (texture != null) {
            texture.dispose();
        }
    }

    private void safeDispose(Sound sound) {
        if (sound != null) {
            sound.dispose();
        }
    }

    private void safeDispose(Music music) {
        if (music != null) {
            music.stop();
            music.dispose();
        }
    }
}
