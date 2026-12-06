package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.GameManager;
import com.groupd.frontend.entity.enemy.ButoIjoBoss;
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

    private static final Color HP_HIGH_COLOR = new Color(0.22f, 0.82f, 0.38f, 1f);
    private static final Color HP_MID_COLOR = new Color(0.95f, 0.68f, 0.15f, 1f);
    private static final Color HP_LOW_COLOR = new Color(0.92f, 0.18f, 0.20f, 1f);
    private static final Color BOSS_URGENT_TEXT = new Color(1f, 0.35f, 0.25f, 1f);
    private static final Color BOSS_NORMAL_TEXT = new Color(0.76f, 0.98f, 0.72f, 1f);
    private static final Color AMMO_LOW_COLOR = new Color(1f, 0.45f, 0.25f, 1f);
    private static final Color AMMO_NORMAL_COLOR = new Color(1f, 0.88f, 0.45f, 1f);
    private static final Color COMBO_GOLD_COLOR = new Color(1f, 0.84f, 0.28f, 1f);
    private static final Color COMBO_HOT_COLOR = new Color(1f, 0.40f, 0.22f, 1f);

    private final GlyphLayout layout;
    private float damageFlashTimer;
    private float muzzleFlashTimer;
    private float hitmarkerTimer;
    private float crosshairSpinAngle;
    private float toastTimer;
    private String toastMessage;

    public HudRenderer() {
        this.layout = new GlyphLayout();
        this.damageFlashTimer = 0f;
        this.muzzleFlashTimer = 0f;
        this.hitmarkerTimer = 0f;
        this.crosshairSpinAngle = 0f;
        this.toastTimer = 0f;
        this.toastMessage = "";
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
            showToast("POWER WEAPON DROPPED! SHOOT IT!", 1.8f);
        } else if (event == GameEvent.WEAPON_PICKUP_COLLECTED) {
            showToast("SACRED REVOLVER ACTIVE! (8 ROUNDS | 2 DMG | 5.0s)", 2.2f);
        } else if (event == GameEvent.WEAPON_EXPIRED) {
            showToast("RETURNED TO ORIGINAL WEAPON", 1.5f);
        } else if (event == GameEvent.BOSS_PHASE_CHANGED && payload instanceof ButoIjoBoss) {
            ButoIjoBoss boss = (ButoIjoBoss) payload;
            showToast(String.format(Locale.US, "BUTO IJO ENRAGED! PHASE %d/3 (%.1fs STRIKE)",
                    boss.getCurrentPhase(), boss.getMaxHitTimer()), 2.6f);
        } else if (event == GameEvent.BOSS_STAGGERED) {
            showToast("BUTO IJO STAGGERED! (+3.0s & +" + GameConfig.BOSS_STAGGER_BONUS_SCORE + " PTS)", 2.2f);
        } else if (event == GameEvent.TACTICAL_PICKUP_DROPPED) {
            showToast("SACRED RELIC DROPPED! SHOOT IT!", 1.8f);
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
    }

    public void showToast(String message, float duration) {
        this.toastMessage = message;
        this.toastTimer = duration;
    }

    public void update(float delta) {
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
            ButoIjoBoss activeBoss,
            int stageNumber,
            String stageTitle,
            int remainingEnemies,
            float mouseWorldX,
            float mouseWorldY,
            boolean showCrosshair) {
        render(batch, player, activeBoss, stageNumber, stageTitle, remainingEnemies,
                0, 1.0f, mouseWorldX, mouseWorldY, showCrosshair);
    }

    public void render(
            SpriteBatch batch,
            Player player,
            ButoIjoBoss activeBoss,
            int stageNumber,
            String stageTitle,
            int remainingEnemies,
            int comboStreak,
            float comboMultiplier,
            float mouseWorldX,
            float mouseWorldY,
            boolean showCrosshair) {
        render(batch, player, activeBoss, stageNumber, stageTitle, remainingEnemies,
                comboStreak, comboMultiplier, 0f, mouseWorldX, mouseWorldY, showCrosshair);
    }

    public void render(
            SpriteBatch batch,
            Player player,
            ButoIjoBoss activeBoss,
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

        batch.setColor(0.04f, 0.05f, 0.09f, 0.85f);
        batch.draw(pixel, 0f, 664f, GameConfig.WORLD_WIDTH, 56f);
        batch.setColor(0.32f, 0.36f, 0.48f, 0.7f);
        batch.draw(pixel, 0f, 663f, GameConfig.WORLD_WIDTH, 2f);
        batch.setColor(Color.WHITE);

        String displayTitle = (stageTitle != null && !stageTitle.isEmpty())
                ? stageTitle
                : ("STAGE " + stageNumber);
        body.setColor(0.95f, 0.86f, 0.55f, 1f);
        layout.setText(body, displayTitle);
        float titleRightX = 20f + layout.width;
        body.draw(batch, displayTitle, 20f, 703f);

        float hpBarW = 210f;
        float hpBarH = 22f;
        float hpBarX = GameConfig.WORLD_WIDTH - hpBarW - 24f;
        float hpBarY = 681f;

        String centerInfo = "GHOSTS: " + remainingEnemies + "  |  SCORE: "
                + GameManager.getInstance().getScore();
        if (comboStreak >= 2) {
            centerInfo += String.format(Locale.US, "  |  %d HIT (%.1fx)", comboStreak, comboMultiplier);
        }
        if (comboMultiplier >= 2.0f) {
            body.setColor(COMBO_HOT_COLOR);
        } else if (comboMultiplier > 1.0f) {
            body.setColor(COMBO_GOLD_COLOR);
        } else {
            body.setColor(0.92f, 0.96f, 1f, 1f);
        }
        float centerAreaLeft = titleRightX + 18f;
        float centerAreaRight = hpBarX - 48f;
        float availableCenterW = Math.max(120f, centerAreaRight - centerAreaLeft);
        layout.setText(body, centerInfo);
        float origScaleX = body.getData().scaleX;
        float origScaleY = body.getData().scaleY;
        if (layout.width > availableCenterW) {
            float scaleFactor = availableCenterW / layout.width;
            body.getData().setScale(origScaleX * scaleFactor, origScaleY * scaleFactor);
            layout.setText(body, centerInfo);
        }
        body.draw(batch, centerInfo, centerAreaLeft + (availableCenterW - layout.width) * 0.5f, 703f);
        body.getData().setScale(origScaleX, origScaleY);

        batch.draw(assets.getHeartTex(), hpBarX - 36f, hpBarY - 3f, 28f, 28f);

        batch.setColor(0.18f, 0.07f, 0.09f, 0.95f);
        batch.draw(pixel, hpBarX, hpBarY, hpBarW, hpBarH);

        float hpRatio = player.getHpRatio();
        Color hpColor = hpRatio > 0.5f ? HP_HIGH_COLOR : (hpRatio > 0.25f ? HP_MID_COLOR : HP_LOW_COLOR);
        batch.setColor(hpColor);
        batch.draw(pixel, hpBarX + 2f, hpBarY + 2f, (hpBarW - 4f) * hpRatio, hpBarH - 4f);
        batch.setColor(Color.WHITE);

        String hpText = "HP " + player.getCurrentHp() + " / " + player.getMaxHp();
        small.setColor(Color.WHITE);
        layout.setText(small, hpText);
        small.draw(batch, hpText, hpBarX + (hpBarW - layout.width) * 0.5f, hpBarY + 17f);

        boolean hasBoss = activeBoss != null && !activeBoss.isDead();
        if (hasBoss) {
            float bossPanelW = 580f;
            float bossPanelH = 56f;
            float bossPanelX = (GameConfig.WORLD_WIDTH - bossPanelW) * 0.5f;
            float bossPanelY = 602f;

            batch.setColor(0.05f, 0.11f, 0.07f, 0.88f);
            batch.draw(pixel, bossPanelX, bossPanelY, bossPanelW, bossPanelH);
            batch.setColor(0.28f, 0.84f, 0.38f, 0.85f);
            batch.draw(pixel, bossPanelX, bossPanelY, bossPanelW, 2f);
            batch.draw(pixel, bossPanelX, bossPanelY + bossPanelH - 2f, bossPanelW, 2f);
            batch.draw(pixel, bossPanelX, bossPanelY, 2f, bossPanelH);
            batch.draw(pixel, bossPanelX + bossPanelW - 2f, bossPanelY, 2f, bossPanelH);
            batch.setColor(Color.WHITE);

            String bossHeader = String.format(
                    Locale.US,
                    "BUTO IJO   |   PHASE %d / %d   |   PHASE HP: %d / %d   |   STRIKE IN %.1fs",
                    activeBoss.getCurrentPhase(),
                    activeBoss.getTotalPhases(),
                    activeBoss.getCurrentPhaseHp(),
                    activeBoss.getPhaseMaxHp(),
                    activeBoss.getCurrentHitTimer());
            small.setColor(activeBoss.getCurrentHitTimer() <= 2.5f ? BOSS_URGENT_TEXT : BOSS_NORMAL_TEXT);
            layout.setText(small, bossHeader);
            small.draw(batch, bossHeader, bossPanelX + (bossPanelW - layout.width) * 0.5f, bossPanelY + 49f);

            float gap = 8f;
            float segTotalW = bossPanelW - 28f;
            float segW = (segTotalW - gap * 2f) / 3f;
            float segH = 16f;
            float segStartX = bossPanelX + 14f;
            float segY = bossPanelY + 10f;

            for (int phaseIdx = 1; phaseIdx <= activeBoss.getTotalPhases(); phaseIdx++) {
                float sx = segStartX + (phaseIdx - 1) * (segW + gap);
                batch.setColor(0.12f, 0.14f, 0.14f, 0.95f);
                batch.draw(pixel, sx, segY, segW, segH);

                float fillRatio;
                if (phaseIdx < activeBoss.getCurrentPhase()) {
                    fillRatio = 0f;
                } else if (phaseIdx == activeBoss.getCurrentPhase()) {
                    fillRatio = (float) activeBoss.getCurrentPhaseHp() / (float) activeBoss.getPhaseMaxHp();
                } else {
                    fillRatio = 1f;
                }

                if (fillRatio > 0f) {
                    if (phaseIdx == 1) {
                        batch.setColor(0.20f, 0.82f, 0.36f, 1f);
                    } else if (phaseIdx == 2) {
                        batch.setColor(0.96f, 0.60f, 0.16f, 1f);
                    } else {
                        batch.setColor(0.92f, 0.20f, 0.22f, 1f);
                    }
                    batch.draw(pixel, sx + 2f, segY + 2f, (segW - 4f) * fillRatio, segH - 4f);
                }
            }
            batch.setColor(Color.WHITE);

            if (activeBoss.isChargingStrike()) {
                String staggerHint = String.format(
                        Locale.US,
                        "STRIKE CHARGING! SHOOT FAST TO STAGGER (%d/%d)",
                        activeBoss.getChargeInterruptHits(),
                        activeBoss.getChargeInterruptRequired());
                small.setColor(1.0f, 0.86f, 0.24f, 1f);
                layout.setText(small, staggerHint);
                small.draw(batch, staggerHint, bossPanelX + (bossPanelW - layout.width) * 0.5f, bossPanelY - 8f);
            }
        }

        float buffBarY = hasBoss ? (activeBoss.isChargingStrike() ? 544f : 566f) : 626f;
        if (player.isSpecialWeaponActive()) {
            float pBarW = 360f;
            float pBarH = 26f;
            float pBarX = (GameConfig.WORLD_WIDTH - pBarW) * 0.5f;

            batch.setColor(0.14f, 0.05f, 0.22f, 0.90f);
            batch.draw(pixel, pBarX, buffBarY, pBarW, pBarH);
            batch.setColor(1.0f, 0.78f, 0.18f, 0.95f);
            batch.draw(pixel, pBarX + 2f, buffBarY + 2f,
                    (pBarW - 4f) * player.getSpecialWeaponTimeProgress(), pBarH - 4f);
            batch.setColor(Color.WHITE);

            String specialTxt = String.format(
                    Locale.US,
                    "%s (2 DMG)  %.1fs",
                    player.getWeapon().getWeaponName().toUpperCase(Locale.US),
                    player.getSpecialWeaponTimeRemaining());
            small.setColor(Color.WHITE);
            layout.setText(small, specialTxt);
            small.draw(batch, specialTxt, pBarX + (pBarW - layout.width) * 0.5f, buffBarY + 19f);
            buffBarY -= 32f;
        }

        if (spiritBellRemaining > 0f) {
            float bBarW = 320f;
            float bBarH = 24f;
            float bBarX = (GameConfig.WORLD_WIDTH - bBarW) * 0.5f;
            float bellRatio = Math.max(0f, Math.min(1f, spiritBellRemaining / GameConfig.SPIRIT_BELL_DURATION));
            batch.setColor(0.05f, 0.14f, 0.22f, 0.90f);
            batch.draw(pixel, bBarX, buffBarY, bBarW, bBarH);
            batch.setColor(0.28f, 0.86f, 1.0f, 0.92f);
            batch.draw(pixel, bBarX + 2f, buffBarY + 2f, (bBarW - 4f) * bellRatio, bBarH - 4f);
            batch.setColor(Color.WHITE);

            String bellTxt = String.format(Locale.US, "SPIRIT BELL: TIME SLOW  %.1fs", spiritBellRemaining);
            small.setColor(Color.WHITE);
            layout.setText(small, bellTxt);
            small.draw(batch, bellTxt, bBarX + (bBarW - layout.width) * 0.5f, buffBarY + 18f);
        }

        batch.setColor(0.04f, 0.05f, 0.09f, 0.88f);
        batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, 48f);
        batch.setColor(0.32f, 0.36f, 0.48f, 0.7f);
        batch.draw(pixel, 0f, 47f, GameConfig.WORLD_WIDTH, 2f);
        batch.setColor(Color.WHITE);

        small.setColor(0.76f, 0.80f, 0.88f, 1f);
        String controlsLegend = String.format(
                Locale.US,
                "[LMB] Shoot  |  [RMB/R] Reload (%.1fs)  |  [ESC] Pause  |  [M] Mute  |  [F3] Debug",
                GameConfig.WEAPON_RELOAD_COOLDOWN);
        small.draw(batch, controlsLegend, 20f, 30f);

        Weapon weapon = player.getWeapon();
        Texture loadedBulletTex = weapon.isSpecialWeapon() ? assets.getSpecialBulletFullTex()
                : assets.getBulletFullTex();
        float bulletSpacing = weapon.isSpecialWeapon() ? 18f : 15f;
        float bulletWidth = weapon.isSpecialWeapon() ? 15f : 12f;
        float magazinePixelWidth = Math.max(0, weapon.getMaxAmmo() - 1) * bulletSpacing + bulletWidth;
        float bulletsStartX = (GameConfig.WORLD_WIDTH - 134f) - magazinePixelWidth;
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

        if (toastTimer > 0f && toastMessage != null && !toastMessage.isEmpty()) {
            body.setColor(1f, 0.88f, 0.35f, Math.min(1f, toastTimer * 2f));
            layout.setText(body, toastMessage);
            body.draw(batch, toastMessage, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 92f);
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
    }}

    

    

    
    
            
    
        
    
    
        
    

    
    
    
        
    
    
        
    
    
        
    

    

    

    