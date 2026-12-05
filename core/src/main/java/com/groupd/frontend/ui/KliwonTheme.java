package com.groupd.frontend.ui;

import com.badlogic.gdx.graphics.Color;

public final class KliwonTheme {

    private KliwonTheme() {
    }

    public static final Color BACKGROUND =
        new Color(0.025f, 0.024f, 0.032f, 1f);

    public static final Color PAPER =
        new Color(0.80f, 0.75f, 0.65f, 1f);

    public static final Color INK =
        new Color(0.20f, 0.16f, 0.18f, 1f);

    public static final Color TEXT =
        new Color(0.95f, 0.89f, 0.80f, 1f);

    public static final Color ACCENT =
        new Color(0.77f, 0.16f, 0.20f, 1f);

    public static final Color PANEL =
        new Color(0.12f, 0.10f, 0.13f, 0.93f);

    public static final Color BORDER =
        new Color(0.51f, 0.29f, 0.26f, 0.95f);

    public static final Color SHADOW =
        new Color(0.02f, 0.02f, 0.03f, 0.82f);

    public static final Color HP_HIGH =
        new Color(0.43f, 0.69f, 0.49f, 1f);

    public static final Color HP_MEDIUM =
        new Color(0.91f, 0.62f, 0.25f, 1f);

    public static final Color HP_LOW =
        new Color(0.89f, 0.17f, 0.23f, 1f);

    public static Color hpColor(float ratio) {
        if (ratio > 0.5f) return HP_HIGH;
        if (ratio > 0.25f) return HP_MEDIUM;
        return HP_LOW;
    }
}
