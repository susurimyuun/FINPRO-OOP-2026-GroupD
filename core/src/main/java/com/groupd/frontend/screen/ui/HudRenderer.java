package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.GameManager;
import com.groupd.frontend.entity.item.TacticalPickup;
import com.groupd.frontend.entity.player.Player;
import com.groupd.frontend.entity.player.Weapon;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameObserver;

import java.util.Locale;

/**
 * Renders the gameplay HUD (Player HP, 15-bullet magazine, 0.5s reload
 * progress,
 * Stage/Score/Combo counters, hitmarker crosshair, and damage vignette).
 * Zero per-frame Color allocations. Observes GameEventBus for instant feedback.
 */
public class HudRenderer implements GameObserver {
    private static final float CROSSHAIR_SPIN_SPEED = -70f;
    private static final float CROSSHAIR_BASE_SIZE = 74f;
    private static final float HITMARKER_DURATION = 0.14f;

    private static final Color AMMO_LOW_COLOR = new Color(1f, 0.45f, 0.25f, 1f);
    private static final Color AMMO_NORMAL_COLOR = new Color(1f, 0.88f, 0.45f, 1f);
    private static final Color COMBO_GOLD_COLOR = new Color(1f, 0.84f, 0.28f, 1f);
    private static final Color COMBO_HOT_COLOR = new Color(1f, 0.40f, 0.22f, 1f);

    private static final Color PAPER_INK_COLOR = KliwonTheme.CHARCOAL_SOOT;
    private static final Color PAPER_SUB_INK = KliwonTheme.AGED_BRASS;
    private static final Color PAPER_DANGER_INK = KliwonTheme.RED_VELVET;
    private static final Color HP_CAPTION_COLOR = new Color(0.86f, 0.80f, 0.72f, 0.94f);
    private static final Color AMMO_TRAY_BG = new Color(0.102f, 0.098f, 0.090f, 0.90f);
    private static final Color AMMO_TRAY_BORDER = new Color(0.416f, 0.290f, 0.145f, 0.82f);

    private final GlyphLayout layout;
    private HudSkin skin;
    private HudSkinFactory.Style skinStyle;
    private float lastDelta;
    private float delayedHpRatio;
    private boolean hpTrailInitialized;
    private float damageFlashTimer;
    private float muzzleFlashTimer;
    private float hitmarkerTimer;
    private float crosshairSpinAngle;
    private float toastTimer;
    private String toastMessage;

    public HudRenderer() {
        this.layout = new GlyphLayout();
        this.skinStyle = HudSkinFactory.Style.KLIWON;
        this.skin = HudSkinFactory.create(this.skinStyle);
        this.lastDelta = 0f;
        this.delayedHpRatio = 1f;
        this.hpTrailInitialized = false;
        this.damageFlashTimer = 0f;
        this.muzzleFlashTimer = 0f;
        this.hitmarkerTimer = 0f;
        this.crosshairSpinAngle = 0f;
        this.toastTimer = 0f;
        this.toastMessage = "";
    }

    public void setSkinStyle(HudSkinFactory.Style style) {
        if (style != null && style != this.skinStyle) {
            this.skinStyle = style;
            this.skin = HudSkinFactory.create(style);
        }
    }

    public void toggleSkinStyle() {
        setSkinStyle(skinStyle == HudSkinFactory.Style.KLIWON
                ? HudSkinFactory.Style.CLASSIC
                : HudSkinFactory.Style.KLIWON);
    }

    public HudSkinFactory.Style getSkinStyle() {
        return skinStyle;
    }

    @Override
    public void onGameEvent(GameEvent event, Object payload) {
        if (event == GameEvent.PLAYER_DAMAGED || event == GameEvent.ENEMY_HIT_PLAYER) {
            damageFlashTimer = 0.35f;
        } else if (event == GameEvent.PLAYER_SHOT) {
            muzzleFlashTimer = 0.08f;
        } else if (event == GameEvent.SHOT_HIT) {
            hitmarkerTimer = HITMARKER_DURATION;
        } else if (event == GameEvent.RELOAD_BLOCKED_FULL) {
            int maxAmmo = payload instanceof Integer ? ((Integer) payload).intValue() : GameConfig.WEAPON_MAX_AMMO;
            showToast("MAGAZINE FULL (" + maxAmmo + "/" + maxAmmo + ")", 1.0f);
        } else if (event == GameEvent.RELOAD_STARTED) {
            float cooldown = payload instanceof Float ? ((Float) payload).floatValue()
                    : GameConfig.WEAPON_RELOAD_COOLDOWN;
            showToast("RELOADING...", cooldown);
        } else if (event == GameEvent.WEAPON_DROPPED) {
            showToast("SPECIAL GUN DROPPED! SHOOT IT!", 1.8f);
        } else if (event == GameEvent.WEAPON_PICKUP_COLLECTED) {
            showToast("SPECIAL GUN ACTIVE! (8 ROUNDS | 2 DMG | 5.0s)", 2.2f);
        } else if (event == GameEvent.WEAPON_EXPIRED) {
            showToast("RETURNED TO ORIGINAL WEAPON", 1.5f);
        } else if (event == GameEvent.TACTICAL_PICKUP_DROPPED) {
            if (payload instanceof TacticalPickup) {
                TacticalPickup pickup = (TacticalPickup) payload;
                showToast(pickup.getKind() == TacticalPickup.Kind.HOLY_TALISMAN
                        ? "MEDKIT DROPPED! SHOOT IT!"
                        : "ADDERALL DROPPED! SHOOT IT!", 1.8f);
            } else {
                showToast("TACTICAL DROP! SHOOT IT!", 1.8f);
            }
        } else if (event == GameEvent.STAGE_BONUS_AWARDED && payload instanceof String) {
            showToast((String) payload, 2.4f);
        }
    }

    public void reset() {
        this.damageFlashTimer = 0f;
        this.muzzleFlashTimer = 0f;
        this.hitmarkerTimer = 0f;
        this.toastTimer = 0f;
        this.toastMessage = "";
        this.lastDelta = 0f;
        this.delayedHpRatio = 1f;
        this.hpTrailInitialized = false;
        if (this.skin != null) {
            this.skin.reset();
        }
    }

    public void showToast(String message, float duration) {
        this.toastMessage = message;
        this.toastTimer = duration;
    }

    public void update(float delta) {
        this.lastDelta = delta;
        if (damageFlashTimer > 0f) {
            damageFlashTimer = Math.max(0f, damageFlashTimer - delta);
        }
        if (muzzleFlashTimer > 0f) {
            muzzleFlashTimer = Math.max(0f, muzzleFlashTimer - delta);
        }
        if (hitmarkerTimer > 0f) {
            hitmarkerTimer = Math.max(0f, hitmarkerTimer - delta);
        }
        crosshairSpinAngle = (crosshairSpinAngle + CROSSHAIR_SPIN_SPEED * delta) % 360f;
        if (toastTimer > 0f) {
            toastTimer = Math.max(0f, toastTimer - delta);
        }
    }

    public void render(
            SpriteBatch batch,
            Player player,
            int stageNumber,
            String stageTitle,
            int remainingEnemies,
            float mouseWorldX,
            float mouseWorldY,
            boolean showCrosshair) {
        render(batch, player, stageNumber, stageTitle, remainingEnemies,
                0, 1.0f, mouseWorldX, mouseWorldY, showCrosshair);
    }

    public void render(
            SpriteBatch batch,
            Player player,
            int stageNumber,
            String stageTitle,
            int remainingEnemies,
            int comboStreak,
            float comboMultiplier,
            float mouseWorldX,
            float mouseWorldY,
            boolean showCrosshair) {
        render(batch, player, stageNumber, stageTitle, remainingEnemies,
                comboStreak, comboMultiplier, 0f, mouseWorldX, mouseWorldY, showCrosshair);
    }

    public void render(
            SpriteBatch batch,
            Player player,
            int stageNumber,
            String stageTitle,
            int remainingEnemies,
            int comboStreak,
            float comboMultiplier,
            float spiritBellRemaining,
            float mouseWorldX,
            float mouseWorldY,
            boolean showCrosshair) {
        AssetLoader assets = AssetLoader.getInstance();
        Texture pixel = assets.getWhitePixel();
        BitmapFont body = assets.getBodyFont();
        BitmapFont small = assets.getSmallFont();
        BitmapFont typewriter = assets.getTypewriterFont();

        if (spiritBellRemaining > 0f) {
            float bellRatio = Math.min(1f, spiritBellRemaining / GameConfig.SPIRIT_BELL_DURATION);
            batch.setColor(0.22f, 0.78f, 0.96f, 0.14f * bellRatio);
            batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
            batch.setColor(Color.WHITE);
        }

        if (damageFlashTimer > 0f) {
            float alpha = (damageFlashTimer / 0.35f) * 0.42f;
            batch.setColor(0.95f, 0.08f, 0.08f, alpha);
            batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
            batch.setColor(Color.WHITE);
        }

        skin.drawTopPanel(batch, pixel);

        String stageBadge = String.format(Locale.US, "STAGE %02d", stageNumber);
        String ghostCount = String.format(Locale.US, "GHOSTS LEFT: %02d", remainingEnemies);
        String scoreCount = String.format(Locale.US, "SCORE: %06d", GameManager.getInstance().getScore());
        BitmapFont labelFont = (typewriter != null) ? typewriter : body;
        drawPaperLabel(batch, assets, labelFont, stageBadge, 18f, 652f, 224f, 58f);
        drawPaperLabel(batch, assets, labelFont, ghostCount, 256f, 652f, 264f, 58f);
        drawPaperLabel(batch, assets, labelFont, scoreCount, 534f, 652f, 242f, 58f);

        if (comboStreak >= 2) {
            String comboTxt = String.format(Locale.US, "%d HIT (%.1fx)", comboStreak, comboMultiplier);
            float origScaleX = body.getData().scaleX;
            float origScaleY = body.getData().scaleY;
            layout.setText(body, comboTxt);
            float comboSlotW = 166f;
            if (layout.width > comboSlotW && layout.width > 0f) {
                float fit = comboSlotW / layout.width;
                body.getData().setScale(origScaleX * fit, origScaleY * fit);
                layout.setText(body, comboTxt);
            }
            body.setColor(comboMultiplier >= 2.0f ? COMBO_HOT_COLOR : COMBO_GOLD_COLOR);
            body.draw(batch, comboTxt, 784f + (comboSlotW - layout.width) * 0.5f, 690f);
            body.getData().setScale(origScaleX, origScaleY);
            body.setColor(Color.WHITE);
        }

        float hpRatio = MathUtils.clamp(player.getHpRatio(), 0f, 1f);
        if (!hpTrailInitialized) {
            delayedHpRatio = hpRatio;
            hpTrailInitialized = true;
        } else if (hpRatio >= delayedHpRatio) {
            delayedHpRatio = hpRatio;
        } else {
            delayedHpRatio = MathUtils.lerp(delayedHpRatio, hpRatio, Math.min(1f, lastDelta * 4.2f));
        }
        skin.update(lastDelta, hpRatio);

        float hpBarW = 226f;
        float hpBarH = 26f;
        float hpBarX = GameConfig.WORLD_WIDTH - 252f;
        float hpBarY = 670f;
        if (skinStyle == HudSkinFactory.Style.KLIWON
                && assets.getHudHpFrame() != null && assets.getHudHpFill() != null) {
            Texture fill = assets.getHudHpFill();
            Texture frame = assets.getHudHpFrame();
            Texture paintedHeart = assets.getHudHeartArtwork();
            batch.setColor(0.14f, 0.04f, 0.05f, 0.90f);
            batch.draw(pixel, hpBarX, hpBarY, hpBarW, hpBarH);
            if (delayedHpRatio > hpRatio + 0.002f) {
                batch.setColor(KliwonTheme.HP_DELAYED_DRAIN);
                batch.draw(pixel, hpBarX + 3f, hpBarY + 2f,
                        (hpBarW - 6f) * delayedHpRatio, hpBarH - 4f);
            }
            batch.setColor(Color.WHITE);
            int visible = Math.round(fill.getWidth() * hpRatio);
            if (visible > 0) {
                batch.draw(fill, hpBarX + 3f, hpBarY + 2f,
                        (hpBarW - 6f) * hpRatio, hpBarH - 4f,
                        0, 0, visible, fill.getHeight(), false, false);
            }
            batch.draw(frame, hpBarX - 10f, hpBarY - 10f, hpBarW + 20f, hpBarH + 20f);
            if (paintedHeart != null) {
                batch.draw(paintedHeart, hpBarX - 64f, hpBarY - 17f, 58f, 62f);
            }
            String hpText = player.getCurrentHp() + "/" + player.getMaxHp();
            float origSX = labelFont.getData().scaleX;
            float origSY = labelFont.getData().scaleY;
            labelFont.getData().setScale(origSX * 0.82f, origSY * 0.82f);
            labelFont.setColor(HP_CAPTION_COLOR);
            layout.setText(labelFont, hpText);
            labelFont.draw(batch, hpText, hpBarX + (hpBarW - layout.width) * 0.5f, hpBarY - 11f);
            labelFont.getData().setScale(origSX, origSY);
            labelFont.setColor(Color.WHITE);
        } else {
            skin.drawHealthBar(batch, pixel, assets.getHeartTex(), hpRatio, hpBarX, hpBarY, hpBarW, hpBarH);
            String hpText = "HP " + player.getCurrentHp() + " / " + player.getMaxHp();
            small.setColor(Color.WHITE);
            layout.setText(small, hpText);
            small.draw(batch, hpText, hpBarX + (hpBarW - layout.width) * 0.5f, hpBarY + 18f);
        }

        float buffBarY = 616f;
        if (player.isSpecialWeaponActive()) {
            float pBarW = 360f;
            float pBarH = 26f;
            float pBarX = (GameConfig.WORLD_WIDTH - pBarW) * 0.5f;

            batch.setColor(KliwonTheme.CHARCOAL_SOOT.r, KliwonTheme.CHARCOAL_SOOT.g, KliwonTheme.CHARCOAL_SOOT.b, 0.92f);
            batch.draw(pixel, pBarX, buffBarY, pBarW, pBarH);
            batch.setColor(KliwonTheme.AGED_BRASS.r, KliwonTheme.AGED_BRASS.g, KliwonTheme.AGED_BRASS.b, 0.90f);
            batch.draw(pixel, pBarX, buffBarY, pBarW, 1.5f);
            batch.draw(pixel, pBarX, buffBarY + pBarH - 1.5f, pBarW, 1.5f);
            batch.setColor(0.84f, 0.62f, 0.24f, 0.95f);
            batch.draw(pixel, pBarX + 2f, buffBarY + 2f,
                    (pBarW - 4f) * player.getSpecialWeaponTimeProgress(), pBarH - 4f);
            batch.setColor(Color.WHITE);

            String specialTxt = String.format(
                    Locale.US,
                    "%s (2 DMG)  %.1fs",
                    player.getWeapon().getWeaponName().toUpperCase(Locale.US),
                    player.getSpecialWeaponTimeRemaining());
            layout.setText(small, specialTxt);
            float sx = pBarX + (pBarW - layout.width) * 0.5f;
            float sy = buffBarY + 19f;
            small.setColor(0.05f, 0.04f, 0.04f, 0.92f);
            small.draw(batch, specialTxt, sx + 1f, sy - 1f);
            small.setColor(Color.WHITE);
            small.draw(batch, specialTxt, sx, sy);
            buffBarY -= 32f;
        }

        if (spiritBellRemaining > 0f) {
            float bBarW = 320f;
            float bBarH = 24f;
            float bBarX = (GameConfig.WORLD_WIDTH - bBarW) * 0.5f;
            float bellRatio = Math.max(0f, Math.min(1f, spiritBellRemaining / GameConfig.SPIRIT_BELL_DURATION));
            batch.setColor(0.05f, 0.14f, 0.22f, 0.92f);
            batch.draw(pixel, bBarX, buffBarY, bBarW, bBarH);
            batch.setColor(0.28f, 0.86f, 1.0f, 0.90f);
            batch.draw(pixel, bBarX + 2f, buffBarY + 2f, (bBarW - 4f) * bellRatio, bBarH - 4f);
            batch.setColor(Color.WHITE);

            String bellTxt = String.format(Locale.US, "ADDERALL: TIME SLOW  %.1fs", spiritBellRemaining);
            layout.setText(small, bellTxt);
            float bx = bBarX + (bBarW - layout.width) * 0.5f;
            float by = buffBarY + 18f;
            small.setColor(0.04f, 0.06f, 0.08f, 0.92f);
            small.draw(batch, bellTxt, bx + 1f, by - 1f);
            small.setColor(Color.WHITE);
            small.draw(batch, bellTxt, bx, by);
        }

        skin.drawBottomPanel(batch, pixel);
        Weapon weapon = player.getWeapon();
        Texture stitchedPanel = assets.getHudStitchedPanel();

        if (stitchedPanel != null && skinStyle == HudSkinFactory.Style.KLIWON) {
            // Bottom-left stitched parchment patch: active weapon (+ Special Gun artwork when equipped) & controls
            float leftX = 16f;
            float leftY = 6f;
            float leftW = 316f;
            float leftH = 94f;
            batch.setColor(0f, 0f, 0f, 0.42f);
            batch.draw(stitchedPanel, leftX + 4f, leftY - 4f, leftW, leftH);
            batch.setColor(Color.WHITE);
            batch.draw(stitchedPanel, leftX, leftY, leftW, leftH);

            Texture specialGunTex = assets.getWeaponDropTex();
            if (weapon.isSpecialWeapon() && specialGunTex != null) {
                float gunMaxH = 52f;
                float gunAspect = specialGunTex.getHeight() > 0
                        ? (float) specialGunTex.getWidth() / (float) specialGunTex.getHeight()
                        : 1f;
                float gunH = gunMaxH;
                float gunW = gunH * gunAspect;
                float gunX = leftX + 32f;
                float gunY = leftY + (leftH - gunH) * 0.5f + 1f;
                batch.setColor(0f, 0f, 0f, 0.40f);
                batch.draw(specialGunTex, gunX + 2f, gunY - 2f, gunW, gunH);
                batch.setColor(Color.WHITE);
                batch.draw(specialGunTex, gunX, gunY, gunW, gunH);

                float textLeft = gunX + gunW + 8f;
                float textW = (leftX + leftW - 30f) - textLeft;
                float textCenterX = textLeft + textW * 0.5f;
                drawFittedTypewriter(batch, labelFont, "SPECIAL GUN (2x)",
                        textCenterX, leftY + 75f, textW, 0.82f, PAPER_DANGER_INK);
                drawFittedTypewriter(batch, labelFont,
                        String.format(Locale.US, "2x DMG  |  %.1fs LEFT", player.getSpecialWeaponTimeRemaining()),
                        textCenterX, leftY + 51f, textW, 0.58f, PAPER_INK_COLOR);
                drawFittedTypewriter(batch, labelFont, "[LMB] SHOOT  [R/RMB] RELOAD",
                        textCenterX, leftY + 33f, textW, 0.52f, PAPER_SUB_INK);
            } else {
                drawFittedTypewriter(batch, labelFont, "EXORCIST PISTOL",
                        leftX + leftW * 0.5f, leftY + 75f, leftW - 58f, 0.88f, PAPER_INK_COLOR);
                drawFittedTypewriter(batch, labelFont, "[LMB] SHOOT  [R/RMB] RELOAD",
                        leftX + leftW * 0.5f, leftY + 50f, leftW - 58f, 0.58f, PAPER_SUB_INK);
                drawFittedTypewriter(batch, labelFont, "[ESC] PAUSE  [M] MUTE  [F3] DBG",
                        leftX + leftW * 0.5f, leftY + 34f, leftW - 58f, 0.54f, PAPER_SUB_INK);
            }

            // Bottom-right stitched parchment patch: ammo.png emblem + AMMO counter + recessed chamber for bullets
            float rightW = 418f;
            float rightH = 96f;
            float rightX = GameConfig.WORLD_WIDTH - rightW - 16f;
            float rightY = 6f;
            batch.setColor(0f, 0f, 0f, 0.42f);
            batch.draw(stitchedPanel, rightX + 4f, rightY - 4f, rightW, rightH);
            batch.setColor(Color.WHITE);
            batch.draw(stitchedPanel, rightX, rightY, rightW, rightH);

            Texture ammoBoxTex = assets.getAmmoBoxTex();
            float contentLeftX = rightX + 36f;
            if (ammoBoxTex != null) {
                float ammoAspect = ammoBoxTex.getHeight() > 0
                        ? (float) ammoBoxTex.getWidth() / (float) ammoBoxTex.getHeight()
                        : 1.11f;
                float ammoH = 48f;
                float ammoW = ammoH * ammoAspect;
                float reloadBob = weapon.isReloading()
                        ? MathUtils.sin(weapon.getReloadProgress() * MathUtils.PI * 2f) * 2.5f
                        : 0f;
                float ammoX = rightX + 36f;
                float ammoY = rightY + (rightH - ammoH) * 0.5f + reloadBob;
                batch.setColor(0f, 0f, 0f, 0.42f);
                batch.draw(ammoBoxTex, ammoX + 2.5f, ammoY - 2.5f, ammoW, ammoH);
                if (weapon.isSpecialWeapon()) {
                    batch.setColor(1f, 0.94f, 0.72f, 1f);
                } else {
                    batch.setColor(Color.WHITE);
                }
                batch.draw(ammoBoxTex, ammoX, ammoY, ammoW, ammoH);
                batch.setColor(Color.WHITE);
                contentLeftX = ammoX + ammoW + 8f;
            }

            float trayX = contentLeftX;
            float trayY = rightY + 21f;
            float trayW = (rightX + rightW - 36f) - trayX;
            float trayH = 34f;

            String ammoHeader = weapon.isReloading()
                    ? String.format(Locale.US, "RELOADING %.1fs", weapon.getReloadTimeRemaining())
                    : ("AMMO " + weapon.getCurrentAmmo() + "/" + weapon.getMaxAmmo());
            Color headerInk = (weapon.isReloading() || weapon.getCurrentAmmo() <= 3)
                    ? PAPER_DANGER_INK : PAPER_INK_COLOR;
            drawFittedTypewriter(batch, labelFont, ammoHeader,
                    trayX + trayW * 0.5f, rightY + 77f, trayW, 0.86f, headerInk);

            // Recessed dark chamber inside the stitched border so luminous bullet icons pop clearly
            batch.setColor(AMMO_TRAY_BG);
            batch.draw(pixel, trayX, trayY, trayW, trayH);
            batch.setColor(AMMO_TRAY_BORDER);
            batch.draw(pixel, trayX, trayY, trayW, 1.5f);
            batch.draw(pixel, trayX, trayY + trayH - 1.5f, trayW, 1.5f);
            batch.draw(pixel, trayX, trayY, 1.5f, trayH);
            batch.draw(pixel, trayX + trayW - 1.5f, trayY, 1.5f, trayH);
            batch.setColor(Color.WHITE);

            if (weapon.isReloading()) {
                float rPad = 6f;
                float rW = trayW - rPad * 2f;
                float rH = 14f;
                float rY = trayY + (trayH - rH) * 0.5f;
                batch.setColor(0.22f, 0.16f, 0.10f, 0.95f);
                batch.draw(pixel, trayX + rPad, rY, rW, rH);
                batch.setColor(0.96f, 0.74f, 0.20f, 1f);
                batch.draw(pixel, trayX + rPad + 2f, rY + 2f,
                        (rW - 4f) * weapon.getReloadProgress(), rH - 4f);
                batch.setColor(Color.WHITE);
            } else {
                Texture loadedBulletTex = weapon.isSpecialWeapon() ? assets.getSpecialBulletFullTex()
                        : assets.getBulletFullTex();
                float bulletSpacing = weapon.isSpecialWeapon() ? 22f : 17.5f;
                float bulletWidth = weapon.isSpecialWeapon() ? 15f : 12f;
                float bulletHeight = 26f;
                float magW = Math.max(0, weapon.getMaxAmmo() - 1) * bulletSpacing + bulletWidth;
                float bulletsStartX = trayX + (trayW - magW) * 0.5f;
                float bulletsY = trayY + (trayH - bulletHeight) * 0.5f;
                for (int i = 0; i < weapon.getMaxAmmo(); i++) {
                    Texture bTex = i < weapon.getCurrentAmmo() ? loadedBulletTex : assets.getBulletEmptyTex();
                    batch.draw(bTex, bulletsStartX + i * bulletSpacing, bulletsY, bulletWidth, bulletHeight);
                }
            }
        } else {
            small.setColor(0.76f, 0.80f, 0.88f, 1f);
            String controlsLegend = "[LMB] Shoot | [R/RMB] Reload | [ESC] Pause | [M] Mute | [F3] Debug";
            float legSX = small.getData().scaleX;
            float legSY = small.getData().scaleY;
            layout.setText(small, controlsLegend);
            if (layout.width > 820f && layout.width > 0f) {
                float fit = 820f / layout.width;
                small.getData().setScale(legSX * fit, legSY * fit);
            }
            small.draw(batch, controlsLegend, 20f, 30f);
            small.getData().setScale(legSX, legSY);

            Texture loadedBulletTex = weapon.isSpecialWeapon() ? assets.getSpecialBulletFullTex()
                    : assets.getBulletFullTex();
            float bulletSpacing = weapon.isSpecialWeapon() ? 18f : 15f;
            float bulletWidth = weapon.isSpecialWeapon() ? 15f : 12f;
            float magazinePixelWidth = Math.max(0, weapon.getMaxAmmo() - 1) * bulletSpacing + bulletWidth;
            float bulletsStartX = (GameConfig.WORLD_WIDTH - 134f) - magazinePixelWidth;
            if (assets.getAmmoBoxTex() != null) {
                Texture ammoBoxTex = assets.getAmmoBoxTex();
                float ammoH = 30f;
                float ammoW = ammoH * ((float) ammoBoxTex.getWidth() / Math.max(1f, ammoBoxTex.getHeight()));
                batch.setColor(Color.WHITE);
                batch.draw(ammoBoxTex, bulletsStartX - ammoW - 10f, 9f, ammoW, ammoH);
            }
            for (int i = 0; i < weapon.getMaxAmmo(); i++) {
                Texture bTex = i < weapon.getCurrentAmmo() ? loadedBulletTex : assets.getBulletEmptyTex();
                batch.draw(bTex, bulletsStartX + i * bulletSpacing, 10f, bulletWidth, 28f);
            }

            if (weapon.isReloading()) {
                float barX = GameConfig.WORLD_WIDTH - 118f;
                float barY = 13f;
                float barW = 98f;
                float barH = 20f;
                batch.setColor(0.20f, 0.16f, 0.08f, 0.95f);
                batch.draw(pixel, barX, barY, barW, barH);
                batch.setColor(0.98f, 0.76f, 0.18f, 1f);
                batch.draw(pixel, barX + 2f, barY + 2f, (barW - 4f) * weapon.getReloadProgress(), barH - 4f);
                batch.setColor(Color.WHITE);

                String reloadTxt = String.format(Locale.US, "%.1fs", weapon.getReloadTimeRemaining());
                small.setColor(Color.WHITE);
                layout.setText(small, reloadTxt);
                small.draw(batch, reloadTxt, barX + (barW - layout.width) * 0.5f, barY + 15f);
            } else {
                String ammoTxt = weapon.getCurrentAmmo() + " / " + weapon.getMaxAmmo();
                body.setColor(weapon.getCurrentAmmo() <= 3 ? AMMO_LOW_COLOR : AMMO_NORMAL_COLOR);
                body.draw(batch, ammoTxt, GameConfig.WORLD_WIDTH - 110f, 33f);
            }
        }

        if (toastTimer > 0f && toastMessage != null && !toastMessage.isEmpty()) {
            float tAlpha = Math.min(1f, toastTimer * 2f);
            layout.setText(body, toastMessage);
            float tx = (GameConfig.WORLD_WIDTH - layout.width) * 0.5f;
            body.setColor(0.04f, 0.035f, 0.035f, 0.86f * tAlpha);
            body.draw(batch, toastMessage, tx + 2f, 120f);
            body.setColor(1f, 0.88f, 0.35f, tAlpha);
            body.draw(batch, toastMessage, tx, 122f);
            body.setColor(Color.WHITE);
        }

        if (showCrosshair) {
            if (muzzleFlashTimer > 0f && assets.getGoldRingTex() != null) {
                float mfRatio = muzzleFlashTimer / 0.08f;
                float mfSize = 54f + (1f - mfRatio) * 28f;
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
                if (weapon.isSpecialWeapon()) {
                    batch.setColor(1f, 0.84f, 0.22f, 0.75f * mfRatio);
                } else {
                    batch.setColor(1f, 0.95f, 0.78f, 0.55f * mfRatio);
                }
                batch.draw(assets.getGoldRingTex(), mouseWorldX - mfSize * 0.5f, mouseWorldY - mfSize * 0.5f, mfSize,
                        mfSize);
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
                batch.setColor(Color.WHITE);
            }

            float recoilBoost = muzzleFlashTimer > 0f ? 12f : 0f;
            float size = CROSSHAIR_BASE_SIZE + recoilBoost;
            if (weapon.isReloading()) {
                batch.setColor(1f, 0.78f, 0.2f, 0.85f);
            } else if (weapon.isSpecialWeapon()) {
                batch.setColor(1f, 0.90f, 0.30f, 1f);
            } else {
                batch.setColor(Color.WHITE);
            }
            drawCrosshairSprite(batch, assets.getCrosshairTex(), mouseWorldX, mouseWorldY, size, crosshairSpinAngle);
            batch.setColor(Color.WHITE);

            if (hitmarkerTimer > 0f) {
                float hmAlpha = hitmarkerTimer / HITMARKER_DURATION;
                float hmLen = 28f + (1f - hmAlpha) * 10f;
                float hmThick = 3f;
                batch.setColor(1f, 0.86f, 0.25f, hmAlpha);
                batch.draw(pixel, mouseWorldX - hmLen * 0.5f, mouseWorldY - hmThick * 0.5f,
                        hmLen * 0.5f, hmThick * 0.5f, hmLen, hmThick, 1f, 1f, 45f,
                        0, 0, pixel.getWidth(), pixel.getHeight(), false, false);
                batch.draw(pixel, mouseWorldX - hmLen * 0.5f, mouseWorldY - hmThick * 0.5f,
                        hmLen * 0.5f, hmThick * 0.5f, hmLen, hmThick, 1f, 1f, -45f,
                        0, 0, pixel.getWidth(), pixel.getHeight(), false, false);
                batch.setColor(Color.WHITE);
            }

            if (weapon.isReloading()) {
                float rBarW = 58f;
                float rBarH = 7f;
                float rBarX = mouseWorldX - rBarW * 0.5f;
                float rBarY = mouseWorldY - 48f;
                batch.setColor(0.05f, 0.05f, 0.08f, 0.85f);
                batch.draw(pixel, rBarX - 1f, rBarY - 1f, rBarW + 2f, rBarH + 2f);
                batch.setColor(1f, 0.78f, 0.18f, 1f);
                batch.draw(pixel, rBarX, rBarY, rBarW * weapon.getReloadProgress(), rBarH);
                batch.setColor(Color.WHITE);
            }
        }

        body.setColor(Color.WHITE);
        small.setColor(Color.WHITE);
    }

    private void drawCrosshairSprite(SpriteBatch batch, Texture tex, float cx, float cy, float size, float rotation) {
        batch.draw(tex,
                cx - size * 0.5f, cy - size * 0.5f,
                size * 0.5f, size * 0.5f,
                size, size,
                1f, 1f,
                rotation,
                0, 0, tex.getWidth(), tex.getHeight(),
                false, false);
    }

    private void drawPaperLabel(SpriteBatch batch, AssetLoader assets, BitmapFont font,
                                String text, float x, float y, float width, float height) {
        Texture paper = assets.getHudLabelPaper();
        float origScaleX = font.getData().scaleX;
        float origScaleY = font.getData().scaleY;
        float baseRel = 0.94f;
        font.getData().setScale(origScaleX * baseRel, origScaleY * baseRel);
        float maxW = Math.max(80f, width - 36f);
        layout.setText(font, text);
        if (layout.width > maxW && layout.width > 0f) {
            float fit = maxW / layout.width;
            font.getData().setScale(origScaleX * baseRel * fit, origScaleY * baseRel * fit);
            layout.setText(font, text);
        }

        if (paper != null && skinStyle == HudSkinFactory.Style.KLIWON) {
            batch.setColor(0f, 0f, 0f, 0.36f);
            batch.draw(paper, x + 3f, y - 3f, width, height);
            batch.setColor(Color.WHITE);
            batch.draw(paper, x, y, width, height);
            font.setColor(PAPER_INK_COLOR);
            font.draw(batch, text, x + (width - layout.width) * 0.5f, y + (height + layout.height) * 0.5f + 1f);
        } else {
            font.setColor(KliwonTheme.TEXT);
            font.draw(batch, text, x + 12f, y + 42f);
        }

        font.getData().setScale(origScaleX, origScaleY);
        font.setColor(Color.WHITE);
    }

    private void drawFittedTypewriter(SpriteBatch batch, BitmapFont font, String text,
                                      float centerX, float topY, float maxW, float relScale, Color color) {
        float origSX = font.getData().scaleX;
        float origSY = font.getData().scaleY;
        font.getData().setScale(origSX * relScale, origSY * relScale);
        layout.setText(font, text);
        if (layout.width > maxW && layout.width > 0f) {
            float fit = maxW / layout.width;
            font.getData().setScale(origSX * relScale * fit, origSY * relScale * fit);
            layout.setText(font, text);
        }
        font.setColor(color);
        font.draw(batch, text, centerX - layout.width * 0.5f, topY);
        font.setColor(Color.WHITE);
        font.getData().setScale(origSX, origSY);
    }
}