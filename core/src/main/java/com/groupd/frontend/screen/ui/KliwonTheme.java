package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;

/**
 * Centralized analog-horror dossier & HUD color theme for KLIWON, grounded in
 * the 5-swatch Colorways palette:
 * Red Velvet (#89271F), Bleached Bone Dry (#BBA691), Real Buttercream (#B4926D),
 * Aged Brass Fixture (#6A4A25), and Warm Charcoal Soot (#1A1917).
 * Keeps all palette constants hoisted statically for zero per-frame allocations.
 */
public final class KliwonTheme {
    private KliwonTheme() {
        // Utility class
    }

    // Core 5-swatch Colorways palette
    public static final Color RED_VELVET = new Color(0.537f, 0.153f, 0.122f, 1f);       // #89271F
    public static final Color BLEACHED_BONE = new Color(0.733f, 0.651f, 0.569f, 1f);    // #BBA691
    public static final Color REAL_BUTTERCREAM = new Color(0.706f, 0.573f, 0.427f, 1f); // #B4926D
    public static final Color AGED_BRASS = new Color(0.416f, 0.290f, 0.145f, 1f);       // #6A4A25
    public static final Color CHARCOAL_SOOT = new Color(0.102f, 0.098f, 0.090f, 1f);    // #1A1917

    // Calibrated torn-paper button tints (pre-compensated for label_paper.png base tone)
    public static final Color BTN_RED_VELVET = new Color(0.58f, 0.19f, 0.16f, 0.98f);
    public static final Color BTN_BLEACHED_BONE = new Color(0.87f, 0.83f, 0.79f, 0.96f);
    public static final Color BTN_BUTTERCREAM = new Color(0.84f, 0.73f, 0.60f, 0.98f);
    public static final Color BTN_AGED_BRASS = new Color(0.49f, 0.37f, 0.21f, 0.98f);
    public static final Color BTN_CHARCOAL_SOOT = new Color(0.16f, 0.15f, 0.14f, 0.97f);
    public static final Color BTN_LOCKED = new Color(0.76f, 0.70f, 0.62f, 0.54f);

    // Semantic theme tokens derived strictly from the 5 Colorways
    public static final Color BACKGROUND = new Color(0.055f, 0.052f, 0.048f, 1f);
    public static final Color PAPER = new Color(0.733f, 0.651f, 0.569f, 1f);
    public static final Color INK = new Color(0.102f, 0.098f, 0.090f, 1f);
    public static final Color PLACEHOLDER_INK = new Color(0.416f, 0.290f, 0.145f, 0.78f);
    public static final Color TEXT = new Color(0.90f, 0.84f, 0.76f, 1f);
    public static final Color ACCENT = new Color(0.537f, 0.153f, 0.122f, 1f);
    public static final Color PANEL = new Color(0.102f, 0.098f, 0.090f, 0.92f);
    public static final Color BORDER = new Color(0.416f, 0.290f, 0.145f, 0.90f);
    public static final Color SHADOW = new Color(0.04f, 0.038f, 0.035f, 0.82f);

    public static final Color HP_BG = new Color(0.102f, 0.098f, 0.090f, 0.96f);
    public static final Color HP_DELAYED_DRAIN = new Color(0.706f, 0.573f, 0.427f, 0.88f);
    public static final Color HP_HIGH = new Color(0.706f, 0.573f, 0.427f, 1f);
    public static final Color HP_MEDIUM = new Color(0.416f, 0.290f, 0.145f, 1f);
    public static final Color HP_LOW = new Color(0.537f, 0.153f, 0.122f, 1f);

    public static Color hpColor(float ratio) {
        if (ratio > 0.5f) {
            return HP_HIGH;
        }
        if (ratio > 0.25f) {
            return HP_MEDIUM;
        }
        return HP_LOW;
    }
}
