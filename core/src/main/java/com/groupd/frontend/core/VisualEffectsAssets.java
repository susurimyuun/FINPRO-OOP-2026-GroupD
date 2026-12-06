package com.groupd.frontend.core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;

/**
 * Pure-LibGDX procedural visual assets:
 * 1) Custom GLSL white hit-flash ShaderProgram for crisp arcade damage flashes
 * 2) Custom GLSL all-black pixel-dissolve disintegration ShaderProgram for enemy deaths
 * 3) Procedural high-contrast tight-beam night flashlight vignette (512x512)
 * 4) Seamless repeating horizontal mist strip (256x64) for the horizon line
 */
public class VisualEffectsAssets implements Disposable {
    private static final String VERT_SHADER =
        "attribute vec4 a_position;\n" +
        "attribute vec4 a_color;\n" +
        "attribute vec2 a_texCoord0;\n" +
        "uniform mat4 u_projTrans;\n" +
        "varying vec4 v_color;\n" +
        "varying vec2 v_texCoords;\n" +
        "void main() {\n" +
        "    v_color = a_color;\n" +
        "    v_color.a = v_color.a * (255.0 / 254.0);\n" +
        "    v_texCoords = a_texCoord0;\n" +
        "    gl_Position = u_projTrans * a_position;\n" +
        "}";

    private static final String FRAG_FLASH_SHADER =
        "#ifdef GL_ES\n" +
        "precision mediump float;\n" +
        "#endif\n" +
        "varying vec4 v_color;\n" +
        "varying vec2 v_texCoords;\n" +
        "uniform sampler2D u_texture;\n" +
        "uniform float u_flash;\n" +
        "void main() {\n" +
        "    vec4 tex = texture2D(u_texture, v_texCoords) * v_color;\n" +
        "    tex.rgb = mix(tex.rgb, vec3(1.0), clamp(u_flash, 0.0, 1.0));\n" +
        "    gl_FragColor = tex;\n" +
        "}";

    private static final String FRAG_DISINTEGRATE_SHADER =
        "#ifdef GL_ES\n" +
        "precision mediump float;\n" +
        "#endif\n" +
        "varying vec4 v_color;\n" +
        "varying vec2 v_texCoords;\n" +
        "uniform sampler2D u_texture;\n" +
        "uniform float u_progress;\n" +
        "uniform float u_seed;\n" +
        "float hash(vec2 p) {\n" +
        "    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);\n" +
        "}\n" +
        "void main() {\n" +
        "    float alpha = texture2D(u_texture, v_texCoords).a * v_color.a;\n" +
        "    if (alpha < 0.01) discard;\n" +
        "    vec2 cell = floor(v_texCoords * 36.0);\n" +
        "    float n = hash(cell + vec2(u_seed, u_seed * 1.7));\n" +
        "    float threshold = n * 0.72 + (1.0 - v_texCoords.y) * 0.28;\n" +
        "    if (threshold < clamp(u_progress, 0.0, 1.0) * 1.14) discard;\n" +
        "    gl_FragColor = vec4(0.0, 0.0, 0.0, alpha);\n" +
        "}";

    private final ShaderProgram hitFlashShader;
    private final ShaderProgram disintegrateShader;
    private final Texture flashlightOverlay;
    private final Texture horizonMist;

    public VisualEffectsAssets() {
        ShaderProgram.pedantic = false;
        this.hitFlashShader = new ShaderProgram(VERT_SHADER, FRAG_FLASH_SHADER);
        if (!hitFlashShader.isCompiled()) {
            Gdx.app.error("VisualEffectsAssets", "Hit-flash shader compile failed:\n" + hitFlashShader.getLog());
        }
        this.disintegrateShader = new ShaderProgram(VERT_SHADER, FRAG_DISINTEGRATE_SHADER);
        if (!disintegrateShader.isCompiled()) {
            Gdx.app.error("VisualEffectsAssets", "Disintegrate shader compile failed:\n" + disintegrateShader.getLog());
        }
        this.flashlightOverlay = buildFlashlightTexture(512);
        this.horizonMist = buildHorizonMistTexture(256, 64);
    }

    public ShaderProgram getHitFlashShader() {
        return hitFlashShader.isCompiled() ? hitFlashShader : null;
    }

    public ShaderProgram getDisintegrateShader() {
        return disintegrateShader.isCompiled() ? disintegrateShader : null;
    }

    public Texture getFlashlightOverlay() {
        return flashlightOverlay;
    }

    public Texture getHorizonMist() {
        return horizonMist;
    }

    /**
     * Generates a high-contrast tight-beam radial flashlight vignette.
     * Drawn at 2.15x WORLD_WIDTH (half-radius 1376px):
     * - Clear bright hotspot: r <= ~120px (dist <= 0.088)
     * - Smooth realistic penumbra cone: r = 120px .. 325px (dist 0.088 .. 0.236) -> alpha 0.84
     * - Deep midnight surrounds: dist > 0.236 -> alpha deepens smoothly to 0.91
     */
    private Texture buildFlashlightTexture(int size) {
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        float half = size * 0.5f;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float dx = (x - half) / half;
                float dy = (y - half) / half;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);

                float coneT = MathUtils.clamp((dist - 0.088f) / 0.148f, 0f, 1f);
                float smoothCone = coneT * coneT * (3f - 2f * coneT);
                float outerT = MathUtils.clamp((dist - 0.236f) / 0.36f, 0f, 1f);
                float alpha = smoothCone * 0.84f + outerT * 0.07f;
                alpha = MathUtils.clamp(alpha, 0f, 0.91f);

                pixmap.setColor(0.010f, 0.014f, 0.032f, alpha);
                pixmap.drawPixel(x, y);
            }
        }
        Texture tex = new Texture(pixmap);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        return tex;
    }

    private Texture buildHorizonMistTexture(int width, int height) {
        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        float halfH = height * 0.5f;
        for (int y = 0; y < height; y++) {
            float verticalFalloff = 1f - Math.abs((y - halfH) / halfH);
            verticalFalloff = verticalFalloff * verticalFalloff;
            for (int x = 0; x < width; x++) {
                float u = (float) x / width;
                float wave = 0.65f
                    + 0.22f * MathUtils.sin(u * MathUtils.PI2 * 2f)
                    + 0.13f * MathUtils.cos(u * MathUtils.PI2 * 5f + y * 0.08f);
                float alpha = MathUtils.clamp(verticalFalloff * wave * 0.40f, 0f, 0.45f);
                pixmap.setColor(0.74f, 0.86f, 0.92f, alpha);
                pixmap.drawPixel(x, y);
            }
        }
        Texture tex = new Texture(pixmap);
        tex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.ClampToEdge);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        return tex;
    }

    @Override
    public void dispose() {
        if (hitFlashShader != null) {
            hitFlashShader.dispose();
        }
        if (disintegrateShader != null) {
            disintegrateShader.dispose();
        }
        if (flashlightOverlay != null) {
            flashlightOverlay.dispose();
        }
        if (horizonMist != null) {
            horizonMist.dispose();
        }
    }
}
