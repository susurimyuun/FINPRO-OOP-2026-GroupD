package com.groupd.frontend.core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

/**
 * Singleton AssetLoader that loads KLIWAN folklore sprites, backdrops, UI
 * textures, and sound effects from external assets alongside scaled BitmapFonts.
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

    private Cursor blankCursor;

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
        skyBackdrop = loadTexture("sprites/backdrops/sky.png", true);
        groundBackdrop = loadTexture("sprites/backdrops/ground.png", true);

        flyingNormalTex = loadTexture("sprites/enemies/flying_normal.png", true);
        flyingGlassCannonTex = loadTexture("sprites/enemies/flying_glasscannon.png", true);
        groundNormalTex = loadTexture("sprites/enemies/ground_normal.png", true);
        groundTankTex = loadTexture("sprites/enemies/ground_tank.png", true);
        butoIjoTex = loadTexture("sprites/enemies/buto_ijo.png", true);

        crosshairTex = loadTexture("sprites/ui/crosshair.png", true);
        bulletFullTex = loadTexture("sprites/ui/bullet_full.png", false);
        specialBulletFullTex = loadTexture("sprites/ui/special_bullet_full.png", false);
        bulletEmptyTex = loadTexture("sprites/ui/bullet_empty.png", false);
        heartTex = loadTexture("sprites/ui/heart.png", false);
        warningRingTex = loadTexture("sprites/ui/warning_ring.png", true);
        goldRingTex = loadTexture("sprites/ui/gold_ring.png", true);
        weaponDropTex = loadTexture("sprites/items/weapon_drop.png", true);

        titleFont = createScaledFont(3.2f);
        headingFont = createScaledFont(1.9f);
        bodyFont = createScaledFont(1.35f);
        smallFont = createScaledFont(1.05f);

        shootSound = loadSound("sfx/shoot.wav");
        monsterHitSound = loadSound("sfx/monster_hit.wav");
        monsterDeadSound = loadSound("sfx/monster_dead.wav");
        playerHit1Sound = loadSound("sfx/player_hit1.wav");
        playerHit2Sound = loadSound("sfx/hit2.wav");
        playerDeadSound = loadSound("sfx/player_dead.wav");

        blankCursor = createBlankCursor();

        initialized = true;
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
        if (linearFilter) {
            tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
        return tex;
    }

    private Sound loadSound(String internalPath) {
        return Gdx.audio.newSound(Gdx.files.internal(internalPath));
    }

    private BitmapFont createScaledFont(float scale) {
        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.getData().setScale(scale);
        return font;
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

    public BitmapFont getTitleFont() { return titleFont; }
    public BitmapFont getHeadingFont() { return headingFont; }
    public BitmapFont getBodyFont() { return bodyFont; }
    public BitmapFont getSmallFont() { return smallFont; }

    public Sound getShootSound() { return shootSound; }
    public Sound getMonsterHitSound() { return monsterHitSound; }
    public Sound getMonsterDeadSound() { return monsterDeadSound; }
    public Sound getPlayerHit1Sound() { return playerHit1Sound; }
    public Sound getPlayerHit2Sound() { return playerHit2Sound; }
    public Sound getPlayerDeadSound() { return playerDeadSound; }

    public Cursor getBlankCursor() { return blankCursor; }

    public void dispose() {
        if (!initialized) {
            return;
        }
        safeDispose(whitePixel);
        safeDispose(skyBackdrop);
        safeDispose(groundBackdrop);
        safeDispose(flyingNormalTex);
        safeDispose(flyingGlassCannonTex);
        safeDispose(groundNormalTex);
        safeDispose(groundTankTex);
        safeDispose(butoIjoTex);
        safeDispose(crosshairTex);
        safeDispose(bulletFullTex);
        safeDispose(specialBulletFullTex);
        safeDispose(bulletEmptyTex);
        safeDispose(heartTex);
        safeDispose(warningRingTex);
        safeDispose(goldRingTex);
        safeDispose(weaponDropTex);

        if (titleFont != null) titleFont.dispose();
        if (headingFont != null) headingFont.dispose();
        if (bodyFont != null) bodyFont.dispose();
        if (smallFont != null) smallFont.dispose();

        safeDispose(shootSound);
        safeDispose(monsterHitSound);
        safeDispose(monsterDeadSound);
        safeDispose(playerHit1Sound);
        safeDispose(playerHit2Sound);
        safeDispose(playerDeadSound);

        if (blankCursor != null) {
            blankCursor.dispose();
        }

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
}
