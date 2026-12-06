package com.groupd.frontend.teavm;

import com.github.xpenatan.gdx.backends.teavm.config.AssetFileHandle;
import com.github.xpenatan.gdx.backends.teavm.config.TeaBuildConfiguration;
import com.github.xpenatan.gdx.backends.teavm.config.TeaBuilder;
import org.teavm.vm.TeaVMOptimizationLevel;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Builds the HTML5/WebGL JavaScript distribution of KLIWON into
 * {@code teavm/build/dist/webapp/} ready for itch.io upload.
 */
public class TeaVMBuilder {
    public static void main(String[] args) throws IOException {
        TeaBuildConfiguration teaBuildConfiguration = new TeaBuildConfiguration();
        teaBuildConfiguration.assetsPath.add(new AssetFileHandle("../assets"));
        teaBuildConfiguration.webappPath = new File("build/dist").getCanonicalPath();
        teaBuildConfiguration.htmlTitle = "KLIWON - Indonesian Folklore Exorcist Shooter";
        teaBuildConfiguration.htmlWidth = 1280;
        teaBuildConfiguration.htmlHeight = 720;

        TeaBuilder.config(teaBuildConfiguration);
        org.teavm.tooling.TeaVMTool tool = new org.teavm.tooling.TeaVMTool();
        tool.setMainClass(TeaVMLauncher.class.getName());
        tool.setObfuscated(true);
        tool.setOptimizationLevel(TeaVMOptimizationLevel.SIMPLE);
        TeaBuilder.build(tool);

        patchIndexHtmlForItch(new File(teaBuildConfiguration.webappPath, "webapp/index.html"));
    }

    /**
     * Enhances generated index.html for seamless itch.io browser play:
     * - Dark horror background matching KLIWON's palette (#0e0d0c)
     * - Disables browser right-click context menu on canvas so [RMB] Reload works cleanly
     * - Focuses window/canvas on pointer interaction so keyboard controls work inside iframes
     */
    private static void patchIndexHtmlForItch(File indexFile) throws IOException {
        if (!indexFile.exists()) {
            return;
        }
        String html = new String(Files.readAllBytes(indexFile.toPath()), StandardCharsets.UTF_8);
        String itchSnippet =
                "<style>\n"
                + "html, body { margin: 0; padding: 0; width: 100%; height: 100%; overflow: hidden; background: #0e0d0c; }\n"
                + "canvas { display: block; outline: none; user-select: none; -webkit-user-select: none; }\n"
                + "</style>\n"
                + "<script>\n"
                + "window.addEventListener('contextmenu', function(e) { e.preventDefault(); }, false);\n"
                + "window.addEventListener('pointerdown', function() { window.focus(); }, false);\n"
                + "window.addEventListener('keydown', function(e) {\n"
                + "  if (e.code === 'Space' || e.code === 'ArrowUp' || e.code === 'ArrowDown' || e.code === 'ArrowLeft' || e.code === 'ArrowRight') {\n"
                + "    var tag = document.activeElement ? document.activeElement.tagName : '';\n"
                + "    if (tag !== 'INPUT' && tag !== 'TEXTAREA') { e.preventDefault(); }\n"
                + "  }\n"
                + "}, { passive: false });\n"
                + "</script>\n";

        if (!html.contains("window.addEventListener('contextmenu'")) {
            if (html.contains("</head>")) {
                html = html.replace("</head>", itchSnippet + "</head>");
            } else {
                html = itchSnippet + html;
            }
            Files.write(indexFile.toPath(), html.getBytes(StandardCharsets.UTF_8));
        }
    }
}
