package com.groupd.frontend.entity.enemy.movement;

import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.entity.enemy.Enemy;

/**
 * Escalating horizontal movement strategy for the Stage 4 Final Boss (Buto Ijo).
 * - Phase 1: steady menacing ground patrol.
 * - Phase 2: periodic brief dash surges across GROUND_ZONE.
 * - Phase 3: faster surges plus sudden feint direction flips to keep aim pressure high.
 */
public class BossEnrageMovementStrategy extends HorizontalMovementStrategy {
    private int phase;
    private float dashCooldown;
    private float dashTimeRemaining;
    private float feintCooldown;

    public BossEnrageMovementStrategy(boolean startMovingRight) {
        super(startMovingRight);
        this.phase = 1;
        this.dashCooldown = 2.6f;
        this.dashTimeRemaining = 0f;
        this.feintCooldown = 2.2f;
    }

    public void setPhase(int phase) {
        this.phase = Math.max(1, phase);
        this.dashTimeRemaining = 0f;
        this.dashCooldown = phase >= 3 ? 1.8f : 2.5f;
        this.feintCooldown = 1.9f;
    }

    public boolean isDashing() {
        return dashTimeRemaining > 0f;
    }

    @Override
    public void move(Enemy enemy, float delta, Rectangle zoneBounds) {
        if (delta <= 0f) {
            return;
        }

        float speedScale = 1.0f;
        if (phase >= 2) {
            if (dashTimeRemaining > 0f) {
                dashTimeRemaining = Math.max(0f, dashTimeRemaining - delta);
                speedScale = phase >= 3 ? 1.85f : 1.60f;
            } else {
                dashCooldown -= delta;
                if (dashCooldown <= 0f) {
                    dashTimeRemaining = phase >= 3 ? 0.72f : 0.60f;
                    dashCooldown = phase >= 3 ? 2.1f : 2.9f;
                }
            }
        }

        if (phase >= 3) {
            feintCooldown -= delta;
            if (feintCooldown <= 0f) {
                float margin = enemy.getScaledWidth() * 0.5f + 120f;
                float cx = enemy.getCenterX();
                if (cx > zoneBounds.x + margin && cx < zoneBounds.x + zoneBounds.width - margin) {
                    reverseDirection();
                }
                feintCooldown = 2.35f;
            }
        }

        super.move(enemy, delta * speedScale, zoneBounds);
    }
}
