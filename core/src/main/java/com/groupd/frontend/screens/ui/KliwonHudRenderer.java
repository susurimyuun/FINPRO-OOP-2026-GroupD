package com.groupd.frontend.screens.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;
import com.groupd.frontend.systems.GameAssets;
import com.groupd.frontend.ui.HudSkin;
import com.groupd.frontend.ui.HudSkinFactory;
import com.groupd.frontend.ui.KliwonTheme;

public class KliwonHudRenderer implements Disposable {

    public enum Part {
        HEALTH, AMMO, GUN
    }

    // later will change to better layout
    private float hpX = 1045f;
    private float hpY = 681f;

    private float ammoX = 870f;
    private float ammoY = 6f;

    private float gunX = 30f;
    private float gunY = 70f;

    private final GameAssets assets;
    private final BitmapFont font;

    private HudSkin skin;
    private boolean classic = false;

    public KliwonHudRenderer() {
        assets = GameAssets.getInstance();
        font = new BitmapFont();
        font.getData().setScale(1.15f);

        skin = HudSkinFactory.create(
            HudSkinFactory.Style.KLIWON
        );
    }

    public void toggleSkin() {
        classic = !classic;

        skin = HudSkinFactory.create(
            classic
                ? HudSkinFactory.Style.CLASSIC
                : HudSkinFactory.Style.KLIWON
        );
    }

    public boolean isClassic() {
        return classic;
    }

    public void move(Part part, float dx, float dy) {
        switch (part) {
            case HEALTH:
                hpX += dx;
                hpY += dy;
                break;
            case AMMO:
                ammoX += dx;
                ammoY += dy;
                break;
            case GUN:
                gunX += dx;
                gunY += dy;
                break;
        }
    }

    public String getPosition(Part part) {
        switch (part) {
            case HEALTH:
                return "HEALTH x=" + Math.round(hpX)
                    + " y=" + Math.round(hpY);
            case AMMO:
                return "AMMO x=" + Math.round(ammoX)
                    + " y=" + Math.round(ammoY);
            case GUN:
                return "GUN x=" + Math.round(gunX)
                    + " y=" + Math.round(gunY);
            default:
                return "";
        }
    }

    public void render(
        SpriteBatch batch,
        int currentHp,
        int maxHp,
        int currentAmmo,
        int maxAmmo,
        boolean specialWeapon,
        int score,
        float mouseX,
        float mouseY
    ) {
        Texture pixel = assets.getWhitePixel();

        float hpRatio = MathUtils.clamp(
            (float) currentHp / Math.max(1, maxHp),
            0f, 1f
        );

        // background panels
        skin.drawTopPanel(batch, pixel);
        skin.drawBottomPanel(batch, pixel);

        // stage &score
        font.setColor(KliwonTheme.TEXT);
        font.draw(batch, "KLIWON - STAGE 01", 20f, 700f);
        font.draw(batch, "GHOSTS LEFT: 07", 420f, 700f);
        font.draw(batch, "SCORE: " + score, 660f, 700f);

        // moving healthbar
        skin.drawHealthBar(
            batch,
            pixel,
            assets.getOptionalTexture("ui/hud/heart.png"),
            hpRatio,
            hpX,
            hpY,
            210f,
            22f
        );

        font.setColor(Color.WHITE);
        font.draw(
            batch,
            "HP " + currentHp + "/" + maxHp,
            hpX + 53f,
            hpY + 17f
        );

        // ammo
        skin.drawAmmoFrame(
            batch, pixel,
            ammoX, ammoY,
            270f, 36f
        );

        // bullets (shows whether it's there or not)
        for (int i = 0; i < maxAmmo; i++) {
            if (i < currentAmmo) {
                batch.setColor(
                    specialWeapon
                        ? Color.GOLD
                        : KliwonTheme.TEXT
                );
            } else {
                batch.setColor(
                    0.30f, 0.28f, 0.30f, 1f
                );
            }

            batch.draw(
                pixel,
                ammoX + 12f + i * 14f,
                ammoY + 8f,
                9f,
                20f
            );
        }

        batch.setColor(Color.WHITE);
        font.setColor(Color.WHITE);

        font.draw(
            batch,
            currentAmmo + "/" + maxAmmo,
            ammoX + 224f,
            ammoY + 25f
        );

        // weapon drawing
        skin.drawGun(
            batch,
            specialWeapon,
            gunX, gunY,
            180f, 100f
        );

        String gunPath = specialWeapon
            ? "sprites/weapons/sacred_revolver.png"
            : "sprites/weapons/exorcist_pistol.png";

        // gun temporary
        if (assets.getOptionalTexture(gunPath) == null) {
            batch.setColor(
                0.18f, 0.12f, 0.15f, 0.90f
            );

            batch.draw(
                pixel,
                gunX, gunY,
                180f, 100f
            );

            batch.setColor(Color.WHITE);
            font.draw(
                batch,
                specialWeapon
                    ? "SACRED REVOLVER"
                    : "PLASTIC PISTOL",
                gunX + 12f,
                gunY + 52f
            );
        }

        // crosshair
        Texture crosshair = skin.getCrosshair(
            assets.getOptionalTexture(
                "ui/hud/crosshair.png"
            )
        );

        batch.setColor(Color.WHITE);

        if (crosshair != null) {
            batch.draw(
                crosshair,
                mouseX - 37f,
                mouseY - 37f,
                74f,
                74f
            );
        } else {
            // crosshair temporary
            batch.setColor(KliwonTheme.ACCENT);
            batch.draw(
                pixel,
                mouseX - 18f,
                mouseY - 1f,
                36f, 2f
            );
            batch.draw(
                pixel,
                mouseX - 1f,
                mouseY - 18f,
                2f, 36f
            );
        }

        batch.setColor(Color.WHITE);
    }

    @Override
    public void dispose() {
        font.dispose();
    }
}
