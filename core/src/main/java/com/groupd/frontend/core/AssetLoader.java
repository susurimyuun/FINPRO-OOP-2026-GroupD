package com.groupd.frontend.core;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

/**
 * Singleton AssetLoader that procedurally generates crisp KLIWAN folklore textures
 * and UI assets so the game runs out-of-the-box with zero missing external files,
 * while remaining trivially swappable with custom PNG sprites later.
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

        whitePixel = createSolidTexture(1, 1, Color.WHITE);
        skyBackdrop = createSkyTexture();
        groundBackdrop = createGroundTexture();

        flyingNormalTex = createFlyingNormalGhostTexture();
        flyingGlassCannonTex = createFlyingGlassCannonTexture();
        groundNormalTex = createGroundNormalPocongTexture();
        groundTankTex = createGroundTankGenderuwoTexture();
        butoIjoTex = createButoIjoBossTexture();

        crosshairTex = createCrosshairTexture();
        bulletFullTex = createBulletTexture(true);
        specialBulletFullTex = createSpecialBulletTexture();
        bulletEmptyTex = createBulletTexture(false);
        heartTex = createHeartTexture();
        warningRingTex = createRingTexture(96, new Color(1f, 0.2f, 0.15f, 0.85f));
        goldRingTex = createRingTexture(96, new Color(1f, 0.84f, 0.22f, 0.90f));
        weaponDropTex = createWeaponDropTexture();

        titleFont = createScaledFont(3.2f);
        headingFont = createScaledFont(1.9f);
        bodyFont = createScaledFont(1.35f);
        smallFont = createScaledFont(1.05f);

        initialized = true;
    }

    private BitmapFont createScaledFont(float scale) {
        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.getData().setScale(scale);
        return font;
    }

    private Texture createSolidTexture(int width, int height, Color color) {
        Pixmap pm = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        pm.setColor(color);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    private Texture createSkyTexture() {
        int w = 640;
        int h = 185;
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);

        // Deep haunted midnight gradient (top darker, horizon misty blue-purple)
        for (int y = 0; y < h; y++) {
            float t = (float) y / (float) h;
            float r = 0.04f + 0.07f * t;
            float g = 0.05f + 0.08f * t;
            float b = 0.11f + 0.12f * t;
            pm.setColor(r, g, b, 1f);
            pm.drawLine(0, y, w - 1, y);
        }

        // Stars
        pm.setColor(0.85f, 0.9f, 1f, 0.7f);
        int[][] stars = {
            {45, 22}, {110, 48}, {175, 18}, {240, 35}, {310, 15}, {390, 42},
            {445, 25}, {580, 30}, {610, 62}, {82, 78}, {210, 68}, {350, 72}
        };
        for (int[] s : stars) {
            pm.fillCircle(s[0], s[1], 1);
        }

        // Eerie pale moon in upper right
        pm.setColor(0.95f, 0.92f, 0.78f, 0.2f);
        pm.fillCircle(520, 46, 34);
        pm.setColor(0.96f, 0.94f, 0.82f, 0.95f);
        pm.fillCircle(520, 46, 22);
        pm.setColor(0.08f, 0.09f, 0.16f, 0.95f);
        pm.fillCircle(528, 41, 18);

        // Haunted distant building & tree silhouettes along bottom of sky
        pm.setColor(0.05f, 0.06f, 0.09f, 1f);
        pm.fillRectangle(40, h - 55, 110, 55);
        pm.fillRectangle(62, h - 75, 65, 20);
        // Dark windows
        pm.setColor(0.18f, 0.22f, 0.20f, 0.65f);
        for (int wx = 52; wx <= 125; wx += 22) {
            pm.fillRectangle(wx, h - 42, 10, 14);
        }

        // Silhouette treeline
        pm.setColor(0.04f, 0.06f, 0.07f, 1f);
        for (int tx = 0; tx < w; tx += 28) {
            int th = 16 + ((tx * 19) % 26);
            pm.fillCircle(tx + 14, h - th / 2, 16);
        }
        pm.fillRectangle(0, h - 14, w, 14);

        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
    }

    private Texture createGroundTexture() {
        int w = 640;
        int h = 175;
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);

        // Dark Indonesian graveyard/courtyard ground gradient
        for (int y = 0; y < h; y++) {
            float t = (float) y / (float) h;
            float r = 0.09f + 0.05f * (1f - t);
            float g = 0.14f + 0.04f * (1f - t);
            float b = 0.10f + 0.02f * (1f - t);
            pm.setColor(r, g, b, 1f);
            pm.drawLine(0, y, w - 1, y);
        }

        // Horizon fence / misty divider along the very top of ground zone
        pm.setColor(0.16f, 0.24f, 0.20f, 0.9f);
        pm.fillRectangle(0, 0, w, 6);
        pm.setColor(0.24f, 0.34f, 0.28f, 0.6f);
        pm.fillRectangle(0, 6, w, 2);

        // Subtle stone path & tufts of grass
        pm.setColor(0.13f, 0.19f, 0.13f, 0.85f);
        for (int gx = 15; gx < w; gx += 42) {
            int gy = 25 + ((gx * 37) % 120);
            pm.fillTriangle(gx, gy, gx + 5, gy - 10, gx + 10, gy);
            pm.fillTriangle(gx + 6, gy, gx + 12, gy - 8, gx + 17, gy);
        }

        // Gravestone silhouettes in background of ground zone
        pm.setColor(0.15f, 0.17f, 0.18f, 0.75f);
        int[] tombX = {70, 215, 420, 560};
        for (int x : tombX) {
            pm.fillRectangle(x, 12, 18, 22);
            pm.fillCircle(x + 9, 12, 9);
        }

        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
    }

    /**
     * Flying Normal Enemy (Kuntilanak-inspired floating pale ghost).
     */
    private Texture createFlyingNormalGhostTexture() {
        int s = 96;
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);

        // Pale cyan outer aura
        pm.setColor(0.65f, 0.92f, 1.0f, 0.22f);
        pm.fillCircle(48, 48, 42);

        // Flowing white ghostly gown
        pm.setColor(0.88f, 0.95f, 0.98f, 0.95f);
        pm.fillTriangle(48, 16, 18, 86, 78, 86);
        pm.fillCircle(48, 34, 18);

        // Ragged ghostly bottom edge
        pm.setColor(0f, 0f, 0f, 0f);
        pm.setBlending(Pixmap.Blending.None);
        pm.fillCircle(30, 88, 9);
        pm.fillCircle(48, 88, 9);
        pm.fillCircle(66, 88, 9);
        pm.setBlending(Pixmap.Blending.SourceOver);

        // Long black hair framing face
        pm.setColor(0.08f, 0.08f, 0.12f, 1f);
        pm.fillCircle(48, 26, 16);
        pm.fillRectangle(32, 26, 8, 34);
        pm.fillRectangle(56, 26, 8, 34);

        // Pale face
        pm.setColor(0.92f, 0.94f, 0.96f, 1f);
        pm.fillCircle(48, 31, 11);

        // Hollow glowing cyan eyes
        pm.setColor(0.05f, 0.12f, 0.20f, 1f);
        pm.fillCircle(43, 30, 3);
        pm.fillCircle(53, 30, 3);
        pm.setColor(0.35f, 0.95f, 1.0f, 1f);
        pm.fillCircle(43, 30, 1);
        pm.fillCircle(53, 30, 1);

        // Eerie mouth
        pm.setColor(0.15f, 0.05f, 0.08f, 1f);
        pm.fillRectangle(44, 37, 8, 3);

        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
    }

    /**
     * Flying Glasscannon Speed Enemy (Kuyang / Crimson Speed Wraith).
     */
    private Texture createFlyingGlassCannonTexture() {
        int s = 96;
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);

        // Fiery crimson-orange glow
        pm.setColor(1.0f, 0.25f, 0.10f, 0.28f);
        pm.fillCircle(48, 44, 42);

        // Sharp flame wings / energy trails
        pm.setColor(1.0f, 0.35f, 0.08f, 0.92f);
        pm.fillTriangle(48, 12, 8, 52, 48, 44);
        pm.fillTriangle(48, 12, 88, 52, 48, 44);
        pm.setColor(1.0f, 0.72f, 0.15f, 0.95f);
        pm.fillTriangle(48, 22, 20, 48, 48, 42);
        pm.fillTriangle(48, 22, 76, 48, 48, 42);

        // Dangling crimson tendrils underneath
        pm.setColor(0.85f, 0.12f, 0.18f, 0.95f);
        pm.fillTriangle(38, 48, 30, 86, 44, 54);
        pm.fillTriangle(48, 50, 48, 90, 54, 54);
        pm.fillTriangle(58, 48, 66, 86, 52, 54);

        // Skull-like head
        pm.setColor(0.18f, 0.04f, 0.06f, 1f);
        pm.fillCircle(48, 36, 17);
        pm.setColor(0.95f, 0.85f, 0.78f, 1f);
        pm.fillCircle(48, 36, 13);

        // Piercing yellow-red eyes
        pm.setColor(1.0f, 0.15f, 0.05f, 1f);
        pm.fillTriangle(40, 32, 46, 35, 40, 38);
        pm.fillTriangle(56, 32, 50, 35, 56, 38);
        pm.setColor(1.0f, 0.95f, 0.3f, 1f);
        pm.fillCircle(42, 35, 2);
        pm.fillCircle(54, 35, 2);

        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
    }

    /**
     * Ground Normal Enemy (Pocong-inspired wrapped shroud spirit).
     */
    private Texture createGroundNormalPocongTexture() {
        int s = 96;
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);

        // Ground shadow
        pm.setColor(0f, 0f, 0f, 0.45f);
        pm.fillRectangle(26, 86, 44, 8);

        // Eerie greenish aura
        pm.setColor(0.55f, 0.95f, 0.65f, 0.20f);
        pm.fillCircle(48, 50, 38);

        // Top shroud knot ("tali pocong")
        pm.setColor(0.86f, 0.88f, 0.82f, 1f);
        pm.fillTriangle(48, 4, 36, 20, 60, 20);
        pm.setColor(0.45f, 0.42f, 0.35f, 1f);
        pm.fillRectangle(41, 16, 14, 4);

        // Wrapped cylindrical shroud body
        pm.setColor(0.84f, 0.86f, 0.78f, 1f);
        pm.fillCircle(48, 34, 17);
        pm.fillRectangle(31, 34, 34, 48);
        pm.fillCircle(48, 80, 14);

        // Rope ties around body
        pm.setColor(0.48f, 0.45f, 0.36f, 1f);
        pm.fillRectangle(30, 52, 36, 4);
        pm.fillRectangle(31, 70, 34, 4);

        // Dark recessed face opening
        pm.setColor(0.16f, 0.18f, 0.16f, 1f);
        pm.fillCircle(48, 35, 11);

        // Glowing pale-green eyes
        pm.setColor(0.65f, 1.0f, 0.55f, 1f);
        pm.fillCircle(43, 33, 3);
        pm.fillCircle(53, 33, 3);

        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
    }

    /**
     * Ground Tank Enemy (Genderuwo-inspired massive armored shadow titan).
     */
    private Texture createGroundTankGenderuwoTexture() {
        int s = 112;
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);

        // Heavy ground shadow
        pm.setColor(0f, 0f, 0f, 0.55f);
        pm.fillRectangle(16, 98, 80, 10);

        // Dark purple-crimson menacing aura
        pm.setColor(0.55f, 0.10f, 0.35f, 0.28f);
        pm.fillCircle(56, 56, 50);

        // Massive hulking shoulders and torso
        pm.setColor(0.16f, 0.10f, 0.14f, 1f);
        pm.fillCircle(30, 48, 20);
        pm.fillCircle(82, 48, 20);
        pm.fillRectangle(22, 42, 68, 52);

        // Heavy legs
        pm.fillRectangle(26, 84, 22, 20);
        pm.fillRectangle(64, 84, 22, 20);

        // Armored chest ridges / dark fur highlights
        pm.setColor(0.28f, 0.16f, 0.22f, 1f);
        pm.fillRectangle(34, 52, 44, 14);
        pm.fillRectangle(38, 70, 36, 12);

        // Horned head
        pm.setColor(0.12f, 0.08f, 0.10f, 1f);
        pm.fillCircle(56, 32, 18);

        // Curved bone horns
        pm.setColor(0.76f, 0.68f, 0.56f, 1f);
        pm.fillTriangle(40, 22, 24, 6, 44, 14);
        pm.fillTriangle(72, 22, 88, 6, 68, 14);

        // Glowing crimson eyes
        pm.setColor(1.0f, 0.12f, 0.12f, 1f);
        pm.fillCircle(49, 30, 4);
        pm.fillCircle(63, 30, 4);
        pm.setColor(1.0f, 0.85f, 0.5f, 1f);
        pm.fillCircle(49, 30, 2);
        pm.fillCircle(63, 30, 2);

        // Fanged jaw
        pm.setColor(0.92f, 0.88f, 0.80f, 1f);
        pm.fillTriangle(46, 42, 49, 36, 52, 42);
        pm.fillTriangle(60, 42, 63, 36, 66, 42);

        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
    }

    /**
     * Final Boss: Buto Ijo (Javanese Folklore Emerald Giant).
     * Features massive green muscular frame, wild dark mane, golden Javanese crown (jamang),
     * fierce bulging crimson-gold eyes, upward-curved white fangs/tusks, crimson batik waistcloth,
     * golden jewelry, and a heavy spiked war club (gada).
     */
    private Texture createButoIjoBossTexture() {
        int w = 144;
        int h = 160;
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);

        // Heavy ground shadow
        pm.setColor(0f, 0f, 0f, 0.55f);
        pm.fillRectangle(20, 144, 104, 12);

        // Mystical emerald boss aura
        pm.setColor(0.12f, 0.78f, 0.28f, 0.24f);
        pm.fillCircle(72, 82, 66);

        // Massive spiked war club (Gada) held in right hand
        pm.setColor(0.36f, 0.22f, 0.12f, 1f);
        pm.fillRectangle(112, 46, 12, 70); // handle
        pm.setColor(0.28f, 0.28f, 0.32f, 1f);
        pm.fillCircle(118, 42, 16); // heavy iron club head
        pm.setColor(0.85f, 0.85f, 0.90f, 1f);
        // Iron spikes on gada
        pm.fillTriangle(118, 18, 113, 28, 123, 28);
        pm.fillTriangle(138, 42, 130, 37, 130, 47);
        pm.fillTriangle(98, 42, 106, 37, 106, 47);
        pm.fillTriangle(132, 27, 124, 31, 129, 36);

        // Wild dark giant mane/hair behind head
        pm.setColor(0.08f, 0.10f, 0.08f, 1f);
        pm.fillCircle(72, 44, 32);
        pm.fillTriangle(38, 44, 24, 66, 48, 60);
        pm.fillTriangle(106, 44, 120, 66, 96, 60);

        // Towering emerald-green muscular torso, shoulders, and arms
        pm.setColor(0.14f, 0.56f, 0.22f, 1f);
        pm.fillCircle(36, 76, 22); // left shoulder
        pm.fillCircle(108, 76, 22); // right shoulder
        pm.fillRectangle(32, 66, 80, 56); // wide chest & belly
        pm.fillRectangle(18, 76, 22, 44); // left arm
        pm.fillRectangle(104, 76, 22, 44); // right arm gripping club

        // Lighter green muscle highlights (chest & abs)
        pm.setColor(0.24f, 0.70f, 0.30f, 1f);
        pm.fillCircle(56, 82, 14);
        pm.fillCircle(88, 82, 14);
        pm.fillCircle(72, 102, 18);

        // Golden Javanese armlets (kelat bahu) and royal necklace (kalung)
        pm.setColor(0.96f, 0.78f, 0.18f, 1f);
        pm.fillRectangle(18, 92, 22, 6);
        pm.fillRectangle(104, 92, 22, 6);
        pm.fillTriangle(52, 66, 92, 66, 72, 82);
        pm.setColor(0.85f, 0.16f, 0.18f, 1f);
        pm.fillCircle(72, 74, 4); // ruby jewel

        // Muscular green legs
        pm.setColor(0.12f, 0.48f, 0.19f, 1f);
        pm.fillRectangle(38, 118, 24, 30);
        pm.fillRectangle(82, 118, 24, 30);

        // Crimson & gold traditional Javanese waistcloth (kain)
        pm.setColor(0.68f, 0.12f, 0.16f, 1f);
        pm.fillRectangle(32, 110, 80, 22);
        pm.fillTriangle(56, 128, 88, 128, 72, 144);
        pm.setColor(0.96f, 0.78f, 0.18f, 1f);
        pm.fillRectangle(32, 109, 80, 5); // gold belt
        pm.fillCircle(72, 112, 6);

        // Giant green head
        pm.setColor(0.16f, 0.62f, 0.24f, 1f);
        pm.fillCircle(72, 46, 24);
        pm.fillRectangle(52, 44, 40, 22);

        // Golden Javanese crown/headband (Jamang)
        pm.setColor(0.96f, 0.78f, 0.18f, 1f);
        pm.fillRectangle(48, 26, 48, 7);
        pm.fillTriangle(72, 10, 58, 27, 86, 27);
        pm.fillTriangle(52, 17, 46, 27, 58, 27);
        pm.fillTriangle(92, 17, 86, 27, 98, 27);
        pm.setColor(0.92f, 0.18f, 0.20f, 1f);
        pm.fillCircle(72, 22, 4);

        // Fierce bulging red-yellow eyes & furrowed brow
        pm.setColor(0.06f, 0.24f, 0.10f, 1f);
        pm.fillRectangle(52, 36, 16, 4);
        pm.fillRectangle(76, 36, 16, 4);
        pm.setColor(1.0f, 0.92f, 0.22f, 1f);
        pm.fillCircle(60, 44, 6);
        pm.fillCircle(84, 44, 6);
        pm.setColor(0.92f, 0.10f, 0.10f, 1f);
        pm.fillCircle(60, 44, 3);
        pm.fillCircle(84, 44, 3);

        // Wide roaring mouth with iconic upward-curving white Buto Ijo tusks
        pm.setColor(0.24f, 0.04f, 0.06f, 1f);
        pm.fillRectangle(54, 54, 36, 10);
        pm.setColor(0.96f, 0.95f, 0.88f, 1f);
        // Upward curved tusks
        pm.fillTriangle(52, 62, 46, 44, 59, 60);
        pm.fillTriangle(92, 62, 98, 44, 85, 60);
        // Upper fangs
        pm.fillTriangle(62, 54, 65, 61, 68, 54);
        pm.fillTriangle(76, 54, 79, 61, 82, 54);

        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
    }

    private Texture createCrosshairTexture() {
        int s = 48;
        int c = s / 2;
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);

        // Outer ring
        pm.setColor(1f, 0.25f, 0.2f, 0.95f);
        pm.drawCircle(c, c, 17);
        pm.drawCircle(c, c, 16);

        // Cross ticks
        pm.fillRectangle(c - 1, 2, 2, 11);
        pm.fillRectangle(c - 1, s - 13, 2, 11);
        pm.fillRectangle(2, c - 1, 11, 2);
        pm.fillRectangle(s - 13, c - 1, 11, 2);

        // Center aiming dot
        pm.setColor(1f, 0.95f, 0.4f, 1f);
        pm.fillCircle(c, c, 2);

        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
    }

    private Texture createBulletTexture(boolean full) {
        int w = 14;
        int h = 28;
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);

        if (full) {
            pm.setColor(0.95f, 0.72f, 0.20f, 1f);
            pm.fillTriangle(7, 1, 2, 10, 12, 10);
            pm.setColor(0.85f, 0.58f, 0.14f, 1f);
            pm.fillRectangle(2, 10, 10, 14);
            pm.setColor(0.60f, 0.40f, 0.10f, 1f);
            pm.fillRectangle(1, 24, 12, 3);
        } else {
            pm.setColor(0.32f, 0.34f, 0.38f, 0.45f);
            pm.fillTriangle(7, 1, 2, 10, 12, 10);
            pm.fillRectangle(2, 10, 10, 17);
        }

        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    private Texture createHeartTexture() {
        int s = 28;
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        pm.setColor(0.92f, 0.18f, 0.24f, 1f);
        pm.fillCircle(9, 10, 7);
        pm.fillCircle(19, 10, 7);
        pm.fillTriangle(2, 12, 26, 12, 14, 26);
        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    private Texture createRingTexture(int size, Color color) {
        int c = size / 2;
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pm.setColor(color);
        for (int r = c - 6; r <= c - 2; r++) {
            pm.drawCircle(c, c, r);
        }
        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
    }

    private Texture createSpecialBulletTexture() {
        int w = 16;
        int h = 30;
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);

        // Glowing crimson-gold heavy 2x damage bullet
        pm.setColor(1.0f, 0.92f, 0.35f, 1f);
        pm.fillTriangle(8, 1, 2, 11, 14, 11);
        pm.setColor(0.92f, 0.24f, 0.20f, 1f);
        pm.fillRectangle(2, 11, 12, 14);
        pm.setColor(1.0f, 0.78f, 0.18f, 1f);
        pm.fillRectangle(1, 25, 14, 4);
        pm.setColor(1.0f, 0.98f, 0.75f, 0.9f);
        pm.fillRectangle(5, 12, 2, 11);

        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    /**
     * Shootable Power Weapon Drop icon (Sacred Revolver glowing relic).
     */
    private Texture createWeaponDropTexture() {
        int s = 80;
        int c = s / 2;
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);

        // Outer golden radiance
        pm.setColor(1.0f, 0.80f, 0.18f, 0.30f);
        pm.fillCircle(c, c, 38);

        // Dark purple-gold medallion base
        pm.setColor(0.18f, 0.08f, 0.26f, 0.95f);
        pm.fillCircle(c, c, 30);
        pm.setColor(1.0f, 0.82f, 0.22f, 1f);
        pm.drawCircle(c, c, 30);
        pm.drawCircle(c, c, 29);

        // Stylized golden Sacred Revolver silhouette inside badge
        // Barrel
        pm.setColor(0.95f, 0.95f, 0.98f, 1f);
        pm.fillRectangle(32, 27, 30, 8);
        pm.setColor(1.0f, 0.82f, 0.22f, 1f);
        pm.fillRectangle(58, 24, 4, 4); // front sight
        // Cylinder & frame
        pm.setColor(1.0f, 0.75f, 0.18f, 1f);
        pm.fillRectangle(28, 33, 18, 13);
        pm.setColor(0.85f, 0.22f, 0.18f, 1f);
        pm.fillCircle(37, 39, 5); // crimson enchanted chamber
        // Grip
        pm.setColor(0.56f, 0.30f, 0.14f, 1f);
        pm.fillTriangle(28, 42, 18, 58, 30, 58);
        pm.fillTriangle(28, 42, 34, 46, 30, 58);
        // Trigger guard
        pm.setColor(1.0f, 0.85f, 0.35f, 1f);
        pm.drawRectangle(34, 45, 9, 7);

        // Corner sparkles
        pm.setColor(1.0f, 0.96f, 0.65f, 1f);
        pm.fillCircle(20, 22, 2);
        pm.fillCircle(60, 52, 2);

        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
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

        initialized = false;
    }

    private void safeDispose(Texture texture) {
        if (texture != null) {
            texture.dispose();
        }
    }
}
