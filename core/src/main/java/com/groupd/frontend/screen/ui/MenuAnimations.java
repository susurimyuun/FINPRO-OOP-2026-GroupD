package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;

/**
 * Pure-LibGDX zero-allocation menu animation curves for KLIWON's layered
 * analog-horror dossier menu:
 * - Choreographed staggered pop-in (fade + rise + settle scale)
 * - Input-guarded button activation timing
 * - Smooth 1.07x hover scale spring
 * - Gentle continuous frame sway and polaroid float
 */
public final class MenuAnimations {
    public static final float POP_IN_DURATION = 0.55f;
    public static final float BUTTON_READY_OFFSET = 0.58f;
    public static final float SWAY_START_DELAY = 1.1f;
    public static final float FLOAT_START_DELAY = 1.2f;
    public static final float HOVER_SCALE_BOOST = 0.07f;

    private MenuAnimations() {
        // Utility class
    }

    /** Normalized entrance progress in [0, 1] after the given stagger delay. */
    public static float popInProgress(float elapsed, float delay) {
        if (elapsed <= delay) {
            return 0f;
        }
        return MathUtils.clamp((elapsed - delay) / POP_IN_DURATION, 0f, 1f);
    }

    /** Fade-in alpha from 0 -> 1 over POP_IN_DURATION. */
    public static float popInAlpha(float elapsed, float delay) {
        float t = popInProgress(elapsed, delay);
        return Interpolation.fade.apply(t);
    }

    /** Vertical entrance offset transitioning smoothly from -rise -> 0. */
    public static float popInOffsetY(float elapsed, float delay, float rise) {
        float t = popInProgress(elapsed, delay);
        return -rise * (1f - Interpolation.sineOut.apply(t));
    }

    /** Subtle scale settle from 0.94 -> 1.0 (capped gently to avoid rubbery overshoot). */
    public static float popInScale(float elapsed, float delay) {
        float t = popInProgress(elapsed, delay);
        return MathUtils.lerp(0.94f, 1.0f, Interpolation.sineOut.apply(t));
    }

    /** Guards button clicks until the staggered pop-in completes. */
    public static boolean isButtonReady(float elapsed, float delay) {
        return elapsed >= delay + BUTTON_READY_OFFSET;
    }

    /** Returns smooth hover scale multiplier (1.0 -> 1.07). */
    public static float hoverScale(float hoverProgress) {
        return 1f + HOVER_SCALE_BOOST * MathUtils.clamp(hoverProgress, 0f, 1f);
    }

    /**
     * Gentle continuous rotational sway in [-degrees, +degrees] beginning after
     * the initial entrance settles.
     */
    public static float gentleSwayAngle(float elapsed, float degrees, float halfPeriodSeconds) {
        if (elapsed <= SWAY_START_DELAY || halfPeriodSeconds <= 0f) {
            return 0f;
        }
        float t = elapsed - SWAY_START_DELAY;
        float ramp = MathUtils.clamp(t / 0.8f, 0f, 1f);
        return MathUtils.sin(t * MathUtils.PI / halfPeriodSeconds) * degrees * ramp;
    }

    /**
     * Gentle continuous vertical float in [0, distance] beginning after the
     * initial entrance settles.
     */
    public static float gentleFloatOffset(float elapsed, float distance, float halfPeriodSeconds) {
        if (elapsed <= FLOAT_START_DELAY || halfPeriodSeconds <= 0f) {
            return 0f;
        }
        float t = elapsed - FLOAT_START_DELAY;
        float ramp = MathUtils.clamp(t / 0.8f, 0f, 1f);
        float wave = 0.5f - 0.5f * MathUtils.cos(t * MathUtils.PI / halfPeriodSeconds);
        return wave * distance * ramp;
    }
}
