package com.groupd.frontend.teavm;

import com.github.xpenatan.gdx.backends.teavm.TeaApplication;
import com.github.xpenatan.gdx.backends.teavm.TeaApplicationConfiguration;
import com.groupd.frontend.Main;

/**
 * HTML5/WebGL entry point for KLIWON compiled via TeaVM.
 * Uses responsive viewport sizing (0 x 0 with zero padding fills the itch.io
 * iframe / fullscreen cleanly) while KLIWON's FitViewport(1280, 720) preserves
 * exact 16:9 aspect ratio.
 */
public class TeaVMLauncher {
    public static void main(String[] args) {
        TeaApplicationConfiguration config = new TeaApplicationConfiguration("canvas");
        config.width = 0;
        config.height = 0;
        config.padHorizontal = 0;
        config.padVertical = 0;
        config.usePhysicalPixels = true;
        config.showDownloadLogs = false;
        config.antialiasing = true;
        new TeaApplication(new Main(), config);
    }
}
