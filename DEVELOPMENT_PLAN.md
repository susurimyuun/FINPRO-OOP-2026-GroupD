# Development Plan: KLIWON (Duck Hunt-Inspired LibGDX Shooter)

## 1. Executive Summary & Project Context

This document is the living software architecture, UML design, and development specification for **KLIWON**, a 2D Indonesian folklore exorcist rail-shooter inspired by *Nintendo Duck Hunt*, implemented in pure **Java 8 (`sourceCompatibility = 8`)** with **LibGDX 1.13.1 (LWJGL3)** and zero added Gradle dependencies in the `FINPRO-OOP-2026-GroupD` repository (`com.groupd.frontend`).

Everything documented below directly reflects the implemented and verified codebase:
- **4 Indonesian folklore enemy archetypes** (*Kuntilanak*, *Kuyang*, *Pocong*, *Genderuwo*) across a **3-Stage escalating campaign** (`Stage 1: Haunted Courtyard` → `Stage 2: Night of Terror` → `Stage 3: Elite Swarm` with an exact `3:1` elite-to-normal onslaught as the final stage).
- **Strict Air/Ground spatial separation** (`AIR_ZONE` vs. `GROUND_ZONE` split at `HORIZON_Y = 350`), enhanced with culturally authentic movement strategies (*Pocong* hopping arcs and *Kuntilanak* swooping sine waves).
- **Consistent 1.0x arcade entity sizing** with grounded horror animations (eerie fade-in materialization, crisp hit recoil jitter, restrained levitation/stride, low-HP agitation flicker, final-0.40s strike telegraph + danger bar), a custom GLSL white hit-flash shader, and a GLSL pixel-dissolve disintegration shader (`VisualEffectsAssets`).
- **15-round Exorcist Pistol** (`1` dmg, `0.5s` auto/manual `R` or Right-Click reload with full-magazine guard) + **3 shootable survival-horror pickups**: **Special Gun** (`SacredRevolverWeapon` / `special_gun.png`, `10%` drop, `8` rounds, `2` dmg, `5.0s`), **Medkit** (`HOLY_TALISMAN` / `medkit.png`, `+25 HP` heal), and **Adderall** (`SPIRIT_BELL` / `adderal.png`, `4.5s` enemy time-slow at `0.45x` speed).
- **3-Stage campaign** with a protected full stage intro (`LEVEL X` → `THE GHOSTS ARE COMING` → mandatory `3..2..1` countdown on every stage & retry), Memento-backed stage restarts (`StageSnapshot`), live hit-streak combo multipliers (`ComboTracker`), No-Damage (`+300`) & Sharp-Aim (`+200`) stage bonuses, Pause Menu with SFX/BGM volume controls, and a live `F3` Debug Overlay.
- **Full Audio & Visual Presentation**: Unified analog-horror typography baked directly from the team's `assets/fonts/poster.ttf` (`Cutive Mono`) into an `80px` (`1024×512`) trilinear-mipmapped `BitmapFont` atlas (`poster.fnt`/`poster.png`) powering every title, button, HUD counter, stage banner, loading caption, and dossier `NAME:` input; cohesive 5-swatch **Colorways** UI palette (`KliwonTheme`: **Red Velvet** `#89271F`, **Bleached Bone Dry** `#BBA691`, **Real Buttercream** `#B4926D`, **Aged Brass Fixture** `#6A4A25`, **Warm Charcoal Soot** `#1A1917`, zero green); animated ritual `LoadingScreen` (`eye_frame`, tracking `eyeball`, painted ritual bar), 8-layer animated analog-horror main menu (`MenuAnimations` staggered pop-ins, gentle sway/float, opposing parallax), haunted photo arena backdrop (`gameplay_bg.png`), hand-painted high-res folklore ghost sprites (`kuntilanak`, `kuyang`, `pocong`, `genderuwo`), survival-horror ammo & pickup sprites (`ammo.png`, `special_gun.png`, `medkit.png`, `adderal.png`), swappable `HudSkin` with painted paper labels, painted HP bar/heart + delayed-drain trail, stitched bottom panels with embedded `ammo.png` / equipped `special_gun.png` emblems and mipmapped hollow-outline tactical bullet icons, dossier overlay boards (`clipboard.png`, `paper_board.png`), high-contrast tight-beam night flashlight vignette, 13 spatial/event-driven SFX + 3 looping BGM tracks (`bgm_main_menu.wav`, `bgm_night.wav`, `stage_clear.wav`), object-pooled sparks/all-black pixel-dissolve disintegrations/popups/ambient wisps + Stage 3 storm lightning (`VfxManager`), smooth fade-to-black screen transitions (`Main`), and branded KLIWON desktop icons (`kliwon16..128.png`).
- **Persistent Progression, Cloud Backend & Menus**: LibGDX `Preferences` persistence (`SaveManager`) storing auto-save stage, highest unlocked stage (for **Stage Select**), persisted audio settings (mute, SFX/BGM volumes), editable Exorcist player name, **Top-5 local Hall of Exorcists leaderboard**, and a full standalone **Spring Boot 4.1.1 + PostgreSQL (NeonDB/Railway)** Scoring Backend (`backend/`) integrated via `ScoreBackendClient`, `ScoreEntry`, and `ScoreJsonCodec` (`/api/health`, `POST /api/scores`, `GET /api/scores/leaderboard`, `GET /api/scores/highest`) with instant offline fallback.
- **Full Netlab OOP Practicum Compliance**: **Four Pillars of OOP** and **8 Design Patterns** (6 core + Object Pool & Memento), backed by **10 automated behavioral verification suites** (`.\gradlew.bat core:verifyMechanics`).

---

## 2. Alignment with OOP Pillars & Design Patterns

### 2.1 Four Pillars of Object-Oriented Programming
1. **Abstraction**: Abstract classes (`Enemy`, `AirEnemy`, `GroundEnemy`) and interfaces (`MovementStrategy`, `WeaponState`, `InputCommand`, `GameObserver`, `SaveStorage`, `ShootCommand.ShotResolver`, `ScoreBackendClient.Callback`) define clean behavioral contracts decoupled from rendering, input polling, audio, and storage backends.
2. **Inheritance**:
   - **Enemy Hierarchy**: `Enemy` → `AirEnemy` (`FlyingNormalEnemy`, `FlyingGlassCannonEnemy`) and `Enemy` → `GroundEnemy` (`GroundNormalEnemy`, `GroundTankEnemy`).
   - **Movement Strategy Hierarchy**: `MovementStrategy` → `HorizontalMovementStrategy` → `HoppingHorizontalStrategy`, `SineWaveHorizontalStrategy`; plus `VerticalMovementStrategy`.
   - **Weapon Hierarchy**: `Weapon` (`Exorcist Pistol`: 15 rounds, 1 dmg) → `SacredRevolverWeapon` (`Special Gun`: 8 rounds, 2 dmg).
   - **LibGDX Screens**: `Main` extends `Game`; `LoadingScreen`, `MainMenuScreen`, `GameplayScreen`, and `VictoryScreen` extend `ScreenAdapter`.
3. **Polymorphism**:
   - `GameplayScreen` updates, depth-sorts, and renders all active enemies uniformly as `List<Enemy>`, while each concrete archetype provides its own zone, stats, strategy, and `getDisplayName()`.
   - `EnemyFactory` assigns polymorphic `MovementStrategy` implementations per archetype while `Enemy.update()` delegates uniformly to `movementStrategy.move(...)`.
   - `Player.getWeapon()` returns the currently active `Weapon` (`defaultWeapon` or temporary `SacredRevolverWeapon`), allowing `ShootCommand`, `ReloadCommand`, and `HudRenderer` to operate transparently across weapons.
4. **Encapsulation**: Entity state (`currentHp`, `currentAmmo`, `currentHitTimer`, `reloadTimeRemaining`, `specialWeaponTimer`, `delayedHpRatio`, `spiritBellTimer`) and Memento snapshots (`StageSnapshot`, `SaveManager.LeaderboardEntry`) are `private` and mutated strictly through validated domain methods (`ReadyState.onManualReload()`, `Player.heal()`, `Enemy.addHitTimerBonus()`, `Enemy.getZoneBounds(Rectangle out)`).

### 2.2 Eight Design Patterns (6 Core Netlab Patterns + 2 Polish Patterns)
| # | Design Pattern | Implemented Classes & Purpose |
| :--- | :--- | :--- |
| 1 | **Strategy Pattern** | `MovementStrategy` (`HorizontalMovementStrategy`, `VerticalMovementStrategy`, `HoppingHorizontalStrategy`, `SineWaveHorizontalStrategy`) decouples movement trajectories from enemy types while strictly clamping every entity inside its designated Air or Ground zone; `HudSkin` (`KliwonSkin`, `ClassicSkin`) decouples gameplay HUD panel/health-bar presentation from `HudRenderer`. |
| 2 | **Factory Pattern** | `EnemyFactory` (spawns all 4 folklore enemies with appropriate strategies & sprites), `StageWaveGenerator` (generates Stages 1–3 `StageDefinition` queues with exact ratios), `WeaponDropFactory` (rolls the 10% Special Gun / `SacredRevolverWeapon` drop), `TacticalPickupFactory` (spawns `Medkit` [`HOLY_TALISMAN`] and `Adderall` [`SPIRIT_BELL`] pickups), and `HudSkinFactory` (constructs `Style.KLIWON` or `Style.CLASSIC` HUD skins). |
| 3 | **Singleton Pattern** | `GameManager`, `SaveManager`, `AssetLoader`, and `GameEventBus` provide single points of truth for run statistics, persistent saves/leaderboard/audio settings, textures/fonts/audio/shaders, and domain event dispatch. |
| 4 | **Observer Pattern** | `GameEventBus` (zero-GC LibGDX `SnapshotArray` with `try/finally` safety) + `GameObserver` + `GameEvent` (24 domain events) decouple gameplay entities from `GameplayScreen`, `HudRenderer`, `AudioManager`, and `ComboTracker`. |
| 5 | **State Pattern** | `WeaponState` (`ReadyState`, `ReloadingState`) governs firing and 0.5s reload transitions, while LibGDX `Screen` states (`MainMenuScreen`, `GameplayScreen`, `VictoryScreen`) + `GameplayScreen.ScreenState` (`STAGE_INTRO`, `PLAYING`, `PAUSED`, `STAGE_CLEAR`, `GAME_OVER`) govern game flow. |
| 6 | **Command Pattern** | Reusable zero-GC `InputCommand` instances (`ShootCommand.executeAt(x, y)` bound to Left Click with `ShotResolver`, `ReloadCommand` bound to `R` and Right Click) decouple input bindings from weapon and combat resolution logic. |
| 7 | **Object Pool Pattern** | `VfxManager` uses LibGDX `Pool<T>` and unordered `Array<T>` (`O(1)` swap-removal) for `Spark`, `Disintegration`, `FloatingText`, and `AmbientWisp` particles, eliminating per-shot and per-frame GC allocations. |
| 8 | **Memento Pattern** | Immutable `StageSnapshot` captures `(score, shotsFired, shotsHit, totalKills)` at stage entry inside `GameManager` and restores it cleanly on `Restart Stage`, closing the intentional-death score-farming exploit. |

---

## 3. System Architecture & UML Design

### 3.1 UML Class Diagram — Entities, Weapons, Pickups, Enemies & Movement Strategies

```mermaid
classDiagram
    direction TB

    class Player {
        -int maxHp
        -int currentHp
        -Weapon defaultWeapon
        -Weapon activeWeapon
        -float specialWeaponTimer
        -float specialWeaponDuration
        +reset() void
        +equipTemporaryWeapon(Weapon specialWeapon, float durationSeconds) void
        +update(float delta) void
        +takeDamage(int amount) void
        +heal(int amount) int
        +isDead() boolean
        +getWeapon() Weapon
        +getDefaultWeapon() Weapon
        +isSpecialWeaponActive() boolean
        +getSpecialWeaponTimeRemaining() float
        +getSpecialWeaponTimeProgress() float
        -revertToDefaultWeapon() void
    }

    class Weapon {
        -String weaponName
        -boolean specialWeapon
        -int maxAmmo
        -int shotDamage
        -float reloadCooldown
        -int currentAmmo
        -float reloadTimeRemaining
        -WeaponState currentState
        +shoot() boolean
        +triggerManualReload() boolean
        +update(float delta) void
        +consumeBullet() void
        +enterReloadState() void
        +tickReloadTimer(float delta) void
        +completeReload() void
        +getReloadProgress() float
        +isReloading() boolean
        +reset() void
    }

    class SacredRevolverWeapon {
        +SacredRevolverWeapon()
    }

    class WeaponState {
        <<interface>>
        +onShoot(Weapon weapon) boolean
        +onManualReload(Weapon weapon) boolean
        +update(Weapon weapon, float delta) void
        +isReloading() boolean
        +getStateName() String
    }

    class ReadyState {
        +onShoot(Weapon weapon) boolean
        +onManualReload(Weapon weapon) boolean
        +update(Weapon weapon, float delta) void
    }

    class ReloadingState {
        +onShoot(Weapon weapon) boolean
        +onManualReload(Weapon weapon) boolean
        +update(Weapon weapon, float delta) void
    }

    class WeaponDrop {
        -float centerX
        -float baseCenterY
        -Weapon weaponToGrant
        -float activeDurationSeconds
        -float lifetimeRemaining
        -boolean collected
        +update(float delta) void
        +containsPoint(float worldX, float worldY) boolean
        +collectBy(Player player) boolean
        +render(SpriteBatch batch, Texture goldRingTex, BitmapFont smallFont) void
        +isActive() boolean
    }

    class TacticalPickup {
        -Kind kind
        -float centerX
        -float baseCenterY
        -float lifetimeRemaining
        -boolean collected
        +update(float delta) void
        +containsPoint(float worldX, float worldY) boolean
        +collect() boolean
        +render(SpriteBatch batch, Texture glowRingTex, BitmapFont smallFont) void
        +getKind() Kind
        +isActive() boolean
    }

    class EnemyType {
        <<enumeration>>
        FLYING_NORMAL
        FLYING_GLASSCANNON
        GROUND_NORMAL
        GROUND_TANK
        +isFlying() boolean
        +isGround() boolean
        +isElite() boolean
    }

    class Enemy {
        <<abstract>>
        -EnemyType type
        -int maxHp
        -int currentHp
        -float maxHitTimer
        -float currentHitTimer
        -float baseSpeed
        -float speedMultiplier
        -int attackDamage
        -int scoreValue
        -Rectangle zoneBounds
        -MovementStrategy movementStrategy
        +getDisplayName() String*
        +update(float delta, Player player) void
        +attackPlayer(Player player) void
        +takeShot(int damage) boolean
        #onDamaged(int damage, int previousHp, int newHp) void
        #addHitTimerBonus(float extraSeconds) void
        +getApproachProgress() float
        +getApproachScale() float
        +clampInsideZone() void
        +getZoneBounds(Rectangle out) Rectangle
        +containsPoint(float worldX, float worldY) boolean
        +render(SpriteBatch batch, Texture warningRingTex) void
        +isDead() boolean
    }

    class AirEnemy {
        <<abstract>>
    }

    class GroundEnemy {
        <<abstract>>
    }

    class FlyingNormalEnemy {
        +getDisplayName() String
    }

    class FlyingGlassCannonEnemy {
        +getDisplayName() String
    }

    class GroundNormalEnemy {
        +getDisplayName() String
    }

    class GroundTankEnemy {
        +getDisplayName() String
    }

    class MovementStrategy {
        <<interface>>
        +move(Enemy enemy, float delta, Rectangle zoneBounds) void
        +getPatternName() String
    }

    class HorizontalMovementStrategy {
        -float direction
        +move(Enemy enemy, float delta, Rectangle zoneBounds) void
        +getDirection() float
        #reverseDirection() void
        +getPatternName() String
    }

    class VerticalMovementStrategy {
        -float direction
        +move(Enemy enemy, float delta, Rectangle zoneBounds) void
        +getDirection() float
        +getPatternName() String
    }

    class HoppingHorizontalStrategy {
        -float hopClock
        -float anchorY
        +move(Enemy enemy, float delta, Rectangle zoneBounds) void
    }

    class SineWaveHorizontalStrategy {
        -float waveClock
        -float anchorY
        +move(Enemy enemy, float delta, Rectangle zoneBounds) void
    }

    Player *-- "1" Weapon : defaultWeapon
    Player o-- "1" Weapon : activeWeapon
    Weapon <|-- SacredRevolverWeapon
    Weapon *-- "1" WeaponState : currentState
    WeaponState <|.. ReadyState
    WeaponState <|.. ReloadingState
    WeaponDrop o-- "1" Weapon : grants
    WeaponDrop ..> Player : equips on shoot
    TacticalPickup ..> Player : heals or slows enemies

    Enemy --> EnemyType
    Enemy o-- "1" MovementStrategy : movementStrategy
    Enemy ..> Player : attacks on hitTimer 0
    MovementStrategy <|.. HorizontalMovementStrategy
    MovementStrategy <|.. VerticalMovementStrategy
    HorizontalMovementStrategy <|-- HoppingHorizontalStrategy
    HorizontalMovementStrategy <|-- SineWaveHorizontalStrategy

    Enemy <|-- AirEnemy
    Enemy <|-- GroundEnemy
    AirEnemy <|-- FlyingNormalEnemy
    AirEnemy <|-- FlyingGlassCannonEnemy
    GroundEnemy <|-- GroundNormalEnemy
    GroundEnemy <|-- GroundTankEnemy
```

---

### 3.2 UML Class Diagram — Core Engine, Audio, VFX Pool, Memento, Persistence & UI Screens

```mermaid
classDiagram
    direction TB

    class Main {
        -SpriteBatch batch
        -ScoreBackendClient backendClient
        -AudioManager audioManager
        -Screen pendingScreen
        -float fadeAlpha
        +create() void
        +transitionTo(Screen nextScreen) void
        +isTransitioning() boolean
        +render() void
        +dispose() void
    }

    class GameConfig {
        <<utility>>
        +float WORLD_WIDTH$
        +float WORLD_HEIGHT$
        +float HORIZON_Y$
        +Rectangle AIR_ZONE$
        +Rectangle GROUND_ZONE$
        +float WEAPON_DROP_CHANCE$
        +float TACTICAL_DROP_CHANCE$
        +int HOLY_TALISMAN_HEAL$
        +float SPIRIT_BELL_DURATION$
        +int NO_DAMAGE_STAGE_BONUS$
        +int HIGH_ACCURACY_STAGE_BONUS$
        +int MAX_STAGE$
    }

    class GameManager {
        <<singleton>>
        -GameManager instance$
        -int currentStage
        -int score
        -int shotsFired
        -int shotsHit
        -int totalKills
        -int bestCombo
        -StageSnapshot stageEntrySnapshot
        +getInstance() GameManager$
        +resetSession(int startStage) void
        +captureStageSnapshot() void
        +restoreStageSnapshot() void
        +addScore(int points) void
        +commitBestScore() void
        +recordBestCombo(int streak) void
        +getAccuracyPercent() float
    }

    class StageSnapshot {
        <<memento>>
        -int score
        -int shotsFired
        -int shotsHit
        -int totalKills
        +getScore() int
        +getShotsFired() int
        +getShotsHit() int
        +getTotalKills() int
    }

    class ComboTracker {
        -int streak
        -int bestStreak
        +reset() void
        +getStreak() int
        +getBestStreak() int
        +getMultiplier() float
        +applyMultiplier(int basePoints) int
        +onGameEvent(GameEvent event, Object payload) void
    }

    class AssetLoader {
        <<singleton>>
        -AssetLoader instance$
        -Texture gameplayPhotoBackdrop
        -Texture hudLabelPaper
        -Texture hudStitchedPanel
        -Texture hudHeartArtwork
        -Texture hudHpFrame
        -Texture hudHpFill
        -Texture overlayPaperBoard
        -Texture overlayClipboard
        -Texture menuBgTex
        -Texture menuLogoTex
        -Texture menuFileTex
        -Texture menuPlayTex
        -Texture menuExitTex
        -Texture menuPortraitTex
        -Texture menuGhostTex
        -Texture menuMysteryTex
        -Texture ammoBoxTex
        -Texture posterFontAtlasTex
        -VisualEffectsAssets vfxAssets
        -Sound reloadSound
        -Music bgmMainMenuMusic
        -Music bgmNightMusic
        -Music stageClearMusic
        +getInstance() AssetLoader$
        +load() void
        +getMenuBgTex() Texture
        +getMenuLogoTex() Texture
        +getMenuFileTex() Texture
        +getMenuPlayTex() Texture
        +getMenuExitTex() Texture
        +getMenuPortraitTex() Texture
        +getMenuGhostTex() Texture
        +getMenuMysteryTex() Texture
        +getTypewriterFont() BitmapFont
        +getVfxAssets() VisualEffectsAssets
        +getReloadSound() Sound
        +getBgmMainMenuMusic() Music
        +getStageClearMusic() Music
        +getAmmoBoxTex() Texture
        +getWeaponDropTex() Texture
        +getHolyTalismanTex() Texture
        +getSpiritBellTex() Texture
        +dispose() void
    }

    class VisualEffectsAssets {
        -ShaderProgram hitFlashShader
        -ShaderProgram disintegrateShader
        -Texture flashlightOverlay
        -Texture horizonMist
        +getHitFlashShader() ShaderProgram
        +getDisintegrateShader() ShaderProgram
        +getFlashlightOverlay() Texture
        +getHorizonMist() Texture
        +dispose() void
    }

    class AudioManager {
        -boolean muted
        -float sfxVolume
        -float bgmVolume
        -MusicTrack desiredTrack
        +toggleMute() void
        +cycleSfxVolume() void
        +cycleBgmVolume() void
        +playMusic(MusicTrack track) void
        +stopMusic() void
        +playUiClick() void
        +playSpatial(Sound sound, float vol, float worldX, float pitch) void
        +onGameEvent(GameEvent event, Object payload) void
    }

    class SaveStorage {
        <<interface>>
        +getInteger(String key, int def) int
        +getBoolean(String key, boolean def) boolean
        +getString(String key, String def) String
        +getFloat(String key, float def) float
        +flush() void
    }

    class PreferencesSaveStorage {
        -Preferences preferences
        +flush() void
    }

    class SaveManager {
        <<singleton>>
        -SaveManager instance$
        -SaveStorage storage
        +getInstance() SaveManager$
        +saveStage(int stageNumber) void
        +loadLastStage() int
        +getHighestStageUnlocked() int
        +overwriteNewGame() void
        +isAudioMuted() boolean
        +getSfxVolume() float
        +getBgmVolume() float
        +getPlayerName() String
        +recordLeaderboardScore(String name, int score, int stage, float acc, int combo) List
        +getLeaderboard() List
    }

    class ScoreBackendClient {
        -String baseUrl
        -String scoresEndpoint
        -String authToken
        +checkHealthAsync(HealthCallback cb) void
        +submitScoreAsync(String playerName, int point, Callback cb) void
        +fetchHighestScoreAsync(ScoreEntryCallback cb) void
        +fetchLeaderboardAsync(int limit, LeaderboardCallback cb) void
        +fetchRecentScoresAsync(LeaderboardCallback cb) void
        +fetchScoresAboveAsync(int minValue, LeaderboardCallback cb) void
        +deleteScoreAsync(String scoreId, HealthCallback cb) void
        +escapeJsonString(String input) String$
    }

    class ScoreEntry {
        -String scoreId
        -String playerName
        -int point
        -String createdAt
        +createNew(String playerName, int point) ScoreEntry$
        +getShortDate() String
    }

    class ScoreJsonCodec {
        <<utility>>
        +toCreateRequestJson(ScoreEntry entry) String$
        +fromJsonObject(String json) ScoreEntry$
        +fromJsonArray(String json) List~ScoreEntry~$
    }

    class GameEventBus {
        <<singleton>>
        -GameEventBus instance$
        -SnapshotArray~GameObserver~ observers
        +getInstance() GameEventBus$
        +subscribe(GameObserver observer) void
        +unsubscribe(GameObserver observer) void
        +publish(GameEvent event, Object payload) void
    }

    class GameObserver {
        <<interface>>
        +onGameEvent(GameEvent event, Object payload) void
    }

    class InputCommand {
        <<interface>>
        +execute() boolean
    }

    class ShootCommand {
        +executeAt(float x, float y) boolean
        +execute() boolean
    }

    class ReloadCommand {
        +execute() boolean
    }

    class VfxManager {
        <<object pool>>
        -Pool~Spark~ sparkPool
        -Pool~Disintegration~ disintegrationPool
        -Pool~FloatingText~ textPool
        -Pool~AmbientWisp~ wispPool
        +spawnSparkBurst(...) void
        +spawnDisintegration(...) void
        +spawnFloatingText(...) void
        +triggerLightningFlash(float intensity) void
        +update(float delta, int stageNumber) void
        +renderAmbientWisps(SpriteBatch batch, Texture pixel) void
        +renderGhosts(SpriteBatch batch) void
        +renderAdditiveSparks(SpriteBatch batch, Texture pixel) void
        +renderFloatingTexts(SpriteBatch batch, BitmapFont font) void
        +renderLightningOverlay(SpriteBatch batch, Texture pixel, int stage) void
        +clear() void
    }

    class LoadingScreen {
        -FitViewport viewport
        -Texture background
        -Texture eye
        -Texture eyeball
        -Texture barFrame
        -Texture barFill
        -float elapsed
        +render(float delta) void
        +dispose() void
    }

    class MainMenuScreen {
        -MenuModal activeModal
        -StringBuilder nameBuffer
        -boolean editingName
        -StageSelectOverlay stageSelectOverlay
        -LeaderboardOverlay leaderboardOverlay
        +render(float delta) void
    }

    class GameplayScreen {
        -Player player
        -List~Enemy~ activeEnemies
        -List~WeaponDrop~ activeDrops
        -List~TacticalPickup~ activeTacticalPickups
        -ScreenState screenState
        -ScreenState stateBeforePause
        -float spiritBellTimer
        +resolveShotAt(float worldX, float worldY, int damage) void
        +onGameEvent(GameEvent event, Object payload) void
        +render(float delta) void
    }

    class HudRenderer {
        -HudSkin skin
        -HudSkinFactory.Style skinStyle
        +setSkinStyle(Style style) void
        +toggleSkinStyle() void
        +reset() void
        +showToast(String msg, float duration) void
        +update(float delta) void
        +render(...) void
    }

    class HudSkin {
        <<interface>>
        +update(float delta, float hpRatio) void
        +reset() void
        +drawTopPanel(SpriteBatch batch, Texture pixel) void
        +drawBottomPanel(SpriteBatch batch, Texture pixel) void
        +drawHealthBar(...) void
    }

    class HudSkinFactory {
        <<factory>>
        +create(Style style) HudSkin$
    }

    class KliwonTheme {
        <<utility>>
        +Color RED_VELVET$
        +Color BLEACHED_BONE$
        +Color REAL_BUTTERCREAM$
        +Color AGED_BRASS$
        +Color CHARCOAL_SOOT$
        +Color BTN_RED_VELVET$
        +Color BTN_BUTTERCREAM$
        +Color BTN_AGED_BRASS$
        +Color BTN_CHARCOAL_SOOT$
        +hpColor(float ratio) Color$
    }

    class MenuAnimations {
        <<utility>>
        +popInAlpha(float t, float delay) float$
        +popInOffsetY(float t, float delay, float rise) float$
        +popInScale(float t, float delay) float$
        +isButtonReady(float t, float delay) boolean$
        +hoverScale(float hover) float$
        +gentleSwayAngle(float t, float deg, float halfPeriod) float$
        +gentleFloatOffset(float t, float dist, float halfPeriod) float$
    }

    class PauseOverlay {
        +handleClick(float x, float y) Action
        +render(...) void
    }

    class GameOverOverlay {
        +isRestartClicked(float x, float y) boolean
        +isMenuClicked(float x, float y) boolean
        +render(...) void
    }

    class DebugOverlayRenderer {
        -ShapeRenderer shapes
        +toggle() void
        +render(...) void
        +dispose() void
    }

    class UiButton {
        -Rectangle bounds
        -Color baseColor
        +updateHover(float x, float y) boolean
        +contains(float x, float y) boolean
        +render(SpriteBatch batch, Texture pixel, BitmapFont font) void
    }

    class VictoryScreen {
        -String playerName
        -int finalScore
        -int finalBestCombo
        -List leaderboardSnapshot
        +render(float delta) void
    }

    Main *-- ScoreBackendClient
    Main *-- AudioManager
    Main ..> AssetLoader : loads and disposes
    AssetLoader *-- VisualEffectsAssets
    GameManager *-- StageSnapshot : captures and restores
    SaveManager o-- SaveStorage
    SaveStorage <|.. PreferencesSaveStorage

    GameEventBus o-- "*" GameObserver
    GameObserver <|.. AudioManager
    GameObserver <|.. ComboTracker
    GameObserver <|.. GameplayScreen
    GameObserver <|.. HudRenderer

    InputCommand <|.. ShootCommand
    InputCommand <|.. ReloadCommand

    MainMenuScreen *-- StageSelectOverlay
    MainMenuScreen *-- LeaderboardOverlay
    MainMenuScreen ..> MenuAnimations
    MainMenuScreen ..> KliwonTheme
    StageSelectOverlay ..> UiButton
    LeaderboardOverlay ..> UiButton

    GameplayScreen *-- HudRenderer
    HudRenderer o-- HudSkin
    HudSkinFactory ..> HudSkin : creates
    HudSkinFactory ..> KliwonTheme
    GameplayScreen *-- PauseOverlay
    GameplayScreen *-- GameOverOverlay
    GameplayScreen *-- DebugOverlayRenderer
    GameplayScreen *-- VfxManager
    GameplayScreen *-- ComboTracker
    GameplayScreen ..> ShootCommand
    GameplayScreen ..> ReloadCommand
    VictoryScreen ..> ScoreBackendClient
    VictoryScreen ..> SaveManager
    LeaderboardOverlay ..> ScoreBackendClient
    ScoreBackendClient ..> ScoreJsonCodec
    ScoreBackendClient ..> ScoreEntry
```

---

### 3.3 UML Sequence Diagram — Shooting, Pickups & Combo Ordering

```mermaid
sequenceDiagram
    actor User as Player Input
    participant GS as GameplayScreen
    participant SC as ShootCommand
    participant PL as Player
    participant WP as Weapon (Active)
    participant EN as Enemy
    participant EB as GameEventBus
    participant CT as ComboTracker
    participant AM as AudioManager
    participant HUD as HudRenderer

    User->>GS: Left Mouse Click (worldX, worldY)
    GS->>AM: setShotContext(worldX, specialActive) & setComboStreak(streak)
    GS->>SC: executeAt(worldX, worldY)
    SC->>PL: getWeapon().shoot()
    PL->>WP: ReadyState.onShoot(weapon)
    WP->>WP: consumeBullet()
    WP->>EB: publish(PLAYER_SHOT / AMMO_CHANGED)
    EB->>AM: playSpatial(shoot.wav, pan, pitch)
    EB->>HUD: muzzleFlashTimer = 0.08s
    opt currentAmmo == 0
        WP->>WP: enterReloadState() (0.5s)
        WP->>EB: publish(RELOAD_STARTED)
        EB->>AM: playCenter(reload.wav)
    end
    SC->>GS: resolveShotAt(worldX, worldY, weapon.getShotDamage())

    alt Shot hits WeaponDrop (Special Gun)
        GS->>PL: equipTemporaryWeapon(SacredRevolverWeapon, 5.0s)
        GS->>EB: publish(SHOT_HIT, drop)
        EB->>CT: streak++
        EB->>HUD: hitmarker + 5.0s Special Gun bar
    else Shot hits TacticalPickup (Medkit / Adderall)
        GS->>PL: heal(+25 HP) or spiritBellTimer = 4.5s
        GS->>EB: publish(TACTICAL_PICKUP_COLLECTED) & publish(SHOT_HIT, relic)
        EB->>AM: playCenter(pickup_equip.wav)
    else Shot hits closest overlapping Enemy
        GS->>EN: takeShot(damage)
        EN->>EN: currentHp = max(0, currentHp - damage)
        EN->>EB: publish(SHOT_HIT, this)
        EB->>CT: streak++ (updates tier BEFORE ENEMY_KILLED)
        EB->>AM: skip monster_hit if isDead(), else playSpatial(monster_hit.wav)
        EB->>HUD: gold X hitmarker
        opt isDead()
            EN->>EB: publish(ENEMY_KILLED, this)
            EB->>GS: applyMultiplier(score), spawn Disintegration/Ash/Popup, roll WeaponDrop/TacticalPickup
            EB->>AM: playSpatial(monster_dead.wav)
        end
    else Shot misses all targets
        GS->>EB: publish(SHOT_MISSED)
        EB->>CT: streak = 0
    end
```

---

### 3.4 UML State Diagram — Weapon Reload, Screen Flow & Stage Intro Protection

```mermaid
stateDiagram-v2
    [*] --> STAGE_INTRO : loadStage() (fresh or retry)

    state STAGE_INTRO {
        [*] --> LevelBanner : 0.0s..1.5s (LEVEL X)
        LevelBanner --> WarningBanner : 1.5s..3.0s (THE GHOSTS ARE COMING)
        LevelBanner --> Countdown : SPACE / ENTER (after 0.2s guard)
        WarningBanner --> Countdown : 3.0s or SPACE / ENTER
        Countdown : 3.0s..6.0s (3..2..1 + chimes, unskippable)
    }

    STAGE_INTRO --> PLAYING : 6.0s -> spawn first enemy + STAGE_STARTED
    STAGE_INTRO --> PAUSED : ESC (saves stateBeforePause = STAGE_INTRO)
    PLAYING --> PAUSED : ESC (saves stateBeforePause = PLAYING)
    PAUSED --> STAGE_INTRO : Resume (when paused from intro)
    PAUSED --> PLAYING : Resume (when paused from gameplay)
    PAUSED --> STAGE_INTRO : Restart Stage (Memento rollback)
    PLAYING --> STAGE_CLEAR : all enemies defeated + bonuses + auto-save
    STAGE_CLEAR --> STAGE_INTRO : Stage 1..2 -> Stage + 1
    STAGE_CLEAR --> VictoryScreen : Stage 3 cleared -> fade transition
    PLAYING --> GAME_OVER : Player HP == 0
    GAME_OVER --> STAGE_INTRO : Restart Stage (Memento rollback)
```

---

### 3.5 Implemented Repository, Source & Assets Structure

```text
FINPRO-OOP-2026-GroupD/
├── backend/                                             # Standalone Spring Boot 4.1.1 (Java 17) + PostgreSQL Scoring Backend
│   ├── build.gradle, settings.gradle, Dockerfile        # Independent Gradle 9.7.1 build + Railway Docker deployment
│   ├── gradlew, gradlew.bat, gradle/wrapper/            # Self-contained Gradle wrapper for backend
│   ├── KLIWON_Scores_API.postman_collection.json        # Ready-to-import 10-request Postman collection
│   └── src/
│       ├── main/java/com/groupd/backend/
│       │   ├── BackendApplication.java                  # Spring Boot entry point (port 8080)
│       │   ├── controller/HealthController.java         # GET /api/health
│       │   ├── controller/ScoreController.java          # POST/GET/DELETE /api/scores/* REST controller
│       │   ├── model/Score.java                         # JPA entity mapped to PostgreSQL kliwon_scores table
│       │   ├── repository/ScoreRepository.java          # Spring Data JPA queries (leaderboard, highest, recent, above)
│       │   └── service/ScoreService.java                # Payload validation & score persistence service
│       ├── main/resources/application.properties.example # Template PostgreSQL/NeonDB config (application.properties gitignored)
│       └── test/java/com/groupd/backend/BackendApplicationTests.java
├── assets/
│   ├── assets.txt                                       # Auto-generated at Gradle execution time (72 entries)
│   ├── fonts/
│   │   ├── poster.ttf                                   # Source Cutive Mono poster typeface (specified team font)
│   │   ├── poster.fnt, poster.png                       # Unified 80px (1024x512) mipmapped BMFont atlas baked from poster.ttf powering ALL 5 game fonts
│   │   └── cutive_mono.fnt, cutive_mono.png             # 48px Cutive Mono fallback atlas (+ legacy font files retained on disk)
│   ├── sfx/
│   │   ├── shoot.wav, monster_hit.wav, monster_dead.wav # Core spatial combat SFX
│   │   ├── player_hit1.wav, hit2.wav, player_dead.wav   # Player damage/death SFX
│   │   ├── reload.wav, empty_click.wav
│   │   ├── countdown_tick.wav, countdown_go.wav
│   │   ├── pickup_drop.wav, pickup_equip.wav, ui_click.wav
│   │   ├── bgm_main_menu.wav                            # Looping Main Menu BGM track
│   │   ├── bgm_night.wav                                # Looping battle BGM track (Stages 1-3)
│   │   └── stage_clear.wav                              # Looping Stage Clear & Victory music track
│   ├── sprites/
│   │   ├── backdrops/ (gameplay_bg.png, sky.png, ground.png) # Haunted photo arena backdrop + pixel-art fallbacks
│   │   ├── enemies/ (kuntilanak.png, kuyang.png, pocong.png, genderuwo.png + legacy fallbacks)
│   │   ├── items/ (special_gun.png, medkit.png, adderal.png + legacy fallbacks weapon_drop.png, holy_talisman.png, spirit_bell.png)
│   │   └── ui/ (ammo.png, crosshair.png, bullet_full.png, special_bullet_full.png, bullet_empty.png, heart.png, warning_ring.png, gold_ring.png, white_pixel.png) # Includes mipmapped ammo-box emblem (73x66) & hollow-outline tactical bullet icons (64x148 / 72x148)
│   └── ui/
│       ├── hud/ (heart.png, hp_frame.png, hp_fill.png, label_paper.png, stitched_panel.png) # Painted horror HUD chrome
│       ├── loading/ (loading_bg.png, eye_frame.png, eyeball.png, loading_bar_frame.png, loading_bar_fill.png) # Animated ritual loading screen
│       ├── menu/ (bg.png, logo.png, file.png, play.png, exit.png, portrait.png, ghost.png, mystery.png) # 8 layered mipmapped analog-horror dossier menu assets
│       └── overlays/ (clipboard.png, paper_board.png)   # Pause clipboard & dossier board textures
├── core/src/
│   ├── main/java/com/groupd/frontend/
│   │   ├── Main.java                                    # Extends Game; SpriteBatch, AudioManager, ScoreBackendClient, DPI-safe fade transitions
│   │   ├── config/
│   │   │   └── GameConfig.java                          # Viewport, Air/Ground zones, weapons, pickups, enemy stats & bonus constants
│   │   ├── core/
│   │   │   ├── AssetLoader.java                         # Singleton loading sprites, custom mipmapped poster font, 13 SFX, 3 BGM, cursor & VFX assets
│   │   │   ├── AudioManager.java                        # Observer playing spatial/pitch-varied SFX & BGM with persisted mute/SFX/BGM volumes
│   │   │   ├── ComboTracker.java                        # Observer tracking hit streaks (5+ -> 1.5x, 10+ -> 2.0x, 20+ -> 3.0x) & best streak
│   │   │   ├── GameManager.java                         # Singleton holding stage, score, accuracy, kills, bestCombo & Memento StageSnapshot
│   │   │   ├── StageSnapshot.java                       # Immutable Memento for rollback on stage retry
│   │   │   ├── SaveManager.java                         # Singleton: auto-save, highestStageUnlocked, audio prefs, playerName, Top-5 leaderboard
│   │   │   ├── SaveStorage.java                         # Persistence abstraction interface (int, boolean, String, float)
│   │   │   ├── PreferencesSaveStorage.java              # LibGDX Preferences ("kliwon_groupd_save_v1") backend
│   │   │   └── VisualEffectsAssets.java                 # GLSL hit-flash & pixel-dissolve shaders + 512x512 tight flashlight vignette & mist
│   │   ├── entity/
│   │   │   ├── enemy/
│   │   │   │   ├── Enemy.java                           # Abstract base: HP, hitTimer, zone clamping, GLSL flash, procedural anims, danger cues
│   │   │   │   ├── AirEnemy.java                        # Abstract Air-zone enemy (strictly bound to AIR_ZONE)
│   │   │   │   ├── GroundEnemy.java                     # Abstract Ground-zone enemy (strictly bound to GROUND_ZONE)
│   │   │   │   ├── EnemyType.java                       # Enum: 4 folklore archetypes (Flying/Ground Normal & Elite)
│   │   │   │   ├── FlyingNormalEnemy.java               # Kuntilanak: Air, 3 HP, 2.5s, 240 px/s, 15 dmg, 100 pts, Swoop or Vertical
│   │   │   │   ├── FlyingGlassCannonEnemy.java          # Kuyang: Air, 3 HP, 1.7s, 360 px/s (1.5x), 20 dmg, 200 pts, H or V
│   │   │   │   ├── GroundNormalEnemy.java               # Pocong: Ground, 4 HP, 2.5s, 215 px/s, 15 dmg, 120 pts, Hopping arc
│   │   │   │   ├── GroundTankEnemy.java                 # Genderuwo: Ground, 6 HP, 4.2s, 64.5 px/s (0.3x), 30 dmg, 300 pts, H only
│   │   │   │   └── movement/
│   │   │   │       ├── MovementStrategy.java            # Strategy Pattern interface
│   │   │   │       ├── HorizontalMovementStrategy.java  # Clamped horizontal patrol + direction reversal
│   │   │   │       ├── VerticalMovementStrategy.java    # Clamped vertical bounce inside AIR_ZONE
│   │   │   │       ├── HoppingHorizontalStrategy.java   # Pocong parabolic ground hopping inside GROUND_ZONE
│   │   │   │       └── SineWaveHorizontalStrategy.java  # Kuntilanak smooth air swooping inside AIR_ZONE
│   │   │   ├── item/
│   │   │   │   ├── WeaponDrop.java                      # Aspect-preserving 76px shootable Special Gun drop (special_gun.png, 6.5s lifetime, 5.0s weapon duration)
│   │   │   │   └── TacticalPickup.java                  # Aspect-preserving 78px shootable Medkit (+25 HP, medkit.png) & Adderall (4.5s time-slow, adderal.png)
│   │   │   └── player/
│   │   │       ├── Player.java                          # 100 HP, heal(), default pistol, 5.0s temporary weapon & safe revert
│   │   │       ├── Weapon.java                          # Exorcist Pistol: 15 rounds, 1 dmg, 0.5s reload via WeaponState
│   │   │       ├── SacredRevolverWeapon.java            # Subclass: 8 rounds, 2 dmg, 0.5s reload
│   │   │       └── state/
│   │   │           ├── WeaponState.java                 # State Pattern interface
│   │   │           ├── ReadyState.java                  # Fires, auto-reloads at 0, blocks manual reload at maxAmmo
│   │   │           └── ReloadingState.java              # Ticks 0.5s reload timer, emits dry-fire event if clicked mid-reload
│   │   ├── factory/
│   │   │   ├── EnemyFactory.java                        # Spawns all 4 folklore enemies with tailored strategies
│   │   │   ├── StageWaveGenerator.java                  # Generates Stages 1-3 StageDefinition queues
│   │   │   ├── WeaponDropFactory.java                   # 10% Special Gun roll & deterministic drop creation
│   │   │   └── TacticalPickupFactory.java               # 8% Medkit / Adderall tactical pickup roll
│   │   ├── input/
│   │   │   ├── InputCommand.java                        # Command Pattern interface
│   │   │   ├── ShootCommand.java                        # Reusable LMB command (executeAt) + ShotResolver interface
│   │   │   └── ReloadCommand.java                       # Reusable R / RMB manual reload command
│   │   ├── network/
│   │   │   ├── ScoreEntry.java                          # Immutable score DTO matching Spring Boot Score JSON 1-to-1
│   │   │   ├── ScoreJsonCodec.java                      # Reflection-free LibGDX JsonReader/JsonWriter codec for /api/scores
│   │   │   └── ScoreBackendClient.java                  # Async HTTP client (/api/health, /api/scores/*, Railway default URL, offline fallback)
│   │   ├── observer/
│   │   │   ├── GameEvent.java                           # 24 domain events (combat, pickups, countdown, bonuses, UI)
│   │   │   ├── GameObserver.java                        # Observer Pattern interface
│   │   │   └── GameEventBus.java                        # Zero-GC SnapshotArray Event Bus with try/finally dispatch safety
│   │   └── screen/
│   │       ├── LoadingScreen.java                       # Animated ritual intro screen (tracking eyeball, painted progress bar, Cutive Mono captions, fade-to-menu)
│   │       ├── MainMenuScreen.java                      # 8-layer analog-horror dossier menu, MenuAnimations choreography, Cutive Mono NAME:, diegetic hotspots
│   │       ├── GameplayScreen.java                      # Arena loop, decoupled camera shake, hitstop, torn-parchment intro/clear banners, pickups, bonuses
│   │       ├── ui/
│   │       │   ├── KliwonTheme.java                     # Centralized 5-swatch Colorways palette (Red Velvet, Bleached Bone, Buttercream, Aged Brass, Charcoal Soot) & button tints
│   │       │   ├── MenuAnimations.java                  # Zero-GC staggered pop-in, button guard, 1.07x hover, gentle sway & polaroid float
│   │       │   ├── HudSkin.java                         # Strategy interface for swappable HUD chrome & health-bar skins
│   │       │   ├── HudSkinFactory.java                  # Factory producing KLIWON (delayed-drain HP trail) & CLASSIC HUD skins
│   │       │   ├── UiButton.java                        # Shared zero-allocation torn-paper UI button (label_paper.png with shadow & hover lift)
│   │       │   ├── HudRenderer.java                     # Open floating torn-paper HUD, poster font badges, painted HP/heart + delayed-drain trail, stitched weapon (with Special Gun icon) & ammo (ammo.png + RE4 bullets) panels, muzzle glow
│   │       │   ├── PauseOverlay.java                    # ESC pause modal natively on clipboard.png (unobstructed clip, no heading text) with torn-paper buttons & SFX/BGM volume cyclers
│   │       │   ├── GameOverOverlay.java                 # Defeat modal natively on paper_board.png with torn-paper Restart & Main Menu buttons
│   │       │   ├── StageSelectOverlay.java              # Confidential Case Files modal natively on paper_board.png: New Game, Continue & unlocked Stages 1-3
│   │       │   ├── LeaderboardOverlay.java              # Hall of Exorcists typewriter ledger natively on paper_board.png with editable Name & Top-5 scores
│   │       │   ├── DebugOverlayRenderer.java            # F3 live zones, live hitboxes, FPS, draw calls & VFX pool telemetry
│   │       │   └── VictoryScreen.java                   # Snapshotted stats + Best Combo + Top-5 paper_board.png ledger + backend sync
│   │       └── vfx/
│   │           └── VfxManager.java                      # Pooled Sparks, Disintegrations, FloatingTexts, AmbientWisps & storm lightning
│   └── test/java/com/groupd/frontend/
│       └── GameVerificationRunner.java                  # 10 automated behavioral verification suites (.\gradlew.bat core:verifyMechanics)
└── lwjgl3/
    ├── icons/ (logo.png, logo.ico, logo.icns)           # Branded KLIWON packaging icons
    └── src/main/
        ├── java/com/groupd/frontend/lwjgl3/
        │   ├── Lwjgl3Launcher.java                      # Desktop entry: "KLIWON - OOP Group D", 1280x720, VSync, kliwon16..128 icons
        │   └── StartupHelper.java                       # Cross-platform JVM startup helper
        └── resources/ (kliwon16.png, kliwon32.png, kliwon64.png, kliwon128.png)
```

---

## 4. Detailed Feature & Behavioral Specifications (Exact Code Values)

### 4.1 Screen Partitioning: Air Zone vs. Ground Zone
The stage viewport (`1280 × 720` virtual resolution using LibGDX `FitViewport`) is divided at `HORIZON_Y = 350f` into two strict, non-overlapping bounding rectangles defined in `GameConfig`:
- **Air (Sky) Zone (`AIR_ZONE`)**: `x: 20..1260`, `y: 360..660` (`1240 × 300` px).
  - Only `FlyingNormalEnemy` (*Kuntilanak*) and `FlyingGlassCannonEnemy` (*Kuyang*) spawn and move inside `AIR_ZONE`.
  - `VerticalMovementStrategy` and `SineWaveHorizontalStrategy` clamp strictly inside `AIR_ZONE`, and `Enemy.clampInsideZone()` runs every frame after movement so flying spirits never cross into `GROUND_ZONE`.
- **Ground Zone (`GROUND_ZONE`)**: `x: 20..1260`, `y: 50..340` (`1240 × 290` px).
  - Only `GroundNormalEnemy` (*Pocong*) and `GroundTankEnemy` (*Genderuwo*) spawn and move inside `GROUND_ZONE`.
  - `HoppingHorizontalStrategy` (*Pocong* hop arc) and `HorizontalMovementStrategy` (*Genderuwo*) clamp strictly inside `GROUND_ZONE` and report `"HORIZONTAL"`.
- A seamless scrolling procedural mist strip (`VisualEffectsAssets.horizonMist`) drifts across `HORIZON_Y` to soften the Air/Ground horizon visually.

### 4.2 Enemy Behavioral Matrix (Exact `GameConfig` Values)

| Enemy Type | Spawn Zone | Base Size (px) | HP (Dmg) | Hit Timer | Movement Pattern | Effective Speed | Attack Dmg | Score |
| :--- | :--- | :---: | :---: | :---: | :--- | :--- | :---: | :---: |
| **Flying Normal** (*Kuntilanak*) | Air Zone | `98 × 178` | `3` | `2.5s` | Air Swoop (`SineWaveHorizontalStrategy`) **OR** Vertical | `240 px/s` ($1.0\times$ air) | `15` | `100` |
| **Flying Glasscannon** (*Kuyang*) | Air Zone | `86 × 150` | `3` | `1.7s` | Purely Horizontal **OR** Vertical (random on spawn) | `360 px/s` ($1.5\times$ air) | `20` | `200` |
| **Ground Normal** (*Pocong*) | Ground Zone | `52 × 172` | `4` | `2.5s` | Ground Hopping (`HoppingHorizontalStrategy`) | `215 px/s` ($1.0\times$ ground) | `15` | `120` |
| **Ground Tank** (*Genderuwo*) | Ground Zone | `128 × 196` | `6` | `4.2s` | Strictly Horizontal (Left $\leftrightarrow$ Right) | `64.5 px/s` ($0.3\times$ ground) | `30` | `300` |

### 4.3 Consistent Sizing, Grounded Horror Animations & Disintegration
- **Consistent 1.0x Sizing & Grounded Horror Motion (`Enemy.java`, `VfxManager.java`)**:
  - `getApproachScale()` stays consistently `1.0f` for predictable hitbox accuracy, while `render()` uses eerie fade-in materialization (`0.94 -> 1.0` scale settle), crisp horizontal micro-recoil shudder on hit, GLSL pure-white hit-flash (`u_flash`), `flipX` facing, restrained eerie levitation/stride, and spectral low-HP flicker at `1 HP`.
  - Defeated enemies crumble in place as a **pure all-black silhouette** (`vec4(0.0, 0.0, 0.0, alpha)`) via a streamlined GLSL pixel-dissolve `disintegrateShader` (`u_progress`, `u_seed`), with the shader bound once around the disintegration loop (flushing per instance) while shedding pure-black soot flecks (`VfxManager.spawnDisintegration`).
  - During the final `35%` (`getApproachProgress() >= 0.65f`) of an enemy's hit timer, an additive pulsing red warning halo and compact under-ghost strike danger bar appear; in the final `0.40s`, a restrained `1.0 -> 1.06` ominous lean + micro-tremor telegraphs the imminent strike.
- **"Hit Player" & Game Over**:
  - Reaching `currentHitTimer <= 0` deals `attackDamage`, adds squared-trauma camera shake (`trauma * trauma * 14f`), flashes the red HUD damage vignette (`0.35s`), resets `ComboTracker`, and resets `currentHitTimer = maxHitTimer`.
  - Reaching `0 HP` transitions to `ScreenState.GAME_OVER` and commits the best score. Choosing **Restart Stage** restores the stage-entry `StageSnapshot` Memento (preventing restart score-farming); choosing **Main Menu** records the ended run to the local Top-5 leaderboard.

### 4.4 Player, Weapons, Shootable Sacred Relics & Combo Scoring
- **Player Health**: `PLAYER_MAX_HP = 100`, with `heal(int amount)` clamped cleanly to `maxHp`.
- **Original Weapon (`Exorcist Pistol`)**: `15` rounds, `1` damage/shot, `0.5s` reload cooldown (auto-reloads at `0`, manual reload on `R` or **Right-Click** when `< maxAmmo`; blocked at full ammo with toast + dry-fire click; clicking mid-reload emits `SHOT_BLOCKED_RELOADING`).
- **Shot Priority (`GameplayScreen.resolveShotAt`)**:
  1. Active `WeaponDrop` pickups (`Sacred Revolver`).
  2. Active `TacticalPickup` relics (`Holy Talisman` / `Spirit Bell`).
  3. Closest overlapping enemy (highest `getApproachProgress()`).
- **Shootable Survival-Horror Pickups**:
  - **Special Gun (`WeaponDrop` / `WeaponDropFactory` / `sprites/items/special_gun.png`)**: `10%` drop chance on enemy kills. Aspect-preserving `76px` max-dimension bobbing pickup (`6.5s` lifetime, `82×90` trimmed artwork). Shooting equips `SacredRevolverWeapon` (`"Special Gun"`, `8` rounds, `2` dmg/shot, `5.0s` timer), displays `special_gun.png` inside the bottom-left HUD panel while active, and cleanly reverts to the default pistol on expiration.
  - **Medkit (`TacticalPickup.Kind.HOLY_TALISMAN` / `sprites/items/medkit.png`)**: Aspect-preserving `78px` max-dimension pickup (`7.0s` lifetime, `93×68` trimmed First Aid Kit); restores `+25 HP` (or `+100` bonus score if already at full HP).
  - **Adderall (`TacticalPickup.Kind.SPIRIT_BELL` / `sprites/items/adderal.png`)**: Aspect-preserving `78px` max-dimension pickup (`7.0s` lifetime, `96×73` trimmed stimulant ampoule tray); slows all enemy movement and strike timers to `45%` speed (`SPIRIT_BELL_TIME_SCALE = 0.45f`) for `4.5s` with a dedicated cyan `ADDERALL: TIME SLOW` HUD countdown bar and subtle screen tint.
- **Combo Multipliers (`ComboTracker`) & Exact Event Ordering**:
  - `Enemy.takeShot(damage)` updates HP first, publishes `SHOT_HIT` (so `ComboTracker` increments streak *before* `ENEMY_KILLED` while `AudioManager` sees `isDead() == true` and skips `monster_hit.wav`), and then publishes `ENEMY_KILLED`.
  - Multiplier tiers: `5+` hits → `1.5x`, `10+` hits → `2.0x`, `20+` hits → `3.0x`. Combo carries cleanly across stage advances and resets on `SHOT_MISSED`, `PLAYER_DAMAGED`, `PLAYER_DIED`, or stage retry.

### 4.5 3-Stage Campaign, Protected Stage Intro & Stage Clear Bonuses
- **Protected Stage Intro & Torn-Parchment Banners (`GameplayScreen.ScreenState.STAGE_INTRO` / `STAGE_CLEAR`)**:
  - Every stage entry (Stages 1–3 and retries) starts at `introElapsed = 0f`: `LEVEL X` (`1.5s`) → `THE GHOSTS ARE COMING` (`1.5s`) → mandatory `3..2..1` countdown (`3.0s`) with rising `countdown_tick.wav` chimes and `countdown_go.wav` on `STAGE_STARTED`, presented on a centered weathered torn-parchment dossier banner (`label_paper.png`, `820×210`) over a soft dark charcoal veil with `sineOut` entrance, `pow3Out` countdown scale pop, unified `poster.ttf` Charcoal Soot / Red Velvet headings, aged brass divider rule, and typewriter subtitles.
  - Left-clicking never skips the intro; pressing `SPACE` or `ENTER` during the banners (after a `0.2s` guard) jumps straight to `3..2..1`, never skipping the 3-second countdown itself.
  - Pausing (`ESC`) during `STAGE_INTRO` saves `stateBeforePause = STAGE_INTRO` and resumes back into the intro rather than skipping it.
- **Stage Clear Bonuses**: Clearing any stage displays a matching `2.6s` weathered torn-parchment celebration banner (`840×214`, Aged Brass `poster.ttf` title + Red Velvet bonus & Aged Brass auto-save lines), awards `+300` **No Damage** bonus (if unharmed) and `+200` **Sharp Aim** bonus (if `>= 5` shots and `>= 70%` stage accuracy), commits best score, and auto-saves/unlocks `stageNumber + 1`.

| Stage | In-Game Title | Total Enemies | Exact Composition | Max Concurrent | Spawn Interval |
| :---: | :--- | :---: | :--- | :---: | :---: |
| **1** | `STAGE 1: HAUNTED COURTYARD` | `28` | `14` Flying Normal + `14` Ground Normal (`100%` normal) | `3` | `1.90s` |
| **2** | `STAGE 2: NIGHT OF TERROR` | `32` | `12` Flying Normal + `12` Ground Normal (`75%`) + `4` Glasscannon + `4` Tank (`25%`) | `4` | `1.65s` |
| **3** | `STAGE 3: ELITE SWARM` *(Final)* | `40` | `15` Glasscannon + `15` Tank (`30` elite) + `5` Flying Normal + `5` Ground Normal (`10` normal) — **exact 3:1 ratio** | `4` | `1.45s` |

### 4.6 Visual, Audio, Camera & Zero-GC Architecture
- **Rendering & Camera Hygiene**:
  - `GameplayScreen` applies squared-trauma camera shake *only* to world-space layers (with `16px` backdrop/mist overscan so shaking never reveals dark gaps), clamps the procedural night flashlight overlay center to world bounds, and restores canonical unshaken camera coordinates before drawing HUD/overlays and before every `viewport.unproject(mouseWorld)`.
  - `Main.render()` draws smooth `~0.28s` fade-to-black transitions using full physical backbuffer `glViewport`, clean shader/blend state, and `viewport.apply()` per screen, with zero 1-frame transition flickers.
  - Legacy pixel-art fallback sprites use `TextureFilter.Nearest`; smooth glow rings/crosshair use `Linear`; the unified `80px` `poster.fnt` (`Cutive Mono`) font atlas, the 8 layered menu PNGs, 5 loading PNGs, 4 painted ghost sprites, `gameplay_bg.png`, painted HUD/overlay art, the 4 survival-horror ammo/pickup sprites (`ammo.png`, `special_gun.png`, `medkit.png`, `adderal.png`), and the hollow-outline tactical bullet icons (`bullet_full.png`, `bullet_empty.png`, `special_bullet_full.png`) use `MipMapLinearLinear` trilinear mipmapping.
- **Spatial Audio & Looping BGM (`AudioManager`)**:
  - Maps world X across `[-0.85, +0.85]` stereo pan, applies `±0.07` pitch variation, deeper `0.78f` pitch for `SacredRevolverWeapon`, combo-escalating hit pitch (`+0.03` per streak up to `10`), plays consolidated `reload.wav` on `RELOAD_STARTED`/`WEAPON_EXPIRED`, and streams **3 looping BGM tracks** via `AudioManager.MusicTrack`: `MAIN_MENU` (`bgm_main_menu.wav`), `NIGHT` (`bgm_night.wav` on Stages 1–3), and `STAGE_CLEAR` (`stage_clear.wav` on `STAGE_CLEARED`, `GAME_WON`, and `VictoryScreen`).
- **Zero-GC Runtime**: Pooled `Spark`/`Disintegration`/`FloatingText`/`AmbientWisp` in `VfxManager`, `SnapshotArray` in `GameEventBus`, reusable `ShootCommand`/`ReloadCommand`, hoisted `private static final Color` constants across all UI overlays, and explicit `GameManager.commitBestScore()` at stage/run boundaries (zero mid-combat disk flushes).

### 4.7 Menus, Controls, Stage Select, Leaderboard & Persistence
- **Controls**: `[LMB]` Shoot, `[RMB / R]` Manual 0.5s Reload, `[ESC]` Pause / Resume (or Close Modal), `[M]` Mute Toggle (all screens), `[F3]` Live Debug Overlay, `[SPACE / ENTER]` Jump intro banners to `3..2..1` / Quick Restart on Game Over.
- **Persistent Storage (`PreferencesSaveStorage` — `"kliwon_groupd_save_v1"`)**: Stores `has_save`, `last_stage`, `highest_stage` (preserved across New Game), `best_score`, `audio_muted`, `sfx_volume`, `bgm_volume`, `player_name`, and serialized `leaderboard_v1` (Top 5 runs).
- **Launch Flow**: `LoadingScreen` (animated tracking eyeball + painted ritual progress bar + `Cutive Mono` captions + `0.55s` fade-to-black) → `MainMenuScreen` → `GameplayScreen` → `VictoryScreen`.
- **Main Menu (`MainMenuScreen` — 8-Layer Choreographed Analog-Horror Dossier `assets/ui/menu/*.png`)**:
  1. **Staggered Choreography & Opposing Parallax (`MenuAnimations`)**: `bg.png` (`-5px`), `logo.png` (`0.05s` pop-in + breathing crimson eye), `portrait.png` (`0.20s` pop-in + `gentleSway(±0.8°, 2.8s)` + `-4px` left parallax), `file.png` (`0.28s` pop-in), `ghost.png` (`+5°` tilt, `0.42s` pop-in + `gentleFloat`), `mystery.png` (`-7°` tilt, `0.55s` pop-in + `gentleFloat` + `+8px` right parallax), `play.png` (`0.60s`), and `exit.png` (`0.73s`, click-guarded until pop-in completes).
  2. **`NAME: ________` Line (on `file.png`, `Cutive Mono` Typewriter Font)**: Click directly on the confidential folder's dotted rule to edit the Exorcist's player name (`1–14` sanitized chars, `"YOUR NAME"` muted placeholder when empty, `KliwonTheme.INK` sepia ink, `[ENTER]` / `[ESC]` / click-away saves).
  3. **`play.png` Taped Strip**: Smooth `1.07x` hover lift, `+1.15°` tilt, and separating drop shadow; launches Stage 1 immediately when no later-stage save exists, or opens **Confidential Case Files (`StageSelectOverlay`)** with **New Game (Stage 1)**, **Continue (Stage X)**, and unlocked **Stages 1–3**.
  4. **`exit.png` Taped Strip**: Smooth `1.07x` hover lift with crimson shift + intensified pentagram & red-eye glow; commits any name edit and plays a **`0.40s` fade-to-black curtain** before exiting.
  5. **`CONFIDENTIAL` Red Stamp (on `file.png`)**: Opens **Confidential Case Files (`StageSelectOverlay`)** anytime for Stage Select, New Game, or Continue.
  6. **`portrait.png` (Left Framed Portrait)**: Subtle hover lift & starburst shimmer; opens **Hall of Exorcists (`LeaderboardOverlay`)** synced with the inline `NAME:` field.
  7. **`ghost.png` (`WHO IS SHE?!`) & `mystery.png` (`WHY?!`)**: Independent tilted detective Polaroids with rose-eye crimson pulse; click to inspect cycling analog-horror folklore case evidence notes with a crimson flicker.
- **Victory Screen (`VictoryScreen`) & Cloud Scoring Backend (`backend/`)**: Snapshots final Score, Ghosts Banished, Accuracy %, **Best Combo**, and All-Time Best on construction (no zero-flash during fade-out), records the run locally, asynchronously posts `{"playerName":"...","point":...}` to the hosted Spring Boot + Neon PostgreSQL backend (`POST /api/scores`, Railway URL in `GameConfig.DEFAULT_BACKEND_URL`, overridable via `-Dkliwon.backend.url=...`), and refreshes the Top-5 Cloud Hall of Exorcists (`GET /api/scores/leaderboard?limit=5`) with instant local offline fallback. `GameplayScreen` also submits non-victory runs once on defeat/exit, and `LeaderboardOverlay` fetches live cloud Top-5 entries on open.

---

## 5. Development Phases & Implementation Status

The project follows **6 dependency-ordered phases** aligned with the 4-member team structure:

### 5.1 Phase Dependency Flow

```mermaid
flowchart LR
    P1["Phase 1: Core Engine & Zone Foundation"]
    P2["Phase 2: Player, Weapons & Relics"]
    P3["Phase 3: Enemy AI & Movement Strategies"]
    P4["Phase 4: Stages 1-3, Persistence & Menus"]
    P5["Phase 5: HUD, Shaders, Audio, VFX & Backend"]
    P6["Phase 6: 10-Suite Verification & Packaging"]

    P1 --> P2
    P1 --> P3
    P2 --> P4
    P3 --> P4
    P4 --> P5
    P5 --> P6
```

### 5.2 Phase Breakdown & Current Status

| Phase | Scope & Deliverables | Current Status |
| :--- | :--- | :---: |
| **Phase 1: Core Engine & Zone Foundation** | `Lwjgl3Launcher` (`1280×720`, branded `kliwon16..128` icons), `Main` (fade transitions), `GameConfig`, `GameManager` + `StageSnapshot` Memento, `ComboTracker`, `AssetLoader`, `GameEventBus` (`SnapshotArray` + `try/finally`), `SaveStorage`. | **Implemented & Polished** |
| **Phase 2: Player, Weapons & Sacred Relics** | `Player` (`100` HP, `heal()`, `5.0s` special weapon timer), `Weapon` (`15` rounds, `0.5s` reload via `ReadyState`/`ReloadingState`), `SacredRevolverWeapon` (`8` rounds, `2` dmg), `WeaponDrop` & `WeaponDropFactory`, `TacticalPickup` (`Holy Talisman`, `Spirit Bell`) & `TacticalPickupFactory`, reusable `ShootCommand` & `ReloadCommand`. | **Implemented & Polished** |
| **Phase 3: Enemy AI & Movement Strategies** | `Enemy`, `AirEnemy`, `GroundEnemy`, 4 `MovementStrategy` implementations (`Horizontal`, `Vertical`, `HoppingHorizontal`, `SineWaveHorizontal`), 4 folklore enemies (*Kuntilanak*, *Kuyang*, *Pocong*, *Genderuwo*), `EnemyFactory`. | **Implemented & Polished** |
| **Phase 4: Stages 1–3, Persistence & Menus** | `StageWaveGenerator` (Stages 1–3, culminating in the exact `3:1` Stage 3 Elite Swarm), protected full stage intro + `3..2..1` countdown, `SaveManager` + `PreferencesSaveStorage` (auto-save, Stage Select unlocks, audio prefs, player name, Top-5 leaderboard), animated `LoadingScreen`, 8-layer choreographed `MainMenuScreen` (`MenuAnimations`, `KliwonTheme`, baked `Cutive Mono` inline `NAME:` field), `StageSelectOverlay`, `LeaderboardOverlay` (`paper_board.png`), `PauseOverlay` (`clipboard.png`), `GameOverOverlay`, `VictoryScreen`. | **Implemented & Polished** |
| **Phase 5: HUD, Shaders, Audio, VFX & Backend** | `VisualEffectsAssets` (GLSL hit-flash & all-black pixel-dissolve shaders, `512x512` tight-beam flashlight vignette, scrolling horizon mist), haunted photo backdrop (`gameplay_bg.png`), painted high-res ghost sprites (`kuntilanak`, `kuyang`, `pocong`, `genderuwo`), & survival-horror ammo/pickup sprites (`ammo.png`, `special_gun.png`, `medkit.png`, `adderal.png`), `VfxManager` (pooled sparks, pure-black disintegrations, popups, ambient wisps, storm lightning), unified `80px` mipmapped `poster.ttf` (`Cutive Mono`) BMFont atlas across all 5 font tiers, 5-swatch **Colorways** UI palette (`KliwonTheme`: Red Velvet, Bleached Bone, Real Buttercream, Aged Brass, Charcoal Soot), `HudRenderer` + `HudSkin`/`HudSkinFactory` (painted paper labels, painted HP bar/heart + delayed-drain damage trail, stitched panels with embedded `ammo.png` / equipped `special_gun.png` icons & mipmapped hollow-outline tactical bullet icons, combo, Adderall slow bar, muzzle glow), `DebugOverlayRenderer` (`F3`), `AudioManager` (13 SFX + 3 looping BGM tracks: Main Menu, Night, Stage Clear), standalone Spring Boot 4.1.1 + PostgreSQL `backend/` (`HealthController`, `ScoreController`, `Score`, `ScoreRepository`, `ScoreService`, `Dockerfile`, Postman collection) wired to `ScoreBackendClient` / `ScoreEntry` / `ScoreJsonCodec` with live Cloud Leaderboard sync & offline fallback. | **Implemented & Polished** |
| **Phase 6: QA Testing & Release Packaging** | 10 automated verification suites (`.\gradlew.bat core:verifyMechanics`), clean Gradle build (`core` + `lwjgl3` + `teavm` + `backend:compileJava`), execution-phase `generateAssetList`, branded runnable Fat JAR (`KLIWON-1.0.0.jar`), HTML5/WebGL TeaVM build (`teavm/build/dist/webapp/` → `itch-build.zip` ready for itch.io browser play), and Construo Windows `.exe` config (`lwjgl3:packageWinX64` with `icons/logo.png`). | **Verified & WebGL Packaged** |

### 5.3 Team Responsibility Matrix Across Phases

| Team Member | Role (from GDD) | Primary Phase Ownership & Contributions |
| :--- | :--- | :--- |
| **Affan** | Enemy Feature | **Lead: Phase 3** (`Enemy` / `AirEnemy` / `GroundEnemy`, 4 folklore enemies, all 4 `MovementStrategy` implementations & zone clamping, `EnemyFactory`) + supports **Phase 1** (`GameConfig`) and **Phase 4** (`StageWaveGenerator`). |
| **Navil** | Player Feature | **Lead: Phase 2** (`Player`, `Weapon`, `SacredRevolverWeapon`, `WeaponState`, `WeaponDrop` / `TacticalPickup` & factories, `ShootCommand` / `ReloadCommand`) + supports **Phase 1** (`GameEventBus`, `ComboTracker`, `StageSnapshot`) and **Phase 5** (`ScoreBackendClient` / Spring Boot integration). |
| **Shannisa** | UI/UX & Visuals | **Lead: Phase 4** (`LoadingScreen`, 8-layer choreographed `MainMenuScreen`, `MenuAnimations`, `KliwonTheme`, `HudSkin`/`HudSkinFactory`, `StageSelectOverlay`, `LeaderboardOverlay`, `SaveManager`, `VictoryScreen`) + **Phase 5** (*KLIWON* hand-painted folklore enemy sprites, haunted backdrop, painted HUD & overlay boards, layered menu art, `poster.ttf` unified typography, Colorways palette, branded icons & GLSL/VFX polish). |
| **Said** | UI/UX & Integration | **Lead: Phase 5 & 6** (`HudRenderer`, `PauseOverlay`, `GameOverOverlay`, `DebugOverlayRenderer`, `AudioManager` SFX/BGM integration, cross-module balancing, 10-suite verification & itch.io `.exe`/JAR packaging). |

---

## 6. Verification, Build & Export Commands

*(Run from inside `FINPRO-OOP-2026-GroupD/`)*

1. **Run the Game (Desktop LWJGL3)**:
   ```powershell
   .\gradlew.bat lwjgl3:run
   ```
2. **Build & Run All 10 Automated Mechanics Verification Suites** ([GameVerificationRunner.java](core/src/test/java/com/groupd/frontend/GameVerificationRunner.java)):
   ```powershell
   .\gradlew.bat build core:verifyMechanics
   ```
   - **Suite 1 — Enemy Archetype Stats**: Verifies exact shot-to-kill counts (`3`, `3`, `4`, `6`), hit timers (`2.5s`, `1.7s`, `2.5s`, `4.2s`), and speed multipliers (`1.0x`, `1.5x`, `1.0x`, `0.3x`).
   - **Suite 2 — Strict Zone Separation**: Verifies flying enemies stay strictly inside `AIR_ZONE` across 300 frames with both `HORIZONTAL` and `VERTICAL` patterns, and ground enemies stay strictly inside `GROUND_ZONE` moving `HORIZONTAL`.
   - **Suite 3 — Consistent Sizing & Game Over**: Verifies consistent `1.0x` sizing, dealing damage on `hitTimer == 0`, and firing `ENEMY_HIT_PLAYER` & `PLAYER_DIED` at `0 HP`.
   - **Suite 4 — 15-Bullet Weapon & 0.5s Reload Rules**: Verifies `R` is blocked at `15/15`, manual reload at `14/15` takes `0.5s`, and firing all `15` bullets auto-reloads for `0.5s`.
   - **Suite 5 — Stage 1–3 Distributions & 3-Stage Cap**: Verifies `MAX_STAGE == 3`, Stage 1 (`14+14` normal only), Stage 2 (`24` normal : `8` elite), and Stage 3 (`30` elite : `10` normal = exact `3:1` final stage).
   - **Suite 6 — Auto-Save & Menu Flow**: Verifies auto-save for Stages `2`–`3`, Continue loading, and New Game overwriting back to Stage `1`.
   - **Suite 7 — Dropped Power Weapon**: Verifies ~10% drop rate across 10,000 trials, shoot-to-equip requirement, `8` rounds, `2` damage/shot (kills 6-HP Tank in 3 shots), `5.0s` revert to original `15`-round weapon, and last-bullet (`1/15`) pickup recovery.
   - **Suite 8 — Memento, Combo Ordering, EventBus & JSON**: Verifies `StageSnapshot` rollback, lethal-hit `SHOT_HIT` → `ENEMY_KILLED` ordering, `SnapshotArray` unsubscribe + exception recovery, `GameManager.commitBestScore()`, and `ScoreBackendClient.escapeJsonString()`.
   - **Suite 9 — Expanded Strategies, Tactical Pickups & Leaderboard**: Verifies `HoppingHorizontalStrategy`, `SineWaveHorizontalStrategy`, `TacticalPickup` / `Player.heal()`, Stage Select unlock preservation across Stages `1`–`3`, persisted audio preferences, and Top-5 Leaderboard ranking.
   - **Suite 10 — Spring Boot Backend DTO, JSON Codec & REST Contract**: Verifies `ScoreEntry` sanitization/clamping, `ScoreJsonCodec` exact `{"playerName":"...","point":...}` serialization & JSON array/object round-trip parsing, and `ScoreBackendClient` URL normalization & headless offline fallback.
3. **Compile & Run the Spring Boot Scoring Backend** (`backend/`):
   ```powershell
   # Compile the standalone Spring Boot backend (Java 17+)
   .\backend\gradlew.bat -p backend compileJava

   # Run locally after copying application.properties.example -> application.properties
   .\backend\gradlew.bat -p backend bootRun

   # Optional: point the desktop game at a local backend instead of the hosted Railway URL
   .\gradlew.bat lwjgl3:run -Dkliwon.backend.url=http://localhost:8080
   ```
4. **Export Deliverables**:
   - **HTML5/WebGL (itch.io browser build)**: `.\gradlew.bat teavm:build` → `teavm\build\dist\webapp\` (packaged at root in `itch-build.zip`)
   - **Runnable Fat JAR**: `.\gradlew.bat lwjgl3:jar` → `lwjgl3\build\libs\KLIWON-1.0.0.jar`
   - **Windows `.exe` Bundle (itch.io)**: `.\gradlew.bat lwjgl3:packageWinX64` → `lwjgl3\build\construo\dist\`
