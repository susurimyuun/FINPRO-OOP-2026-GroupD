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
  - Defeated enemies crumble pixel-by-pixel from the edges and bottom up as a **pure all-black silhouette** (`vec4(0.0, 0.0, 0.0, alpha)`) over `0.46s` (`0.85s` *Buto Ijo*), with `batch.setShader(dissolveShader)` bound once around the disintegration loop (flushing per instance) and a matching all-black alpha fallback.
  - Sheds object-pooled **pure-black soot flecks** (`14` initial + `0.045s` interval for regular spirits; `32` initial + `0.025s` interval for *Buto Ijo*) via `VfxManager.spawnDisintegration(...)` without additive orange-red ember sparks, including when *Buto Ijo*'s death banishes remaining minions.
- **High-Contrast Tight-Beam Night Flashlight Vignette (`core/VisualEffectsAssets.java`, `screen/GameplayScreen.java`):**
  - Upgraded to a `512x512` `Pixmap` (`Pixmap.Blending.None`) radial darkness mask centered on the clamped crosshair coordinates.
  - Tightened the clear bright hotspot (`r <= ~120px`, `dist <= 0.088`), smooth realistic penumbra cone (`r = 120..325px` ramping to `0.84` opacity), and deep midnight surrounds (`0.84 -> 0.91` opacity) so sweeping the mouse feels like a real flashlight beam in a haunted courtyard.
- **Grounded, Less Cartoonish Horror Animations (`entity/enemy/Enemy.java`, `HoppingHorizontalStrategy.java`, `WeaponDrop.java`, `TacticalPickup.java`, `MainMenuScreen.java`):**
  - Replaced rubbery `Interpolation.swingOut` spawn stretch and `Interpolation.elasticOut` hit squash-and-stretch with eerie dark fade-in materialization (`0.94 -> 1.0` scale settle) and crisp horizontal micro-recoil shudder on impact.
  - Toned down air/ground bobbing and tilt into slow eerie levitation (`±3px`, `≤1.4°`) and heavy grounded stride (`≤1.4px`, `≤0.9°`), with restrained `1.0 -> 1.06` ominous lean + micro-tremor in the final `0.40s` before strike.
  - Adjusted *Pocong* hopping (`HoppingHorizontalStrategy`) to heavier `14px` hops with grounded pauses between jumps, and calmed relic/menu hover motion for atmospheric weight.
- **Scrolling Horizon Mist & Per-Stage Color Grading (`core/VisualEffectsAssets.java`, `screen/GameplayScreen.java`):**
  - Seamless `256x64` (`TextureWrap.Repeat`) mist strip scrolling across `GameConfig.HORIZON_Y` to soften the Air/Ground boundary.
  - Per-stage `STAGE_SKY_TINTS` and `STAGE_GROUND_TINTS` (Moonlit Blue → Eerie Violet → Blood-Moon Crimson → Stormy Emerald).
- **Ambient Stage Wisps & Storm Lightning (`screen/vfx/VfxManager.java`, `screen/GameplayScreen.java`):**
  - Object-pooled drifting `AmbientWisp` particles tinted per stage (moonlit wisps, violet orbs, blood-moon embers, emerald storm sparks) plus periodic storm lightning flashes on Stages 3–4 and boss phase/stagger moments.
- **Crisp Pixel-Art Filtering & Additive Blending (`core/AssetLoader.java`, `Enemy.java`, `ButoIjoBoss.java`, `WeaponDrop.java`, `TacticalPickup.java`, `VfxManager.java`):**
  - Pixel-art enemies, relics, and backdrops use `TextureFilter.Nearest`; smooth glow rings and crosshair use `Linear`; custom font atlases use `MipMapLinearLinear`.
  - Additive blending (`GL_SRC_ALPHA, GL_ONE`) for danger halos, boss enrage/charge auras, relic halos, crosshair muzzle glow, ambient wisps, and ember sparks.
- **Dual Custom Google Fonts (`assets/fonts/jolly_lodger.fnt`, `assets/fonts/ibm_plex_mono.fnt`, `core/AssetLoader.java`):**
  - **Jolly Lodger** (`64px` outlined, mipmapped — `titleFont` & `headingFont`): horror titles (`KLIWON`, `GAME OVER`, `PAUSED`, `NIGHT SURVIVED!`, `LEVEL X`, `3..2..1`, `STAGE CLEARED!`) and action/menu buttons (`START NEW GAME`, `CONTINUE`, `STAGE SELECT`, `TOP SCORES`, `QUIT`, `RESUME`, `RESTART STAGE`, `PLAY AGAIN`, `MAIN MENU`).
  - **IBM Plex Mono Bold** (`44px` outlined, mipmapped — `bodyFont` & `smallFont`): HUD **Ammo** (`15 / 15`, reload `0.5s`), **Score** (`SCORE`, floating `+100` popups, Best Score), **Heart HP** (`HP 100 / 100`), Ghosts Left, Combo multiplier, Boss HP/timer, relic timers, SFX/BGM percentages, F3 Debug telemetry, and Top-5 Leaderboard tables.
- **Smooth DPI-Safe Screen Transitions & Branded Icons (`Main.java`, `MainMenuScreen.java`, `VictoryScreen.java`, `Lwjgl3Launcher.java`):**
  - `Main.transitionTo(Screen)` renders a `~0.28s` fade-to-black curtain using full backbuffer `glViewport` + clean shader/blend state, with `viewport.apply()` per screen and no 1-frame transition flickers.
  - Replaced default `libgdx*.png` icons with branded KLIWON crescent-moon + crosshair window icons (`kliwon16..128.png` and `lwjgl3/icons/logo.png`) and standardized branding across UI titles, Gradle `ext.appName`, Preferences (`kliwon_groupd_save_v1`), system properties (`-Dkliwon.backend.url`), and docs from `KLIWAN` to **`KLIWON`**.

---

## 2. Full Audio Suite & Looping Pelog-Inspired BGM
- **15 Spatial/Event-Driven SFX & 4 Looping BGM Tracks (`assets/sfx/*.wav`, `core/AudioManager.java`, `core/AssetLoader.java`):**
  - Consolidated reload audio into a single non-looping `reload.wav` (`getReloadSound()`) played on `RELOAD_STARTED` and `WEAPON_EXPIRED` (removing `reload_start.wav`, `reload_done.wav`, and `RELOAD_COMPLETED` playback) alongside combat/UI SFX (`empty_click`, `countdown_tick`, `countdown_go`, `pickup_drop`, `pickup_equip`, `boss_roar`, `boss_stagger`, `ui_click`).
  - Expanded `AudioManager.MusicTrack` to **4 looping BGM tracks** (`setLooping(true)`): `bgm_main_menu.wav` (`MAIN_MENU` on `Main` / `MainMenuScreen`), `bgm_night.wav` (`NIGHT` battle theme on Stages 1–3), `bgm_boss.wav` (`BOSS` on Stage 4 *Buto Ijo*), and `stage_clear.wav` (`STAGE_CLEAR` streamed as `Music` on `STAGE_CLEARED`, `GAME_WON`, and `VictoryScreen`).
  - Stereo pan mapped across `[-0.85, +0.85]`, `±0.07` pitch randomization, deeper `0.78f` pitch for `SacredRevolverWeapon`, combo-escalating hit pitch (`+0.03` per streak up to 10), and rising pitch on `3..2..1` countdown chimes.
- **Persisted Audio Preferences (`core/SaveManager.java`, `screen/ui/PauseOverlay.java`):**
  - Mute state (`[M]` on all screens), SFX volume, and BGM volume persist in LibGDX Preferences and can be cycled directly from the Pause menu.

---

## 3. Combat Depth, Folklore Strategies, Boss Mechanics & Relics
- **5 `MovementStrategy` Implementations (`entity/enemy/movement/`):**
  - `HoppingHorizontalStrategy`: *Pocong* hops rhythmically with heavy pauses inside `GROUND_ZONE`.
  - `SineWaveHorizontalStrategy`: *Kuntilanak* swoops smoothly along sine arcs inside `AIR_ZONE`.
  - `BossEnrageMovementStrategy`: *Buto Ijo* adds sprint surges in Phase 2 and sudden feint direction flips in Phase 3.
  - `HorizontalMovementStrategy` & `VerticalMovementStrategy`: strict zone-clamped base patterns.
- **Stage 4 *Buto Ijo* Boss Upgrades (`entity/enemy/ButoIjoBoss.java`, `screen/GameplayScreen.java`, `screen/ui/HudRenderer.java`):**
  - Phase 2 & 3 breaks summon folklore minions (*Kuyang* / *Pocong*) + guaranteed tactical relics and trigger storm lightning flashes.
  - **Interruptible Charge Stagger:** Landing `5` rapid shots during the final `2.2s` strike charge in Phases 2 & 3 staggers *Buto Ijo*, pushing `currentHitTimer` back by `+3.0s`, firing `BOSS_STAGGERED`, and awarding `+250` bonus points.
- **Shootable Tactical Sacred Relics (`entity/item/TacticalPickup.java`, `factory/TacticalPickupFactory.java`, `entity/player/Player.java`):**
  - **Holy Talisman (`holy_talisman.png`):** Restores `+25 HP` (or `+100` pts at full HP).
  - **Spirit Bell (`spirit_bell.png`):** Slows all enemy movement and strike timers to `45%` speed for `4.5s` with a cyan HUD countdown bar.
- **Hitstop, Decoupled Camera Shake, Threat Cues & Combo Bonuses (`GameplayScreen.java`, `HudRenderer.java`, `ComboTracker.java`):**
  - Hitstop micro-freezes (`0.035s` kill, `0.06s` stagger, `0.09s` phase break, `0.12s` boss defeat) with immediate dead-enemy pruning so HUD counts and F3 hitboxes stay exact.
  - Squared-trauma camera shake (`trauma * trauma * 14f`) isolated strictly to world layers with `16px` backdrop/mist overscan; HUD, overlays, and mouse `unproject()` always use canonical unshaken camera coordinates.
  - Low-HP agitation flicker (1 HP left), compact under-ghost strike danger bar in final 35%, rotated gold `X` hitmarker + additive crosshair muzzle glow, combo multipliers (`5+ -> 1.5x`, `10+ -> 2.0x`, `20+ -> 3.0x`) preserved across stage advances, and Stage Clear bonuses (`+300` No Damage, `+200` Sharp Aim `>=70%`).

---

## 4. Gameplay UX, Menus, Persistence & Bug Fixes
- **Protected Full Stage Intro (`screen/GameplayScreen.java`):**
  - Every stage (Stages 1–4 and retries) plays the full intro (`LEVEL X` 1.5s → `THE GHOSTS ARE COMING` 1.5s → mandatory `3..2..1` 3.0s countdown).
  - Left-clicking never skips the intro; `SPACE` / `ENTER` (after `0.2s` guard) jumps the title/warning banners straight to `3..2..1` without ever skipping the 3-second countdown.
- **Pause Menu & Intro State Preservation (`screen/ui/PauseOverlay.java`, `screen/GameplayScreen.java`):**
  - `ESC` pauses with `Resume`, `Restart Stage`, `Audio On/Muted`, `SFX %`, `BGM %`, and `Main Menu`.
  - Tracks `stateBeforePause` so pausing during `STAGE_INTRO` resumes cleanly back into `STAGE_INTRO` instead of skipping `STAGE_STARTED`.
- **Streamlined Main Menu, Unlocked Stage Select & Hall of Exorcists (`MainMenuScreen.java`, `StageSelectOverlay.java`, `LeaderboardOverlay.java`, `VictoryScreen.java`, `SaveManager.java`):**
  - Cut the Bestiary overlay for a focused 5-button Main Menu (`Start New Game`, `Continue Last Stage`, `Stage Select`, `Top Scores`, `Quit`).
  - **Stage Select:** Replay any stage up to `highestStageUnlocked` (preserved across New Game).
  - **Hall of Exorcists:** Editable Exorcist player name (sanitized `1–14` chars), persisted local Top-5 leaderboard, Best Combo tracking, and snapshotted `VictoryScreen` stats (preventing zero-flash on Play Again).
- **Critical Bug Fixes:**
  - Fixed `Enemy.takeShot()` event ordering so `SHOT_HIT` publishes *before* `ENEMY_KILLED` (after updating HP), ensuring threshold killing blows (#5, #10, #20) receive the new combo multiplier while `AudioManager` still skips `monster_hit.wav` on lethal shots.
  - Wrapped `GameEventBus.publish()` in `try / finally` around `SnapshotArray.begin()/end()`.
  - Replaced per-kill `SaveManager.updateBestScore()` disk flushes inside `GameManager.addScore()` with explicit `GameManager.commitBestScore()` at stage/run boundaries.
  - Added `HudRenderer.reset()` on stage loads, nulled all disposed references in `AssetLoader.dispose()`, added full `ScoreBackendClient.escapeJsonString()`, fixed `SaveManager.saveStage()` highest-stage persistence ordering, and moved `build.gradle`'s `generateAssetList` into `doLast`.
- **Live `F3` Diagnostic Overlay (`screen/ui/DebugOverlayRenderer.java`):**
  - Visualizes `AIR_ZONE`, `GROUND_ZONE`, live enemy hitboxes (skipping dead enemies), FPS, `SpriteBatch.renderCalls`, live enemy count, and `VfxManager` pool telemetry.

---

## 5. Zero-GC & Code Hygiene Refactoring
| Component | Before | After |
| :--- | :--- | :--- |
| **Event Bus** (`GameEventBus`) | `new ArrayList<>(observers)` per event | LibGDX `SnapshotArray<GameObserver>` + `try/finally` (zero allocations) |
| **VFX** (`VfxManager`) | `new SparkParticle()` on every shot/kill | LibGDX `Pool<T>` (`Spark`, `Disintegration`, `FloatingText`, `AmbientWisp`) + unordered `Array<T>` |
| **Commands** (`ShootCommand`, `ReloadCommand`) | `new ShootCommand(...)` / `new ReloadCommand(...)` per input | Reusable instances (`shootCommand.executeAt(x, y)`) |
| **UI Buttons & Overlays** (`UiButton`, overlays) | Duplicated helpers & per-frame `new Color(...)` | Shared `UiButton` + hoisted `private static final Color` constants |
| **Enemy Zone Query** (`Enemy`) | Always allocated `new Rectangle(zoneBounds)` | Added zero-alloc `getZoneBounds(Rectangle out)` overload |
| **Best Score Persistence** (`GameManager`) | Synchronous disk `flush()` on every kill | Batched `commitBestScore()` at stage/run boundaries |

---

## 6. OOP Design Patterns Summary (8 Patterns)
1. **Singleton** — `GameManager`, `GameEventBus`, `AssetLoader`, `SaveManager`
2. **Observer** — `GameEventBus` (`SnapshotArray`), `AudioManager`, `HudRenderer`, `ComboTracker`, `GameplayScreen`
3. **Strategy** — `MovementStrategy` (`Horizontal`, `Vertical`, `HoppingHorizontal`, `SineWaveHorizontal`, `BossEnrage`)
4. **State** — `WeaponState` (`ReadyState`, `ReloadingState`) & `GameplayScreen.ScreenState`
5. **Factory** — `EnemyFactory`, `WeaponDropFactory`, `TacticalPickupFactory`, `StageWaveGenerator`
6. **Command** — `InputCommand` (`ShootCommand`, `ReloadCommand`)
7. **Object Pool** — `VfxManager` (`Pool<Spark>`, `Pool<Disintegration>`, `Pool<FloatingText>`, `Pool<AmbientWisp>`)
8. **Memento** — `StageSnapshot` captured & restored by `GameManager`

---

## 7. Automated Verification (10 Suites)
- Expanded `core/src/test/java/com/groupd/frontend/GameVerificationRunner.java` from 8 suites to **10 suites**:
  - **Suites 1–8:** Enemy stats, strict Air/Ground clamping, consistent sizing & Game Over, 15-round/0.5s reload rules, Stage 1–3 exact ratios, SaveManager auto-save/overwrite, 10% Sacred Revolver drop mechanics, and Stage 4 *Buto Ijo* 3-phase boss.
  - **Suite 9:** Memento stage rollback, lethal-hit `SHOT_HIT` → `ENEMY_KILLED` combo ordering, `SnapshotArray` unsubscribe + exception safety, `GameManager.commitBestScore()`, and `ScoreBackendClient.escapeJsonString()`.
  - **Suite 10:** `HoppingHorizontalStrategy`, `SineWaveHorizontalStrategy`, `BossEnrageMovementStrategy`, *Buto Ijo* interruptible charge stagger, `TacticalPickup` / `Player.heal()`, Stage Select unlock preservation, persisted audio preferences, and Top-5 Leaderboard ranking.
- Run from `FINPRO-OOP-2026-GroupD/` with `.\gradlew.bat build core:verifyMechanics` (`./gradlew build core:verifyMechanics` on macOS/Linux).
