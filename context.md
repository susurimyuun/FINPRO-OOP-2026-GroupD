# KLIWON (FINPRO-OOP-2026-GroupD) — Complete Polish & Upgrade Context

## Overview
This document tracks **every pure-LibGDX (`com.badlogic.gdx.*`, Java 8)** bug fix, visual/horror overhaul, audio expansion, combat depth addition, UI upgrade, and zero-GC refactoring applied across the **KLIWON** codebase with **zero added Gradle dependencies**.

---

## 1. Visual, Shader & Horror Atmosphere Overhaul
- **Custom GLSL Hit-Flash Shader (`core/VisualEffectsAssets.java`, `entity/enemy/Enemy.java`):**
  - Fixed broken unescaped newlines in GLSL string literals and added LibGDX `SpriteBatch` alpha-packing compensation (`v_color.a = v_color.a * (255.0 / 254.0)`).
  - Smoothly mixes damaged enemy RGB toward pure white (`vec3(1.0)`) via `u_flash` uniform with a safe headless/tint fallback.
- **Custom GLSL All-Black Pixel-Dissolve Enemy Disintegration (`core/VisualEffectsAssets.java`, `screen/vfx/VfxManager.java`, `screen/GameplayScreen.java`):**
  - Simplified `disintegrateShader` to use only `u_progress` and `u_seed`, removing `u_edgeColor`, per-pixel luminance calculation, `charBlend` color mixing, and `smoothstep` ember-edge math.
  - Defeated enemies crumble pixel-by-pixel from the edges and bottom up as a **pure all-black silhouette** (`vec4(0.0, 0.0, 0.0, alpha)`) over `0.46s`, with `batch.setShader(dissolveShader)` bound once around the disintegration loop (flushing per instance) and a matching all-black alpha fallback.
  - Sheds object-pooled **pure-black soot flecks** (`14` initial + `0.045s` interval) via `VfxManager.spawnDisintegration(...)` without additive orange-red ember sparks.
- **High-Contrast Tight-Beam Night Flashlight Vignette (`core/VisualEffectsAssets.java`, `screen/GameplayScreen.java`):**
  - Upgraded to a `512x512` `Pixmap` (`Pixmap.Blending.None`) radial darkness mask centered on the clamped crosshair coordinates.
  - Tightened the clear bright hotspot (`r <= ~120px`, `dist <= 0.088`), smooth realistic penumbra cone (`r = 120..325px` ramping to `0.84` opacity), and deep midnight surrounds (`0.84 -> 0.91` opacity) so sweeping the mouse feels like a real flashlight beam in a haunted courtyard.
- **Grounded, Less Cartoonish Horror Animations (`entity/enemy/Enemy.java`, `HoppingHorizontalStrategy.java`, `WeaponDrop.java`, `TacticalPickup.java`, `MainMenuScreen.java`):**
  - Replaced rubbery `Interpolation.swingOut` spawn stretch and `Interpolation.elasticOut` hit squash-and-stretch with eerie dark fade-in materialization (`0.94 -> 1.0` scale settle) and crisp horizontal micro-recoil shudder on impact.
  - Toned down air/ground bobbing and tilt into slow eerie levitation (`±3px`, `≤1.4°`) and heavy grounded stride (`≤1.4px`, `≤0.9°`), with restrained `1.0 -> 1.06` ominous lean + micro-tremor in the final `0.40s` before strike.
  - Adjusted *Pocong* hopping (`HoppingHorizontalStrategy`) to heavier `14px` hops with grounded pauses between jumps, and calmed relic/menu hover motion for atmospheric weight.
- **Scrolling Horizon Mist, Haunted Photo Arena Backdrop & Per-Stage Color Grading (`assets/sprites/backdrops/gameplay_bg.png`, `core/VisualEffectsAssets.java`, `screen/GameplayScreen.java`):**
  - Integrated the full-frame haunted night courtyard photo backdrop (`gameplay_bg.png`, trilinear-mipmapped with `16px` shake overscan and automatic fallback to `sky.png` + `ground.png`).
  - Seamless `256x64` (`TextureWrap.Repeat`) mist strip scrolling across `GameConfig.HORIZON_Y` to soften the Air/Ground boundary, paired with per-stage `STAGE_SKY_TINTS` / `STAGE_GROUND_TINTS` color grading (Moonlit Blue → Eerie Violet → Blood-Moon Crimson).
- **Hand-Painted High-Res Folklore Ghost Sprites & Aspect-True Entity Scaling (`assets/sprites/enemies/kuntilanak.png`, `kuyang.png`, `pocong.png`, `genderuwo.png`, `config/GameConfig.java`, `core/AssetLoader.java`):**
  - Replaced placeholder pixel sprites for all 4 regular folklore enemies with trimmed, aspect-accurate `512px`-tall hand-painted analog-horror artwork (`kuntilanak.png` `282×512`, `kuyang.png` `294×512` with stray specks cleaned, `pocong.png` `154×512`, `genderuwo.png` `334×512`) loaded via `MipMapLinearLinear`.
  - Rescaled entity dimensions in `GameConfig` to match the true artwork proportions with imposing screen presence while maintaining strict `AIR_ZONE` / `GROUND_ZONE` clamping: *Kuntilanak* `98×178`, *Kuyang* `86×150`, *Pocong* `52×172`, and *Genderuwo* `128×196`.
- **Animated Ritual Loading Screen (`assets/ui/loading/*.png`, `screen/LoadingScreen.java`, `Main.java`):**
  - Added `LoadingScreen` as the initial entry screen (`LoadingScreen` → `MainMenuScreen` → `GameplayScreen`), built from 5 mipmapped analog-horror assets (`loading_bg.png`, `eye_frame.png`, `eyeball.png`, `loading_bar_frame.png`, `loading_bar_fill.png`).
  - Features a cursor-reactive oscillating + breathing eyeball, painted sine-eased `0%..100%` ritual meter (`3.25s` + `0.50s` hold), `Cutive Mono` typewriter status (`"PREPARING THE RITUAL..."`), ominous flavor caption (`"DO NOT ANSWER WHEN THEY CALL YOUR NAME"`), and a smooth `0.55s` fade-to-black handoff into `MainMenuScreen`.
- **Organic Floating Horror HUD, Torn-Paper Overlays, Survival-Horror Item Art & Tactical Bullets (`assets/ui/hud/*.png`, `assets/ui/overlays/*.png`, `assets/sprites/ui/ammo.png`, `assets/sprites/ui/bullet_*.png`, `assets/sprites/items/special_gun.png`, `medkit.png`, `adderal.png`, `core/AssetLoader.java`, `entity/item/WeaponDrop.java`, `TacticalPickup.java`, `screen/ui/UiButton.java`, `HudRenderer.java`, `HudSkinFactory.java`, `StageSelectOverlay.java`, `LeaderboardOverlay.java`, `PauseOverlay.java`, `GameOverOverlay.java`, `VictoryScreen.java`, `MainMenuScreen.java`):**
  - Legacy pixel-art fallback sprites use `TextureFilter.Nearest`; glow rings and crosshair use `Linear`; the unified `poster.fnt` atlas, 8 layered menu PNGs, 5 loading PNGs, 4 trimmed painted ghost sprites, `gameplay_bg.png`, painted HUD/overlay art, the 4 survival-horror ammo/item sprites (`ammo.png`, `adderal.png`, `medkit.png`, `special_gun.png`), and tactical bullet icons use `MipMapLinearLinear` trilinear mipmapping.
  - **Open Floating Gameplay HUD (`HudRenderer`, `HudSkinFactory`):** Removed the opaque full-width top/bottom rectangular bars and harsh red lines in `Style.KLIWON` so the full haunted courtyard photo breathes organically behind floating torn-paper badges (`label_paper.png` with clean un-outlined `Cutive Mono` dark sepia ink for `STAGE 01`, `GHOSTS LEFT: XX`, `SCORE: XXXXXX`), top-bar live combo readout, top-right floating anatomical `heart.png` + painted `hp_fill.png`/`hp_frame.png` + delayed-drain orange trail + `hp/max` typewriter caption below the bar, and natural full-bright stitched-parchment corner patches (`stitched_panel.png`):
    - **Bottom-Left Weapon Panel (`316×94`):** Displays `EXORCIST PISTOL` & controls normally, and switches dynamically when the **Special Gun** is active to display the trimmed `special_gun.png` pistol emblem (`52px` aspect-true with drop shadow) beside `SPECIAL GUN (2x)` and its live remaining timer.
    - **Bottom-Right Ammo Panel (`418×96`):** Features the trimmed `ammo.png` survival-horror ammo-box emblem (`73×66`, rendered at `48px` aspect-true inside the left stitch border with drop shadow, golden highlight while Special Gun is active, and gentle reload bob) beside `AMMO XX/XX` and the recessed dark chamber holding the 15 hollow-outline RE4 bullet icons (or 8 golden special rounds / reload bar). Bottom toasts float cleanly at `y = 122f` above the corner panels.
  - **Survival-Horror Shootable Item Pack (`sprites/items/special_gun.png`, `medkit.png`, `adderal.png`, `WeaponDrop`, `TacticalPickup`, `GameConfig`):**
    - Replaced legacy pixel-art item icons with lossless-trimmed, aspect-ratio-preserving mipmapped artwork (keeping legacy sprites as automatic fallbacks): **Special Gun** (`special_gun.png`, `82×90`, `WEAPON_DROP_SIZE = 76f`), **Medkit** heal pickup (`medkit.png`, `93×68`, `TACTICAL_DROP_SIZE = 78f`), and **Adderall** time-slow pickup (`adderal.png`, `96×73`, `TACTICAL_DROP_SIZE = 78f`).
    - Upgraded `WeaponDrop.render(...)` and `TacticalPickup.render(...)` to preserve each sprite's natural aspect ratio, add drop shadows, and lift floating labels (`SHOOT! SPECIAL GUN (2x)`, `SHOOT! MEDKIT +25 HP`, `SHOOT! ADDERALL SLOW`) cleanly above the glowing pickup ring with zero overlap, paired with matching HUD toasts, floating combat popups, and the `ADDERALL: TIME SLOW` countdown bar.
  - **Naturally Integrated Torn-Paper Menu, Banners & Overlays (`KliwonTheme`, `UiButton`, `GameplayScreen`, `StageSelectOverlay`, `LeaderboardOverlay`, `PauseOverlay`, `GameOverOverlay`, `VictoryScreen`, `MainMenuScreen`):** Unified every menu, overlay, HUD badge, and stage banner around the 5-swatch **Colorways** analog-horror palette (**Red Velvet** `#89271F`, **Bleached Bone Dry** `#BBA691`, **Real Buttercream** `#B4926D`, **Aged Brass Fixture** `#6A4A25`, **Warm Charcoal Soot** `#1A1917`, with zero green and muted velvet red only). Replaced flat geometric bordered boxes with full-opacity ragged `paper_board.png` boards (`StageSelectOverlay`, `LeaderboardOverlay`, `GameOverOverlay`, `VictoryScreen` Top-5 ledger), full-opacity `clipboard.png` (`PauseOverlay` with the redundant `"PAUSED"` heading text removed so the metal clip stays completely unobstructed and all controls sit cleanly below it), centered weathered torn-parchment stage banners (`label_paper.png` at native `820×210` / `840×214` ratio with drop shadow, warm charcoal veil, muted `Red Velvet` / `Charcoal Soot` / `Aged Brass` poster headings, `pow3Out` countdown scale pop, thin brass-ink rule, and typewriter briefings for both `STAGE_INTRO` and `STAGE_CLEAR`), calibrated Colorways `label_paper.png` `UiButton` strips (`64px` torn-edge text clearance, drop shadow & hover lift), vintage ink ledgers, and torn-paper hover tags on `MainMenuScreen`.
  - Upgraded the HUD bullet icons (`bullet_full.png` `64x148` ice-cyan, `bullet_empty.png` `64x148` dimmed slate-cyan, and `special_bullet_full.png` `72x148` sacred gold) to a sleek survival-horror hollow-outline cartridge design (hollow rounded ogive tip, hollow rectangular casing, beveled extractor groove with centered cutout, and flat rim base) while keeping the existing 15-round / 8-round HUD layout and reload mechanics unchanged.
  - Additive blending (`GL_SRC_ALPHA, GL_ONE`) for danger halos, pickup halos, crosshair muzzle glow, ambient wisps, and ember sparks.
- **Layered Analog-Horror Confidential Dossier Main Menu (`assets/ui/menu/*.png`, `assets/fonts/cutive_mono.fnt`, `core/AssetLoader.java`, `screen/MainMenuScreen.java`, `screen/ui/MenuAnimations.java`, `screen/ui/KliwonTheme.java`, `screen/ui/StageSelectOverlay.java`, `screen/ui/LeaderboardOverlay.java`):**
  - Replaced the previous generic night-sky button stack with **8 independent high-resolution trilinear-mipmapped layers** in `assets/ui/menu/` (`bg.png`, `logo.png`, `file.png`, `play.png`, `exit.png`, `portrait.png`, `ghost.png`, `mystery.png`) loaded via `AssetLoader.loadOptionalMipmapTexture(...)`.
  - Integrated Shannisa's choreographed menu presentation via `MenuAnimations` (zero-GC `Interpolation` evaluators) and `KliwonTheme` (centralized horror color palette):
    - **Staggered Pop-In Choreography:** Every layer smoothly fades, rises, and settles (`0.94 -> 1.0` over `0.55s`) in sequence (`logo.png` `0.05s` → `portrait.png` `0.20s` → `file.png` `0.28s` → `ghost.png` `0.42s` → `mystery.png` `0.55s` → `play.png` `0.60s` → `exit.png` `0.73s`), with click-guarded button activation (`delay + 0.58s`) until pop-in completes.
    - **Continuous Ambient Motion & Opposing Parallax:** `portrait.png` performs `gentleSway(±0.8°, 2.8s)` with opposing left parallax (`-4px`), while `ghost.png` (`+5°` tilt) and `mystery.png` (`-7°` tilt) perform independent `gentleFloat` waves (`3.3px / 2.6s` and `2.4px / 3.2s`) with right parallax (`+8px`) over an overscanned `bg.png` (`-5px`).
    - **`NAME: ________` dossier field (printed onto `file.png` in baked `Cutive Mono` typewriter font):** Baked Shannisa's `poster.ttf` (`Cutive Mono`) into a pure-LibGDX mipmapped BMFont atlas (`assets/fonts/cutive_mono.fnt`/`.png`, zero added Gradle dependencies) for authentic sepia typewriter ink (`KliwonTheme.INK`), `"YOUR NAME"` muted placeholder (`KliwonTheme.PLACEHOLDER_INK`), dotted baseline, blinking ink caret, `1–14` sanitized character input, automatic `[M]` mute-key guard while typing, and instant persistence to `SaveManager.setPlayerName(...)`.
    - **`play.png` taped paper strip:** Pivots around its visible lower-61% paper+tape center with `MenuAnimations.hoverScale` (`1.0 -> 1.07x`), subtle `+1.15°` tilt, vertical lift, and separating drop shadow. Launches Stage 1 in 1 click when no later-stage save exists, or opens **Confidential Case Files** when progress past Stage 1 exists; also triggered via `[ENTER]`.
    - **`exit.png` taped paper strip:** Independent `1.07x` hover lift (`-1.25°` tilt, crimson tint shift) that intensifies the pentagram glow on `file.png` and crimson eye pulse on `logo.png`, then plays a smooth **`0.40s` fade-to-black curtain** before calling `Gdx.app.exit()`.
    - **`CONFIDENTIAL` red stamp on `file.png`:** Soft crimson hover wash + `"STAGE SELECT"` ink tag opening the restyled **Confidential Case Files (`StageSelectOverlay`)** modal anytime (`NEW GAME`, `CONTINUE`, and unlocked Stages 1–3).
    - **`portrait.png` (left wooden frame):** Subtle hover lift/tilt, breathing starburst shimmer, `"TOP SCORES"` tag, and click access to **Hall of Exorcists (`LeaderboardOverlay`)** synced bidirectionally with the inline `NAME:` field.
    - **`ghost.png` (`WHO IS SHE?!`) & `mystery.png` (`WHY?!`):** Distinct tilted detective Polaroids with rose-eye crimson pulse and clickable folklore case evidence whispers with a brief crimson micro-flicker.
  - Added zero-GC ambient atmosphere (`18` pre-allocated sepia dust motes, gentle additive glows, soft `0.28` cursor-biased mood vignette, and an edge footer kept completely outside the dossier).
  - Restyled `StageSelectOverlay` and `LeaderboardOverlay` in matching charcoal-sepia, dried-blood crimson, and worn-manila dossier colors (including `NEW GAME` / `CONTINUE` quick-launch controls inside `StageSelectOverlay`).
- **Swappable Horror HUD Skin & Delayed-Drain HP Bar (`screen/ui/HudSkin.java`, `screen/ui/HudSkinFactory.java`, `screen/ui/KliwonTheme.java`, `screen/ui/HudRenderer.java`):**
  - Integrated Shannisa's Strategy/Factory HUD Skin architecture (`HudSkin` + `HudSkinFactory` supporting `Style.KLIWON` and `Style.CLASSIC`) directly into `HudRenderer`.
  - Pairs the `Style.KLIWON` painted HUD artwork (`label_paper.png`, `hp_frame.png`, `hp_fill.png`, `heart.png`, `stitched_panel.png`) with an animated **delayed-drain damage trail** (`KliwonTheme.HP_DELAYED_DRAIN` smoothly lerping behind `player.getHpRatio()` at `dt * 4.2f`) and crimson-bordered top/bottom HUD panels (`KliwonTheme.PANEL` / `KliwonTheme.BORDER`), reset cleanly on stage loads.
- **Ambient Stage Wisps & Storm Lightning (`screen/vfx/VfxManager.java`, `screen/GameplayScreen.java`):**
  - Object-pooled drifting `AmbientWisp` particles tinted per stage (moonlit wisps, violet orbs, blood-moon embers) plus periodic storm lightning flashes on Stage 3.
- **Unified Poster Typewriter Typography (`assets/fonts/poster.ttf`, `assets/fonts/poster.fnt`, `assets/fonts/poster.png`, `core/AssetLoader.java`):**
  - Standardized **every font in the entire game** (`titleFont` `0.84f`, `headingFont` `0.44f`, `bodyFont` `0.35f`, `smallFont` `0.24f`, `typewriterFont` `0.34f`) onto the team's specified **`poster.ttf`** (`Cutive Mono`) typeface placed in `assets/fonts/`, baked offline into a high-resolution `80px` (`1024×512`) trilinear-mipmapped BMFont atlas (`poster.fnt` / `poster.png`, zero `gdx-freetype` dependency) — replacing the cartoonish `Jolly Lodger` and `IBM Plex Mono` fonts everywhere so titles, buttons, HUD counters, stage banners, ledgers, and the inline dossier `NAME:` input share one cohesive analog-horror print aesthetic.
- **Smooth DPI-Safe Screen Transitions & Branded Icons (`Main.java`, `MainMenuScreen.java`, `VictoryScreen.java`, `Lwjgl3Launcher.java`):**
  - `Main.transitionTo(Screen)` renders a `~0.28s` fade-to-black curtain using full backbuffer `glViewport` + clean shader/blend state, with `viewport.apply()` per screen and no 1-frame transition flickers.
  - Replaced default `libgdx*.png` icons with branded KLIWON crescent-moon + crosshair window icons (`kliwon16..128.png` and `lwjgl3/icons/logo.png`) and standardized branding across UI titles, Gradle `ext.appName`, Preferences (`kliwon_groupd_save_v1`), system properties (`-Dkliwon.backend.url`), and docs from `KLIWAN` to **`KLIWON`**.

---

## 2. Full Audio Suite & Looping BGM
- **13 Spatial/Event-Driven SFX & 3 Looping BGM Tracks (`assets/sfx/*.wav`, `core/AudioManager.java`, `core/AssetLoader.java`):**
  - Consolidated reload audio into a single non-looping `reload.wav` (`getReloadSound()`) played on `RELOAD_STARTED` and `WEAPON_EXPIRED` (removing `reload_start.wav`, `reload_done.wav`, and `RELOAD_COMPLETED` playback) alongside combat/UI SFX (`empty_click`, `countdown_tick`, `countdown_go`, `pickup_drop`, `pickup_equip`, `ui_click`).
  - Streams **3 looping BGM tracks** (`setLooping(true)`) via `AudioManager.MusicTrack`: `bgm_main_menu.wav` (`MAIN_MENU` on `Main` / `MainMenuScreen`), `bgm_night.wav` (`NIGHT` battle theme on Stages 1–3), and `stage_clear.wav` (`STAGE_CLEAR` streamed as `Music` on `STAGE_CLEARED`, `GAME_WON`, and `VictoryScreen`).
  - Stereo pan mapped across `[-0.85, +0.85]`, `±0.07` pitch randomization, deeper `0.78f` pitch for `SacredRevolverWeapon`, combo-escalating hit pitch (`+0.03` per streak up to 10), and rising pitch on `3..2..1` countdown chimes.
- **Persisted Audio Preferences (`core/SaveManager.java`, `screen/ui/PauseOverlay.java`):**
  - Mute state (`[M]` on all screens), SFX volume, and BGM volume persist in LibGDX Preferences and can be cycled directly from the Pause menu.

---

## 3. Combat Depth, Folklore Strategies & Tactical Pickups
- **4 `MovementStrategy` Implementations (`entity/enemy/movement/`):**
  - `HoppingHorizontalStrategy`: *Pocong* hops rhythmically with heavy pauses inside `GROUND_ZONE`.
  - `SineWaveHorizontalStrategy`: *Kuntilanak* swoops smoothly along sine arcs inside `AIR_ZONE`.
  - `HorizontalMovementStrategy` & `VerticalMovementStrategy`: strict zone-clamped base patterns.
- **3-Stage Campaign (`StageWaveGenerator`, `GameConfig.MAX_STAGE = 3`):**
  - Cut *Buto Ijo* (`ButoIjoBoss`, `BossEnrageMovementStrategy`, boss assets/events/HUD bar) and Stage 4 completely so the campaign culminates cleanly with **Stage 3: Elite Swarm** (exact `3:1` elite-to-normal onslaught) leading directly into `VictoryScreen`.
- **Shootable Tactical Pickups (`entity/item/TacticalPickup.java`, `entity/item/WeaponDrop.java`, `factory/TacticalPickupFactory.java`, `entity/player/Player.java`):**
  - **Special Gun (`special_gun.png`, `SacredRevolverWeapon`):** `10%` drop chance on enemy kills; `8` rounds, `2` dmg/shot, `5.0s` duration, rendered aspect-true (`76px` max-dim) in the arena and inside the bottom-left HUD panel while equipped.
  - **Medkit (`medkit.png`, `Kind.HOLY_TALISMAN`):** Restores `+25 HP` (or `+100` pts at full HP), rendered aspect-true (`78px` max-dim).
  - **Adderall (`adderal.png`, `Kind.SPIRIT_BELL`):** Slows all enemy movement and strike timers to `45%` speed for `4.5s` with a cyan `ADDERALL: TIME SLOW` HUD countdown bar, rendered aspect-true (`78px` max-dim).
- **Hitstop, Decoupled Camera Shake, Threat Cues & Combo Bonuses (`GameplayScreen.java`, `HudRenderer.java`, `ComboTracker.java`):**
  - Hitstop micro-freezes (`0.035s` kill) with immediate dead-enemy pruning so HUD counts and F3 hitboxes stay exact.
  - Squared-trauma camera shake (`trauma * trauma * 14f`) isolated strictly to world layers with `16px` backdrop/mist overscan; HUD, overlays, and mouse `unproject()` always use canonical unshaken camera coordinates.
  - Low-HP agitation flicker (1 HP left), compact under-ghost strike danger bar in final 35%, rotated gold `X` hitmarker + additive crosshair muzzle glow, combo multipliers (`5+ -> 1.5x`, `10+ -> 2.0x`, `20+ -> 3.0x`) preserved across stage advances, and Stage Clear bonuses (`+300` No Damage, `+200` Sharp Aim `>=70%`).

---

## 4. Gameplay UX, Menus, Persistence & Bug Fixes
- **Protected Full Stage Intro & Torn-Parchment Stage Banners (`screen/GameplayScreen.java`):**
  - Every stage (Stages 1–3 and retries) plays the full intro (`LEVEL X` 1.5s → `THE GHOSTS ARE COMING` 1.5s → mandatory `3..2..1` 3.0s countdown) rendered on a centered weathered torn-parchment dossier strip (`label_paper.png`, `820×210`) over a warm charcoal veil with smooth `sineOut` fade/rise, `pow3Out` countdown pop, and unified `poster.ttf` (`Cutive Mono`) Charcoal Soot / Red Velvet headings and Aged Brass notes (matched by an `840×214` Aged Brass parchment `STAGE_CLEAR` banner).
  - Left-clicking never skips the intro; `SPACE` / `ENTER` (after `0.2s` guard) jumps the title/warning banners straight to `3..2..1` without ever skipping the 3-second countdown.
- **Pause Menu & Intro State Preservation (`screen/ui/PauseOverlay.java`, `screen/GameplayScreen.java`):**
  - `ESC` pauses with `Resume`, `Restart Stage`, `Audio On/Muted`, `SFX %`, `BGM %`, and `Main Menu`.
  - Tracks `stateBeforePause` so pausing during `STAGE_INTRO` resumes cleanly back into `STAGE_INTRO` instead of skipping `STAGE_STARTED`.
- **Analog-Horror Dossier Menu, Unlocked Stage Select & Hall of Exorcists (`MainMenuScreen.java`, `StageSelectOverlay.java`, `LeaderboardOverlay.java`, `VictoryScreen.java`, `SaveManager.java`):**
  - Cut the Bestiary overlay and redesigned the Main Menu around 8 independent layered PNG assets (`assets/ui/menu/bg.png`, `logo.png`, `file.png`, `play.png`, `exit.png`, `portrait.png`, `ghost.png`, `mystery.png`) with `MenuAnimations` staggered pop-in choreography, continuous portrait sway & polaroid float, opposing parallax, `Cutive Mono` inline `NAME:` typing on `file.png`, fade-to-black exit transition, `CONFIDENTIAL` stamp → Case Files (`StageSelectOverlay`), `portrait.png` → Top Scores (`LeaderboardOverlay`), and `ghost.png`/`mystery.png` → folklore evidence notes.
  - **Confidential Case Files (`StageSelectOverlay`):** Provides `NEW GAME (STAGE 1)`, `CONTINUE (STAGE X)`, and replay of any stage up to `highestStageUnlocked` (Stages 1–3, preserved across New Game).
  - **Hall of Exorcists (`LeaderboardOverlay`):** Editable Exorcist player name (sanitized `1–14` chars, synced with the inline dossier `NAME:` field), live Spring Boot cloud Top-5 leaderboard sync (`GET /api/scores/leaderboard?limit=5`) with instant local Top-5 offline fallback, cloud high-score sync on `MainMenuScreen.show()`, Best Combo tracking, and snapshotted `VictoryScreen` stats (preventing zero-flash on Play Again) that automatically POST `{playerName, point}` to `/api/scores` and refresh the Top-5 Cloud Ledger.
- **Spring Boot 4.1.1 / PostgreSQL Scoring Backend (`backend/`, `network/ScoreEntry.java`, `network/ScoreJsonCodec.java`, `network/ScoreBackendClient.java`, `GameplayScreen.java`, `VictoryScreen.java`, `LeaderboardOverlay.java`):**
  - Integrated the standalone Spring Boot backend at `FINPRO-OOP-2026-GroupD/backend/` (`BackendApplication`, `HealthController` `/api/health`, `ScoreController` `/api/scores/*`, JPA `Score` entity mapped to PostgreSQL `kliwon_scores`, `ScoreRepository`, `ScoreService`, `Dockerfile`, `application.properties.example`, and `KLIWON_Scores_API.postman_collection.json`, configured with Java 17 compatibility for both local JDK 17/21 builds and Docker/Railway deployment).
  - Configured `GameConfig.DEFAULT_BACKEND_URL` to the hosted Railway + Neon PostgreSQL deployment (`https://finpro-oop-2026-groupd-production-683e6d5a.up.railway.app`, overridable via `-Dkliwon.backend.url=http://localhost:8080`).
  - Added reflection-free `ScoreEntry` DTO and `ScoreJsonCodec` (`JsonReader`/`JsonWriter` with strict `OutputType.json`) and upgraded `ScoreBackendClient` to send the exact Spring Boot JSON contract (`{"playerName":"...","point":<score>}`), support `/api/health`, `/api/scores/leaderboard?limit=N`, `/api/scores/highest`, `/api/scores/recent`, `/api/scores/above/{minValue}`, and `DELETE /api/scores/{scoreId}`, marshal all callbacks onto the LibGDX main thread via `Gdx.app.postRunnable(...)`, and submit scores once per run from `GameplayScreen` (defeat/abandon) and `VictoryScreen` (victory).
- **Critical Bug Fixes:**
  - Fixed `Enemy.takeShot()` event ordering so `SHOT_HIT` publishes *before* `ENEMY_KILLED` (after updating HP), ensuring threshold killing blows (#5, #10, #20) receive the new combo multiplier while `AudioManager` still skips `monster_hit.wav` on lethal shots.
  - Wrapped `GameEventBus.publish()` in `try / finally` around `SnapshotArray.begin()/end()`.
  - Replaced per-kill `SaveManager.updateBestScore()` disk flushes inside `GameManager.addScore()` with explicit `GameManager.commitBestScore()` at stage/run boundaries.
  - Added `HudRenderer.reset()` on stage loads, nulled all disposed references in `AssetLoader.dispose()`, added full `ScoreBackendClient.escapeJsonString()`, fixed `SaveManager.saveStage()` highest-stage persistence ordering, and moved `build.gradle`'s `generateAssetList` into `doLast`.
- **Live `F3` Diagnostic Overlay (`screen/ui/DebugOverlayRenderer.java`):**
  - Visualizes `AIR_ZONE`, `GROUND_ZONE`, live enemy hitboxes (skipping dead enemies), FPS, `SpriteBatch.renderCalls`, live enemy count, and `VfxManager` pool telemetry.
- **HTML5/WebGL Browser Build via TeaVM (`teavm/`, `itch-build.zip`):**
  - Added the `teavm` module (`com.github.xpenatan.gdx-teavm:backend-teavm:1.1.0` matching LibGDX `1.13.1`, Java 11 source/target in `teavm/build.gradle`, `TeaVMLauncher.java`, and `TeaVMBuilder.java` outputting `teavm/build/dist/webapp/` + itch.io-ready `itch-build.zip`).
  - Hardened `core/` for zero-error WebGL browser runtime: pure-Java UTC ISO-8601 + UUID-v4 helpers in `ScoreEntry` (removed `java.time.LocalDateTime` and `UUID.randomUUID()`), WebGL-safe `ScoreBackendClient` (skips browser-forbidden `User-Agent` header on WebGL, guards `System.getProperty`), automatic WebGL 1.0 NPOT mipmap fallback in `AssetLoader` & `LoadingScreen`, safe custom cursor guards, Web Audio autoplay resume on first user gesture (`AudioManager.ensureMusicPlaying()`), graceful `EXIT?` browser notice in `MainMenuScreen`, and `index.html` right-click suppression + iframe focus/scroll guards for `[RMB]` Reload and keyboard controls on itch.io.

---

## 5. Zero-GC & Code Hygiene Refactoring
| Component | Before | After |
| :--- | :--- | :--- |
| **Event Bus** (`GameEventBus`) | `new ArrayList<>(observers)` per event | LibGDX `SnapshotArray<GameObserver>` + `try/finally` (zero allocations) |
| **VFX** (`VfxManager`) | `new SparkParticle()` on every shot/kill | LibGDX `Pool<T>` (`Spark`, `Disintegration`, `FloatingText`, `AmbientWisp`) + unordered `Array<T>` |
| **Commands** (`ShootCommand`, `ReloadCommand`) | `new ShootCommand(...)` / `new ReloadCommand(...)` per input | Reusable instances (`shootCommand.executeAt(x, y)`) |
| **UI Buttons, Dossier Menu & Overlays** (`UiButton`, `MainMenuScreen`, overlays) | Duplicated helpers & per-frame `new Color(...)` | Shared `UiButton`, pre-allocated menu dust motes & `Rectangle` hotspots, hoisted `private static final Color` constants |
| **Enemy Zone Query** (`Enemy`) | Always allocated `new Rectangle(zoneBounds)` | Added zero-alloc `getZoneBounds(Rectangle out)` overload |
| **Best Score Persistence** (`GameManager`) | Synchronous disk `flush()` on every kill | Batched `commitBestScore()` at stage/run boundaries |

---

## 6. OOP Design Patterns Summary (8 Patterns)
1. **Singleton** — `GameManager`, `GameEventBus`, `AssetLoader`, `SaveManager`
2. **Observer** — `GameEventBus` (`SnapshotArray`), `AudioManager`, `HudRenderer`, `ComboTracker`, `GameplayScreen`
3. **Strategy** — `MovementStrategy` (`Horizontal`, `Vertical`, `HoppingHorizontal`, `SineWaveHorizontal`) & `HudSkin` (`KliwonSkin`, `ClassicSkin`)
4. **State** — `WeaponState` (`ReadyState`, `ReloadingState`) & `GameplayScreen.ScreenState`
5. **Factory** — `EnemyFactory`, `WeaponDropFactory`, `TacticalPickupFactory`, `StageWaveGenerator`, `HudSkinFactory`
6. **Command** — `InputCommand` (`ShootCommand`, `ReloadCommand`)
7. **Object Pool** — `VfxManager` (`Pool<Spark>`, `Pool<Disintegration>`, `Pool<FloatingText>`, `Pool<AmbientWisp>`)
8. **Memento** — `StageSnapshot` captured & restored by `GameManager`

---

## 7. Automated Verification (10 Suites)
- `core/src/test/java/com/groupd/frontend/GameVerificationRunner.java` verifies **10 comprehensive behavioral suites**:
  - **Suites 1–7:** Enemy stats, strict Air/Ground clamping, consistent sizing & Game Over, 15-round/0.5s reload rules, Stage 1–3 exact ratios & `MAX_STAGE == 3`, SaveManager auto-save/overwrite, and 10% Special Gun drop mechanics.
  - **Suite 8:** Memento stage rollback, lethal-hit `SHOT_HIT` → `ENEMY_KILLED` combo ordering, `SnapshotArray` unsubscribe + exception safety, `GameManager.commitBestScore()`, and `ScoreBackendClient.escapeJsonString()`.
  - **Suite 9:** `HoppingHorizontalStrategy`, `SineWaveHorizontalStrategy`, `TacticalPickup` / `Player.heal()`, Stage Select unlock preservation across Stages 1–3, persisted audio preferences, and Top-5 Leaderboard ranking.
  - **Suite 10:** `ScoreEntry` normalization/clamping, `ScoreJsonCodec` exact Spring Boot `{"playerName":...,"point":...}` serialization & JSON array/object round-trip parsing, and `ScoreBackendClient` URL normalization & headless offline fallback.
- Run from `FINPRO-OOP-2026-GroupD/` with `.\gradlew.bat build core:verifyMechanics` (`./gradlew build core:verifyMechanics` on macOS/Linux).
