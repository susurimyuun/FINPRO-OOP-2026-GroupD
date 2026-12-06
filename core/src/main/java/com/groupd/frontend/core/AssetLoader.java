package com.groupd.frontend.core;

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
 * sound effects, and looping Pelog-inspired night/boss BGM.
 */
public class AssetLoader {
    private static AssetLoader instance;

    private boolean initialized;

    private Texture whitePixel;
    private Texture skyBackdrop;
    private Texture groundBackdrop;

    private Texture flyingNormalTex;
    private Texture flyingGlassCannonTex;
    private Texture groundNormalTex;
    private Texture groundTankTex;
    private Texture butoIjoTex;

    private Texture crosshairTex;
    private Texture bulletFullTex;
    private Texture specialBulletFullTex;
    private Texture bulletEmptyTex;
    private Texture heartTex;
    private Texture warningRingTex;
    private Texture goldRingTex;
    private Texture weaponDropTex;
    private Texture holyTalismanTex;
    private Texture spiritBellTex;

    private Texture displayFontAtlasTex;
    private Texture monoFontAtlasTex;
    private boolean usingCustomFont;
    private BitmapFont titleFont;
    private BitmapFont headingFont;
    private BitmapFont bodyFont;
    private BitmapFont smallFont;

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
    private Sound bossRoarSound;
    private Sound bossStaggerSound;
    private Sound uiClickSound;

    private Music bgmMainMenuMusic;
    private Music bgmNightMusic;
    private Music bgmBossMusic;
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

        flyingNormalTex = loadTexture("sprites/enemies/flying_normal.png", false);
        flyingGlassCannonTex = loadTexture("sprites/enemies/flying_glasscannon.png", false);
        groundNormalTex = loadTexture("sprites/enemies/ground_normal.png", false);
        groundTankTex = loadTexture("sprites/enemies/ground_tank.png", false);
        butoIjoTex = loadTexture("sprites/enemies/buto_ijo.png", false);

        crosshairTex = loadTexture("sprites/ui/crosshair.png", true);
        bulletFullTex = loadTexture("sprites/ui/bullet_full.png", false);
        specialBulletFullTex = loadTexture("sprites/ui/special_bullet_full.png", false);
        bulletEmptyTex = loadTexture("sprites/ui/bullet_empty.png", false);
        heartTex = loadTexture("sprites/ui/heart.png", false);
        warningRingTex = loadTexture("sprites/ui/warning_ring.png", true);
        goldRingTex = loadTexture("sprites/ui/gold_ring.png", true);
        weaponDropTex = loadTexture("sprites/items/weapon_drop.png", false);
        holyTalismanTex = loadOptionalTexture("sprites/items/holy_talisman.png", false);
        spiritBellTex = loadOptionalTexture("sprites/items/spirit_bell.png", false);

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
        bossRoarSound = loadOptionalSound("sfx/boss_roar.wav");
        bossStaggerSound = loadOptionalSound("sfx/boss_stagger.wav");
        uiClickSound = loadOptionalSound("sfx/ui_click.wav");

        bgmMainMenuMusic = loadOptionalMusic("sfx/bgm_main_menu.wav");
        bgmNightMusic = loadOptionalMusic("sfx/bgm_night.wav");
        bgmBossMusic = loadOptionalMusic("sfx/bgm_boss.wav");
        stageClearMusic = loadOptionalMusic("sfx/stage_clear.wav");

        blankCursor = createBlankCursor();
        vfxAssets = new VisualEffectsAssets();

        initialized = true;
    }

    private void loadFonts() {
        FileHandle jollyFnt = Gdx.files.internal("fonts/jolly_lodger.fnt");
        FileHandle jollyPng = Gdx.files.internal("fonts/jolly_lodger.png");
        FileHandle monoFnt = Gdx.files.internal("fonts/ibm_plex_mono.fnt");
        FileHandle monoPng = Gdx.files.internal("fonts/ibm_plex_mono.png");

        boolean hasJolly = jollyFnt.exists() && jollyPng.exists();
        boolean hasMono = monoFnt.exists() && monoPng.exists();
        usingCustomFont = hasJolly || hasMono;

        if (hasJolly) {
            displayFontAtlasTex = new Texture(jollyPng, true);
            displayFontAtlasTex.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
            TextureRegion jollyRegion = new TextureRegion(displayFontAtlasTex);
            titleFont = createCustomFont(jollyFnt, jollyRegion, 0.86f);
            headingFont = createCustomFont(jollyFnt, jollyRegion, 0.50f);
        } else {
            titleFont = createFallbackFont(3.2f);
            headingFont = createFallbackFont(1.9f);
        }

        if (hasMono) {
            monoFontAtlasTex = new Texture(monoPng, true);
            monoFontAtlasTex.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
            TextureRegion monoRegion = new TextureRegion(monoFontAtlasTex);
            bodyFont = createCustomFont(monoFnt, monoRegion, 0.45f);
            smallFont = createCustomFont(monoFnt, monoRegion, 0.35f);
        } else {
            bodyFont = createFallbackFont(1.35f);
            smallFont = createFallbackFont(1.05f);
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
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(0f, 0f, 0f, 0f);
        pm.fill();
        Cursor cursor = Gdx.graphics.newCursor(pm, 0, 0);
        pm.dispose();
        return cursor;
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
    public Texture getFlyingNormalTex() { return flyingNormalTex; }
    public Texture getFlyingGlassCannonTex() { return flyingGlassCannonTex; }
    public Texture getGroundNormalTex() { return groundNormalTex; }
    public Texture getGroundTankTex() { return groundTankTex; }
    public Texture getButoIjoTex() { return butoIjoTex; }
    public Texture getCrosshairTex() { return crosshairTex; }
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
    public Sound getBossRoarSound() { return bossRoarSound; }
    public Sound getBossStaggerSound() { return bossStaggerSound; }
    public Sound getUiClickSound() { return uiClickSound; }

    public Music getBgmMainMenuMusic() { return bgmMainMenuMusic; }
    public Music getBgmNightMusic() { return bgmNightMusic; }
    public Music getBgmBossMusic() { return bgmBossMusic; }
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
        safeDispose(flyingNormalTex); flyingNormalTex = null;
        safeDispose(flyingGlassCannonTex); flyingGlassCannonTex = null;
        safeDispose(groundNormalTex); groundNormalTex = null;
        safeDispose(groundTankTex); groundTankTex = null;
        safeDispose(butoIjoTex); butoIjoTex = null;
        safeDispose(crosshairTex); crosshairTex = null;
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
        safeDispose(displayFontAtlasTex); displayFontAtlasTex = null;
        safeDispose(monoFontAtlasTex); monoFontAtlasTex = null;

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
        safeDispose(bossRoarSound); bossRoarSound = null;
        safeDispose(bossStaggerSound); bossStaggerSound = null;
        safeDispose(uiClickSound); uiClickSound = null;

        safeDispose(bgmMainMenuMusic); bgmMainMenuMusic = null;
        safeDispose(bgmNightMusic); bgmNightMusic = null;
        safeDispose(bgmBossMusic); bgmBossMusic = null;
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
