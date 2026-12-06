# Development Plan: KLIWON (Duck Hunt-Inspired LibGDX Shooter)

## 1. Executive Summary & Project Context

This document is the living software architecture, UML design, and development specification for **KLIWON**, a 2D Indonesian folklore exorcist rail-shooter inspired by *Nintendo Duck Hunt*, implemented in pure **Java 8 (`sourceCompatibility = 8`)** with **LibGDX 1.13.1 (LWJGL3)** and zero added Gradle dependencies in the `FINPRO-OOP-2026-GroupD` repository (`com.groupd.frontend`).

Everything documented below directly reflects the implemented and verified codebase:
- **4 regular folklore enemy archetypes** (*Kuntilanak*, *Kuyang*, *Pocong*, *Genderuwo*) + **Stage 4 Final Boss** (*Buto Ijo*, 3 phases × 50 HP = 150 HP, Phase 2/3 minion summons, dash/feint movement escalation, and an interruptible charge stagger mechanic).
- **Strict Air/Ground spatial separation** (`AIR_ZONE` vs. `GROUND_ZONE` split at `HORIZON_Y = 350`), enhanced with culturally authentic movement strategies (*Pocong* hopping arcs, *Kuntilanak* swooping sine waves, and *Buto Ijo* enrage surges/feints).
- **Consistent 1.0x arcade entity sizing** with grounded horror animations (eerie fade-in materialization, crisp hit recoil jitter, restrained levitation/stride, low-HP agitation flicker, final-0.40s strike telegraph + danger bar), a custom GLSL white hit-flash shader, and a GLSL pixel-dissolve disintegration shader (`VisualEffectsAssets`).
- **15-round Exorcist Pistol** (`1` dmg, `0.5s` auto/manual `R` or Right-Click reload with full-magazine guard) + **3 shootable sacred relics**: **Sacred Revolver** (`10%` drop, `8` rounds, `2` dmg, `5.0s`), **Holy Talisman** (`+25 HP` heal), and **Spirit Bell** (`4.5s` enemy time-slow at `0.45x` speed).
- **4-Stage campaign** with a protected full stage intro (`LEVEL X` → `THE GHOSTS ARE COMING` → mandatory `3..2..1` countdown on every stage & retry), Memento-backed stage restarts (`StageSnapshot`), live hit-streak combo multipliers (`ComboTracker`), No-Damage (`+300`) & Sharp-Aim (`+200`) stage bonuses, Pause Menu with SFX/BGM volume controls, and a live `F3` Debug Overlay.
- **Full Audio & Visual Presentation**: Dual custom mipmapped outlined `BitmapFont` atlases (**Jolly Lodger** for horror titles, `GAME OVER`, `PLAY`, `EXIT` & menu buttons; **IBM Plex Mono Bold** for HUD Ammo, Score, Heart HP, timers & leaderboards), high-contrast tight-beam night flashlight vignette, 17 spatial/event-driven SFX + 2 looping Javanese *Pelog*-inspired night/boss BGM tracks (`bgm_night.wav`, `bgm_boss.wav`), object-pooled sparks/disintegrations/popups/ambient wisps + Stage 3/4 storm lightning (`VfxManager`), smooth fade-to-black screen transitions (`Main`), and branded KLIWON desktop icons (`kliwon16..128.png`).
- **Persistent Progression & Menus**: LibGDX `Preferences` persistence (`SaveManager`) storing auto-save stage, highest unlocked stage (for **Stage Select**), persisted audio settings (mute, SFX/BGM volumes), editable Exorcist player name, **Top-5 local Hall of Exorcists leaderboard**, and async **Spring Boot** `ScoreBackendClient` with JSON escaping and offline fallback.
- **Full Netlab OOP Practicum Compliance**: **Four Pillars of OOP** and **8 Design Patterns** (6 core + Object Pool & Memento), backed by **10 automated behavioral verification suites** (`.\gradlew.bat core:verifyMechanics`).

---

## 2. Alignment with OOP Pillars & Design Patterns

### 2.1 Four Pillars of Object-Oriented Programming
1. **Abstraction**: Abstract classes (`Enemy`, `AirEnemy`, `GroundEnemy`) and interfaces (`MovementStrategy`, `WeaponState`, `InputCommand`, `GameObserver`, `SaveStorage`, `ShootCommand.ShotResolver`, `ScoreBackendClient.Callback`) define clean behavioral contracts decoupled from rendering, input polling, audio, and storage backends.
2. **Inheritance**:
   - **Enemy Hierarchy**: `Enemy` → `AirEnemy` (`FlyingNormalEnemy`, `FlyingGlassCannonEnemy`) and `Enemy` → `GroundEnemy` (`GroundNormalEnemy`, `GroundTankEnemy`, `ButoIjoBoss`).
   - **Movement Strategy Hierarchy**: `MovementStrategy` → `HorizontalMovementStrategy` → `HoppingHorizontalStrategy`, `SineWaveHorizontalStrategy`, `BossEnrageMovementStrategy`; plus `VerticalMovementStrategy`.
   - **Weapon Hierarchy**: `Weapon` (`Exorcist Pistol`: 15 rounds, 1 dmg) → `SacredRevolverWeapon` (`Sacred Revolver`: 8 rounds, 2 dmg).
   - **LibGDX Screens**: `Main` extends `Game`; `MainMenuScreen`, `GameplayScreen`, and `VictoryScreen` extend `ScreenAdapter`.
3. **Polymorphism**:
   - `GameplayScreen` updates, depth-sorts, and renders all active enemies uniformly as `List<Enemy>`, while `ButoIjoBoss` polymorphically overrides `update()`, `attackPlayer()`, `onDamaged()`, `render()`, and `getDisplayName()`.
   - `EnemyFactory` assigns polymorphic `MovementStrategy` implementations per archetype while `Enemy.update()` delegates uniformly to `movementStrategy.move(...)`.
   - `Player.getWeapon()` returns the currently active `Weapon` (`defaultWeapon` or temporary `SacredRevolverWeapon`), allowing `ShootCommand`, `ReloadCommand`, and `HudRenderer` to operate transparently across weapons.
4. **Encapsulation**: Entity state (`currentHp`, `currentAmmo`, `currentHitTimer`, `reloadTimeRemaining`, `specialWeaponTimer`, `currentPhase`, `chargeInterruptHits`, `nextDropThreshold`) and Memento snapshots (`StageSnapshot`, `SaveManager.LeaderboardEntry`) are `private` and mutated strictly through validated domain methods (`ReadyState.onManualReload()`, `Player.heal()`, `Enemy.addHitTimerBonus()`, `Enemy.getZoneBounds(Rectangle out)`).

### 2.2 Eight Design Patterns (6 Core Netlab Patterns + 2 Polish Patterns)
| # | Design Pattern | Implemented Classes & Purpose |
| :--- | :--- | :--- |
| 1 | **Strategy Pattern** | `MovementStrategy` (`HorizontalMovementStrategy`, `VerticalMovementStrategy`, `HoppingHorizontalStrategy`, `SineWaveHorizontalStrategy`, `BossEnrageMovementStrategy`) decouples movement trajectories from enemy types while strictly clamping every entity inside its designated Air or Ground zone. |
| 2 | **Factory Pattern** | `EnemyFactory` (spawns all 4 regular enemies + `ButoIjoBoss` with appropriate strategies & sprites), `StageWaveGenerator` (generates Stages 1–4 `StageDefinition` queues with exact ratios), `WeaponDropFactory` (rolls the 10% Sacred Revolver drop), and `TacticalPickupFactory` (spawns `Holy Talisman` and `Spirit Bell` relics). |
| 3 | **Singleton Pattern** | `GameManager`, `SaveManager`, `AssetLoader`, and `GameEventBus` provide single points of truth for run statistics, persistent saves/leaderboard/audio settings, textures/fonts/audio/shaders, and domain event dispatch. |
| 4 | **Observer Pattern** | `GameEventBus` (zero-GC LibGDX `SnapshotArray` with `try/finally` safety) + `GameObserver` + `GameEvent` (26 domain events) decouple gameplay entities from `GameplayScreen`, `HudRenderer`, `AudioManager`, and `ComboTracker`. |
| 5 | **State Pattern** | `WeaponState` (`ReadyState`, `ReloadingState`) governs firing and 0.5s reload transitions, while LibGDX `Screen` states (`MainMenuScreen`, `GameplayScreen`, `VictoryScreen`) + `GameplayScreen.ScreenState` (`STAGE_INTRO`, `PLAYING`, `PAUSED`, `STAGE_CLEAR`, `GAME_OVER`) govern game flow. |
| 6 | **Command Pattern** | Reusable zero-GC `InputCommand` instances (`ShootCommand.executeAt(x, y)` bound to Left Click with `ShotResolver`, `ReloadCommand` bound to `R` and Right Click) decouple input bindings from weapon and combat resolution logic. |
| 7 | **Object Pool Pattern** | `VfxManager` uses LibGDX `Pool<T>` and unordered `Array<T>` (`O(1)` swap-removal) for `Spark`, `Disintegration`, `FloatingText`, and `AmbientWisp` particles, eliminating per-shot and per-frame GC allocations. |
| 8 | **Memento Pattern** | Immutable `StageSnapshot` captures `(score, shotsFired, shotsHit, totalKills)` at stage entry inside `GameManager` and restores it cleanly on `Restart Stage`, closing the intentional-death score-farming exploit. |

---

## 3. System Architecture & UML Design

### 3.1 UML Class Diagram — Entities, Weapons, Relics, Enemies, Boss & Movement Strategies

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
        BOSS_BUTO_IJO
        +isFlying() boolean
        +isGround() boolean
        +isElite() boolean
        +isBoss() boolean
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

    class ButoIjoBoss {
        -int currentPhase
        -int nextDropThreshold
        -boolean pendingWeaponDrop
        -int chargeInterruptHits
        -float staggerFlashTimer
        +update(float delta, Player player) void
        +attackPlayer(Player player) void
        #onDamaged(int damage, int previousHp, int newHp) void
        +isChargingStrike() boolean
        +getChargeInterruptHits() int
        +getChargeInterruptRequired() int
        +pollPendingWeaponDrop() boolean
        +getCurrentPhase() int
        +getCurrentPhaseHp() int
        +render(SpriteBatch batch, Texture warningRingTex) void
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

    class BossEnrageMovementStrategy {
        -int phase
        -float dashCooldown
        -float dashTimeRemaining
        -float feintCooldown
        +setPhase(int phase) void
        +isDashing() boolean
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
    HorizontalMovementStrategy <|-- BossEnrageMovementStrategy

    Enemy <|-- AirEnemy
    Enemy <|-- GroundEnemy
    AirEnemy <|-- FlyingNormalEnemy
    AirEnemy <|-- FlyingGlassCannonEnemy
    GroundEnemy <|-- GroundNormalEnemy
    GroundEnemy <|-- GroundTankEnemy
    GroundEnemy <|-- ButoIjoBoss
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
        +float BOSS_STAGGER_WINDOW$
        +int BOSS_STAGGER_HITS_REQUIRED$
        +int NO_DAMAGE_STAGE_BONUS$
        +int HIGH_ACCURACY_STAGE_BONUS$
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
        -Texture displayFontAtlasTex
        -Texture monoFontAtlasTex
        -VisualEffectsAssets vfxAssets
        -Music bgmNightMusic
        -Music bgmBossMusic
        +getInstance() AssetLoader$
        +load() void
        +getVfxAssets() VisualEffectsAssets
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
        -String authToken
        +submitScoreAsync(String username, int score, int stageReached, Callback callback) void
        +escapeJsonString(String input) String$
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

    class MainMenuScreen {
        -MenuModal activeModal
        -VfxManager ambientVfx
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
        +reset() void
        +showToast(String msg, float duration) void
        +update(float delta) void
        +render(...) void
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
    MainMenuScreen *-- VfxManager
    MainMenuScreen ..> UiButton

    GameplayScreen *-- HudRenderer
    GameplayScreen *-- PauseOverlay
    GameplayScreen *-- GameOverOverlay
    GameplayScreen *-- DebugOverlayRenderer
    GameplayScreen *-- VfxManager
    GameplayScreen *-- ComboTracker
    GameplayScreen ..> ShootCommand
    GameplayScreen ..> ReloadCommand
    VictoryScreen ..> ScoreBackendClient
    VictoryScreen ..> SaveManager
```

---

### 3.3 UML Sequence Diagram — Shooting, Relics, Combo Ordering & Boss Stagger

```mermaid
sequenceDiagram
    actor User as Player Input
    participant GS as GameplayScreen
    participant SC as ShootCommand
    participant PL as Player
    participant WP as Weapon (Active)
    participant EN as Enemy / ButoIjoBoss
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
        EB->>AM: playCenter(reload_start.wav)
    end
    SC->>GS: resolveShotAt(worldX, worldY, weapon.getShotDamage())

    alt Shot hits WeaponDrop (Sacred Revolver)
        GS->>PL: equipTemporaryWeapon(SacredRevolverWeapon, 5.0s)
        GS->>EB: publish(SHOT_HIT, drop)
        EB->>CT: streak++
        EB->>HUD: hitmarker + 5.0s Sacred Revolver bar
    else Shot hits TacticalPickup (Holy Talisman / Spirit Bell)
        GS->>PL: heal(+25 HP) or spiritBellTimer = 4.5s
        GS->>EB: publish(TACTICAL_PICKUP_COLLECTED) & publish(SHOT_HIT, relic)
        EB->>AM: playCenter(pickup_equip.wav)
    else Shot hits closest overlapping Enemy / Boss
        GS->>EN: takeShot(damage)
        EN->>EN: currentHp = max(0, currentHp - damage)
        opt ButoIjoBoss crosses 50 HP phase threshold
            EN->>EN: advancePhase (12.5s -> 8.5s -> 6.5s) & setPhase(BossEnrageMovementStrategy)
            EN->>EB: publish(BOSS_PHASE_CHANGED)
            EB->>GS: summon minions + tactical relic + lightning flash
            EB->>AM: playCenter(boss_roar.wav)
        end
        opt ButoIjoBoss isChargingStrike (<= 2.2s left) & 5 hits reached
            EN->>EN: addHitTimerBonus(+3.0s)
            EN->>EB: publish(BOSS_STAGGERED)
            EB->>GS: +250 score + lightning flash + hitstop
            EB->>AM: playCenter(boss_stagger.wav)
        end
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
    STAGE_CLEAR --> STAGE_INTRO : Stage 1..3 -> Stage + 1
    STAGE_CLEAR --> VictoryScreen : Stage 4 cleared -> fade transition
    PLAYING --> GAME_OVER : Player HP == 0
    GAME_OVER --> STAGE_INTRO : Restart Stage (Memento rollback)
```

---

### 3.5 Implemented Repository, Source & Assets Structure

```text
FINPRO-OOP-2026-GroupD/
├── assets/
│   ├── assets.txt                                       # Auto-generated at Gradle execution time (42 entries)
│   ├── fonts/
│   │   ├── jolly_lodger.fnt, jolly_lodger.png           # 64px outlined Jolly Lodger display font (Titles, Game Over, Play, Exit, Buttons)
│   │   └── ibm_plex_mono.fnt, ibm_plex_mono.png         # 44px outlined IBM Plex Mono Bold (Ammo, Score, Heart HP, Timers, Stats)
│   ├── sfx/
│   │   ├── shoot.wav, monster_hit.wav, monster_dead.wav # Core spatial combat SFX
│   │   ├── player_hit1.wav, hit2.wav, player_dead.wav   # Player damage/death SFX
│   │   ├── reload_start.wav, reload_done.wav, empty_click.wav
│   │   ├── countdown_tick.wav, countdown_go.wav
│   │   ├── pickup_drop.wav, pickup_equip.wav
│   │   ├── boss_roar.wav, boss_stagger.wav, stage_clear.wav, ui_click.wav
│   │   ├── bgm_night.wav                                # Seamless 16s Javanese Pelog-inspired night ambience loop
│   │   └── bgm_boss.wav                                 # Seamless 8s Buto Ijo high-tension battle loop
│   └── sprites/
│       ├── backdrops/ (sky.png, ground.png)             # Nearest-filtered pixel-art arena backdrops
│       ├── enemies/ (flying_normal.png, flying_glasscannon.png, ground_normal.png, ground_tank.png, buto_ijo.png)
│       ├── items/ (weapon_drop.png, holy_talisman.png, spirit_bell.png)
│       └── ui/ (crosshair.png, bullet_full.png, special_bullet_full.png, bullet_empty.png, heart.png, warning_ring.png, gold_ring.png, white_pixel.png)
├── core/src/
│   ├── main/java/com/groupd/frontend/
│   │   ├── Main.java                                    # Extends Game; SpriteBatch, AudioManager, ScoreBackendClient, DPI-safe fade transitions
│   │   ├── config/
│   │   │   └── GameConfig.java                          # Viewport, Air/Ground zones, weapons, relics, enemy/boss stats, stagger & bonus constants
│   │   ├── core/
│   │   │   ├── AssetLoader.java                         # Singleton loading sprites, custom mipmapped fonts, 17 SFX, 2 BGM, cursor & VFX assets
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
│   │   │   │   ├── EnemyType.java                       # Enum: 4 regular archetypes + BOSS_BUTO_IJO
│   │   │   │   ├── FlyingNormalEnemy.java               # Kuntilanak: Air, 3 HP, 2.5s, 240 px/s, 15 dmg, 100 pts, Swoop or Vertical
│   │   │   │   ├── FlyingGlassCannonEnemy.java          # Kuyang: Air, 3 HP, 1.7s, 360 px/s (1.5x), 20 dmg, 200 pts, H or V
│   │   │   │   ├── GroundNormalEnemy.java               # Pocong: Ground, 4 HP, 2.5s, 215 px/s, 15 dmg, 120 pts, Hopping arc
│   │   │   │   ├── GroundTankEnemy.java                 # Genderuwo: Ground, 6 HP, 4.2s, 64.5 px/s (0.3x), 30 dmg, 300 pts, H only
│   │   │   │   ├── ButoIjoBoss.java                     # Stage 4 Boss: 3x50 HP, 12.5s/8.5s/6.5s, dash/feint, interruptible stagger, weapon drops
│   │   │   │   └── movement/
│   │   │   │       ├── MovementStrategy.java            # Strategy Pattern interface
│   │   │   │       ├── HorizontalMovementStrategy.java  # Clamped horizontal patrol + direction reversal
│   │   │   │       ├── VerticalMovementStrategy.java    # Clamped vertical bounce inside AIR_ZONE
│   │   │   │       ├── HoppingHorizontalStrategy.java   # Pocong parabolic ground hopping inside GROUND_ZONE
│   │   │   │       ├── SineWaveHorizontalStrategy.java  # Kuntilanak smooth air swooping inside AIR_ZONE
│   │   │   │       └── BossEnrageMovementStrategy.java  # Buto Ijo Phase 2 dashes & Phase 3 feint flips inside GROUND_ZONE
│   │   │   ├── item/
│   │   │   │   ├── WeaponDrop.java                      # 64x64 shootable Sacred Revolver drop (6.5s lifetime, 5.0s weapon duration)
│   │   │   │   └── TacticalPickup.java                  # 58x58 shootable Holy Talisman (+25 HP) & Spirit Bell (4.5s time-slow)
│   │   │   └── player/
│   │   │       ├── Player.java                          # 100 HP, heal(), default pistol, 5.0s temporary weapon & safe revert
│   │   │       ├── Weapon.java                          # Exorcist Pistol: 15 rounds, 1 dmg, 0.5s reload via WeaponState
│   │   │       ├── SacredRevolverWeapon.java            # Subclass: 8 rounds, 2 dmg, 0.5s reload
│   │   │       └── state/
│   │   │           ├── WeaponState.java                 # State Pattern interface
│   │   │           ├── ReadyState.java                  # Fires, auto-reloads at 0, blocks manual reload at maxAmmo
│   │   │           └── ReloadingState.java              # Ticks 0.5s reload timer, emits dry-fire event if clicked mid-reload
│   │   ├── factory/
│   │   │   ├── EnemyFactory.java                        # Spawns all 4 regular enemies + ButoIjoBoss with tailored strategies
│   │   │   ├── StageWaveGenerator.java                  # Generates Stages 1-4 StageDefinition queues
│   │   │   ├── WeaponDropFactory.java                   # 10% Sacred Revolver roll & deterministic drop creation
│   │   │   └── TacticalPickupFactory.java               # 8% Holy Talisman / Spirit Bell roll & boss phase relic creation
│   │   ├── input/
│   │   │   ├── InputCommand.java                        # Command Pattern interface
│   │   │   ├── ShootCommand.java                        # Reusable LMB command (executeAt) + ShotResolver interface
│   │   │   └── ReloadCommand.java                       # Reusable R / RMB manual reload command
│   │   ├── network/
│   │   │   └── ScoreBackendClient.java                  # Async HTTP POST /api/scores with full JSON escaping & offline fallback
│   │   ├── observer/
│   │   │   ├── GameEvent.java                           # 26 domain events (combat, relics, boss stagger, countdown, bonuses, UI)
│   │   │   ├── GameObserver.java                        # Observer Pattern interface
│   │   │   └── GameEventBus.java                        # Zero-GC SnapshotArray Event Bus with try/finally dispatch safety
│   │   └── screen/
│   │       ├── MainMenuScreen.java                      # InputAdapter menu, ambient wisps, Stage Select, Leaderboard, Quit
│   │       ├── GameplayScreen.java                      # Arena loop, decoupled camera shake, hitstop, relics, boss minions, bonuses
│   │       ├── ui/
│   │       │   ├── UiButton.java                        # Shared zero-allocation auto-fitting UI button
│   │       │   ├── HudRenderer.java                     # Auto-fitting top bar, combo, HP, Boss bar + stagger prompt, Spirit Bell bar, muzzle glow
│   │       │   ├── PauseOverlay.java                    # ESC pause modal with Resume, Restart, Mute, SFX/BGM volume cyclers, Main Menu
│   │       │   ├── GameOverOverlay.java                 # Defeat modal with Restart Stage (Click / Enter / Space) & Main Menu
│   │       │   ├── StageSelectOverlay.java              # Unlocked Stage Select modal (Stages 1-4)
│   │       │   ├── LeaderboardOverlay.java              # Editable Exorcist player name & Top-5 Hall of Exorcists modal
│   │       │   ├── DebugOverlayRenderer.java            # F3 live zones, live hitboxes, FPS, draw calls & VFX pool telemetry
│   │       │   └── VictoryScreen.java                   # Snapshotted stats + Best Combo + Top-5 local Hall of Exorcists + backend sync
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
  - Only `GroundNormalEnemy` (*Pocong*), `GroundTankEnemy` (*Genderuwo*), and `ButoIjoBoss` spawn and move inside `GROUND_ZONE`.
  - `HoppingHorizontalStrategy` (*Pocong* 24 px hop arc), `HorizontalMovementStrategy` (*Genderuwo*), and `BossEnrageMovementStrategy` (*Buto Ijo*) all clamp strictly inside `GROUND_ZONE` and report `"HORIZONTAL"`.
- A seamless scrolling procedural mist strip (`VisualEffectsAssets.horizonMist`) drifts across `HORIZON_Y` to soften the Air/Ground horizon visually.

### 4.2 Enemy & Boss Behavioral Matrix (Exact `GameConfig` Values)

| Enemy Type | Spawn Zone | Base Size (px) | HP (Dmg) | Hit Timer | Movement Pattern | Effective Speed | Attack Dmg | Score |
| :--- | :--- | :---: | :---: | :---: | :--- | :--- | :---: | :---: |
| **Flying Normal** (*Kuntilanak*) | Air Zone | `72 × 78` | `3` | `2.5s` | Air Swoop (`SineWaveHorizontalStrategy`) **OR** Vertical | `240 px/s` ($1.0\times$ air) | `15` | `100` |
| **Flying Glasscannon** (*Kuyang*) | Air Zone | `66 × 70` | `3` | `1.7s` | Purely Horizontal **OR** Vertical (random on spawn) | `360 px/s` ($1.5\times$ air) | `20` | `200` |
| **Ground Normal** (*Pocong*) | Ground Zone | `68 × 82` | `4` | `2.5s` | Ground Hopping (`HoppingHorizontalStrategy`) | `215 px/s` ($1.0\times$ ground) | `15` | `120` |
| **Ground Tank** (*Genderuwo*) | Ground Zone | `92 × 92` | `6` | `4.2s` | Strictly Horizontal (Left $\leftrightarrow$ Right) | `64.5 px/s` ($0.3\times$ ground) | `30` | `300` |
| **Final Boss** (*Buto Ijo* — Stage 4) | Ground Zone | `136 × 154` | `3 × 50` (`150`) | `12.5s` / `8.5s` / `6.5s` | Escalating Dash/Feint (`BossEnrageMovementStrategy`) + Stagger | `130` / `175` / `225 px/s` | `20` | `1500` |

### 4.3 Consistent Sizing, Grounded Horror Animations, Disintegration & Boss Mechanics
- **Consistent 1.0x Sizing & Grounded Horror Motion (`Enemy.java`, `VfxManager.java`)**:
  - `getApproachScale()` stays consistently `1.0f` for predictable hitbox accuracy, while `render()` uses eerie fade-in materialization (`0.94 -> 1.0` scale settle), crisp horizontal micro-recoil shudder on hit, GLSL pure-white hit-flash (`u_flash`), `flipX` facing, restrained eerie levitation/stride, and spectral low-HP flicker at `1 HP`.
  - Defeated enemies scorch into a **charred burnt-black silhouette** and crumble in place via a custom GLSL pixel-dissolve `disintegrateShader` (`u_progress`, `u_seed`, `u_edgeColor`) with a glowing smoldering orange-red ember border while shedding drifting charcoal soot & ember flecks (`VfxManager.spawnDisintegration`).
  - During the final `35%` (`getApproachProgress() >= 0.65f`) of an enemy's hit timer, an additive pulsing red warning halo and compact under-ghost strike danger bar appear; in the final `0.40s`, a restrained `1.0 -> 1.06` ominous lean + micro-tremor telegraphs the imminent strike.
- **Stage 4 Final Boss (*Buto Ijo*) Escalation (`ButoIjoBoss.java`, `GameplayScreen.java`)**:
  - **3 Phases × 50 HP (`150` HP total)**: Phase 1 (`12.5s` strike, `130 px/s`), Phase 2 (`8.5s`, `175 px/s`, periodic `1.60x` dash surges, summons 1 *Kuyang* + 1 tactical relic), Phase 3 (`6.5s`, `225 px/s`, `1.85x` surges + feint direction flips, summons 1 *Kuyang* + 1 *Pocong* + 1 tactical relic).
  - **Interruptible Charge Stagger**: In Phases 2 & 3, entering the final `2.2s` before strike (`BOSS_STAGGER_WINDOW`) triggers a golden charge aura and Boss HUD prompt. Landing `5` hits (`BOSS_STAGGER_HITS_REQUIRED`) staggers *Buto Ijo*, pushing `currentHitTimer` back by `+3.0s`, firing `BOSS_STAGGERED`, flashing lightning, and awarding `+250` points.
  - **Boss Defeat**: Defeating *Buto Ijo* automatically banishes all remaining summoned minions with ghostly death effects and clears Stage 4.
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
- **Shootable Sacred Relics**:
  - **Sacred Revolver (`WeaponDrop` / `WeaponDropFactory`)**: `10%` drop chance on regular kills and guaranteed every `25` HP lost on *Buto Ijo* (`125, 100, 75, 50, 25` HP). `64 × 64` px bobbing pickup (`6.5s` lifetime). Shooting equips `SacredRevolverWeapon` (`8` rounds, `2` dmg/shot, `5.0s` timer), cleanly reverting to the default pistol on expiration.
  - **Holy Talisman (`TacticalPickup.Kind.HOLY_TALISMAN`)**: `58 × 58` px relic (`7.0s` lifetime); restores `+25 HP` (or `+100` bonus score if already at full HP).
  - **Spirit Bell (`TacticalPickup.Kind.SPIRIT_BELL`)**: Slows all enemy movement and strike timers to `45%` speed (`SPIRIT_BELL_TIME_SCALE = 0.45f`) for `4.5s` with a dedicated cyan HUD countdown bar and subtle screen tint.
- **Combo Multipliers (`ComboTracker`) & Exact Event Ordering**:
  - `Enemy.takeShot(damage)` updates HP first, publishes `SHOT_HIT` (so `ComboTracker` increments streak *before* `ENEMY_KILLED` while `AudioManager` sees `isDead() == true` and skips `monster_hit.wav`), and then publishes `ENEMY_KILLED`.
  - Multiplier tiers: `5+` hits → `1.5x`, `10+` hits → `2.0x`, `20+` hits → `3.0x`. Combo carries cleanly across stage advances and resets on `SHOT_MISSED`, `PLAYER_DAMAGED`, `PLAYER_DIED`, or stage retry.

### 4.5 4-Stage Campaign, Protected Stage Intro & Stage Clear Bonuses
- **Protected Stage Intro (`GameplayScreen.ScreenState.STAGE_INTRO`)**:
  - Every stage entry (Stages 1–4 and retries) starts at `introElapsed = 0f`: `LEVEL X` (`1.5s`) → `THE GHOSTS ARE COMING` (`1.5s`) → mandatory `3..2..1` countdown (`3.0s`) with rising `countdown_tick.wav` chimes and `countdown_go.wav` on `STAGE_STARTED`.
  - Left-clicking never skips the intro; pressing `SPACE` or `ENTER` during the banners (after a `0.2s` guard) jumps straight to `3..2..1`, never skipping the 3-second countdown itself.
  - Pausing (`ESC`) during `STAGE_INTRO` saves `stateBeforePause = STAGE_INTRO` and resumes back into the intro rather than skipping it.
- **Stage Clear Bonuses**: Clearing any stage displays a `2.6s` celebration banner, awards `+300` **No Damage** bonus (if unharmed) and `+200` **Sharp Aim** bonus (if `>= 5` shots and `>= 70%` stage accuracy), commits best score, and auto-saves/unlocks `stageNumber + 1`.

| Stage | In-Game Title | Total Enemies | Exact Composition | Max Concurrent | Spawn Interval |
| :---: | :--- | :---: | :--- | :---: | :---: |
| **1** | `STAGE 1: HAUNTED COURTYARD` | `28` | `14` Flying Normal + `14` Ground Normal (`100%` normal) | `3` | `1.90s` |
| **2** | `STAGE 2: NIGHT OF TERROR` | `32` | `12` Flying Normal + `12` Ground Normal (`75%`) + `4` Glasscannon + `4` Tank (`25%`) | `4` | `1.65s` |
| **3** | `STAGE 3: ELITE SWARM` | `40` | `15` Glasscannon + `15` Tank (`30` elite) + `5` Flying Normal + `5` Ground Normal (`10` normal) — **exact 3:1 ratio** | `4` | `1.45s` |
| **4** | `STAGE 4: BUTO IJO` *(Final)* | `1` | `1` `ButoIjoBoss` (`3` phases × `50` HP = `150` HP; `12.5s` → `8.5s` → `6.5s` strikes; minion summons, stagger & `25`-HP weapon drops) | `1` | `1.00s` |

### 4.6 Visual, Audio, Camera & Zero-GC Architecture
- **Rendering & Camera Hygiene**:
  - `GameplayScreen` applies squared-trauma camera shake *only* to world-space layers (with `16px` backdrop/mist overscan so shaking never reveals dark gaps), clamps the procedural night flashlight overlay center to world bounds, and restores canonical unshaken camera coordinates before drawing HUD/overlays and before every `viewport.unproject(mouseWorld)`.
  - `Main.render()` draws smooth `~0.28s` fade-to-black transitions using full physical backbuffer `glViewport`, clean shader/blend state, and `viewport.apply()` per screen, with zero 1-frame transition flickers.
  - Pixel-art sprites and backdrops use `TextureFilter.Nearest`; smooth glow rings/crosshair use `Linear`; both custom font atlases (`jolly_lodger.fnt` and `ibm_plex_mono.fnt`) use `MipMapLinearLinear`.
- **Spatial Audio & Looping BGM (`AudioManager`)**:
  - Maps world X across `[-0.85, +0.85]` stereo pan, applies `±0.07` pitch variation, deeper `0.78f` pitch for `SacredRevolverWeapon`, combo-escalating hit pitch (`+0.03` per streak up to `10`), and automatically switches between `bgm_night.wav` (Menu / Stages 1–3 / Victory) and `bgm_boss.wav` (Stage 4 *Buto Ijo*).
- **Zero-GC Runtime**: Pooled `Spark`/`DeathGhost`/`FloatingText`/`AmbientWisp` in `VfxManager`, `SnapshotArray` in `GameEventBus`, reusable `ShootCommand`/`ReloadCommand`, hoisted `private static final Color` constants across all UI overlays, and explicit `GameManager.commitBestScore()` at stage/run boundaries (zero mid-combat disk flushes).

### 4.7 Menus, Controls, Stage Select, Leaderboard & Persistence
- **Controls**: `[LMB]` Shoot, `[RMB / R]` Manual 0.5s Reload, `[ESC]` Pause / Resume (or Close Modal), `[M]` Mute Toggle (all screens), `[F3]` Live Debug Overlay, `[SPACE / ENTER]` Jump intro banners to `3..2..1` / Quick Restart on Game Over.
- **Persistent Storage (`PreferencesSaveStorage` — `"kliwon_groupd_save_v1"`)**: Stores `has_save`, `last_stage`, `highest_stage` (preserved across New Game), `best_score`, `audio_muted`, `sfx_volume`, `bgm_volume`, `player_name`, and serialized `leaderboard_v1` (Top 5 runs).
- **Main Menu (`MainMenuScreen`)**:
  1. **Start New Game**: Overwrites current run save back to Stage 1 (preserving unlocked stages, leaderboard, best score, and audio prefs) and starts Stage 1.
  2. **Continue Last Stage**: Resumes last auto-saved stage (or shows notice when no save exists).
  3. **Stage Select (`StageSelectOverlay`)**: Replay any unlocked stage (`1..highestStageUnlocked`).
  4. **Top Scores (`LeaderboardOverlay`)**: Editable Exorcist player name (`1–14` sanitized chars) + local Top-5 Hall of Exorcists table.
  5. **Quit**: Exits cleanly.
- **Victory Screen (`VictoryScreen`)**: Snapshots final Score, Ghosts Banished, Accuracy %, **Best Combo**, and All-Time Best on construction (no zero-flash during fade-out), records & highlights the run in the local Top-5 Hall of Exorcists, and asynchronously posts `{username, score, stageReached}` via `ScoreBackendClient` (using proper `escapeJsonString(...)` and offline fallback).

---

## 5. Development Phases & Implementation Status

The project follows **6 dependency-ordered phases** aligned with the 4-member team structure:

### 5.1 Phase Dependency Flow

```mermaid
flowchart LR
    P1["Phase 1: Core Engine & Zone Foundation"]
    P2["Phase 2: Player, Weapons & Relics"]
    P3["Phase 3: Enemy AI, Strategies & Boss"]
    P4["Phase 4: Stages 1-4, Persistence & Menus"]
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
| **Phase 3: Enemy AI, Strategies & Final Boss** | `Enemy`, `AirEnemy`, `GroundEnemy`, 5 `MovementStrategy` implementations (`Horizontal`, `Vertical`, `HoppingHorizontal`, `SineWaveHorizontal`, `BossEnrage`), 4 regular folklore enemies, `ButoIjoBoss` (`3×50` HP, `12.5s`/`8.5s`/`6.5s` strikes, Phase 2/3 minions, interruptible charge stagger, milestone drops), `EnemyFactory`. | **Implemented & Polished** |
| **Phase 4: Stages 1–4, Persistence & Menus** | `StageWaveGenerator` (Stages 1–4, exact `3:1` Stage 3 ratio, solo Stage 4 Boss), protected full stage intro + `3..2..1` countdown, `SaveManager` + `PreferencesSaveStorage` (auto-save, Stage Select unlocks, audio prefs, player name, Top-5 leaderboard), `MainMenuScreen`, `StageSelectOverlay`, `LeaderboardOverlay`, `PauseOverlay`, `GameOverOverlay`, `VictoryScreen`. | **Implemented & Polished** |
| **Phase 5: HUD, Shaders, Audio, VFX & Backend** | `VisualEffectsAssets` (GLSL hit-flash & pixel-dissolve shaders, `512x512` tight-beam flashlight vignette, scrolling horizon mist), `VfxManager` (pooled sparks, disintegrations, popups, ambient wisps, storm lightning), dual custom mipmapped fonts (**Jolly Lodger** display/buttons + **IBM Plex Mono** HUD/ammo/score/HP), `HudRenderer` (auto-fitting top bar, combo, Boss stagger prompt, Spirit Bell bar, muzzle glow), `DebugOverlayRenderer` (`F3`), `AudioManager` (17 SFX + looping Pelog night/boss BGM), `ScoreBackendClient` (JSON escaping + offline fallback). | **Implemented & Polished** |
| **Phase 6: QA Testing & Release Packaging** | 10 automated verification suites (`.\gradlew.bat core:verifyMechanics`), clean Gradle build (`core` + `lwjgl3`), execution-phase `generateAssetList`, branded runnable Fat JAR (`KLIWON-1.0.0.jar`), Construo Windows `.exe` config (`lwjgl3:packageWinX64` with `icons/logo.png`). *(Remaining: final `.exe` export, itch.io page publish & demo video.)* | **Verified / Packaging Ready** |

### 5.3 Team Responsibility Matrix Across Phases

| Team Member | Role (from GDD) | Primary Phase Ownership & Contributions |
| :--- | :--- | :--- |
| **Affan** | Enemy Feature | **Lead: Phase 3** (`Enemy` / `AirEnemy` / `GroundEnemy`, 4 folklore enemies, `ButoIjoBoss` 3-phase boss & stagger, all 5 `MovementStrategy` implementations & zone clamping, `EnemyFactory`) + supports **Phase 1** (`GameConfig`) and **Phase 4** (`StageWaveGenerator`). |
| **Navil** | Player Feature | **Lead: Phase 2** (`Player`, `Weapon`, `SacredRevolverWeapon`, `WeaponState`, `WeaponDrop` / `TacticalPickup` & factories, `ShootCommand` / `ReloadCommand`) + supports **Phase 1** (`GameEventBus`, `ComboTracker`, `StageSnapshot`) and **Phase 5** (`ScoreBackendClient` / Spring Boot integration). |
| **Shannisa** | UI/UX & Visuals | **Lead: Phase 4** (`MainMenuScreen`, `StageSelectOverlay`, `LeaderboardOverlay`, `SaveManager`, `VictoryScreen`) + **Phase 5** (*KLIWON* pixel-art sprites, dual font atlases, branded icons, backdrops & GLSL/VFX polish). |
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
   - **Suite 5 — Stage 1–3 Distributions**: Verifies Stage 1 (`14+14` normal only), Stage 2 (`24` normal : `8` elite), and Stage 3 (`30` elite : `10` normal = exact `3:1`).
   - **Suite 6 — Auto-Save & Menu Flow**: Verifies auto-save for Stages `2`–`4`, Continue loading, and New Game overwriting back to Stage `1`.
   - **Suite 7 — Dropped Power Weapon**: Verifies ~10% drop rate across 10,000 trials, shoot-to-equip requirement, `8` rounds, `2` damage/shot (kills 6-HP Tank in 3 shots), `5.0s` revert to original `15`-round weapon, and last-bullet (`1/15`) pickup recovery.
   - **Suite 8 — Stage 4 Final Boss (`ButoIjoBoss`)**: Verifies Stage 4 spawns exactly `1` enemy (`ButoIjoBoss`), `3 × 50 = 150` HP, exact `12.5s` / `8.5s` / `6.5s` strike timers with phase-break resets, `GROUND_ZONE` clamping, `20` attack damage, and all `5` milestone weapon drop triggers.
   - **Suite 9 — Memento, Combo Ordering, EventBus & JSON**: Verifies `StageSnapshot` rollback, lethal-hit `SHOT_HIT` → `ENEMY_KILLED` ordering, `SnapshotArray` unsubscribe + exception recovery, `GameManager.commitBestScore()`, and `ScoreBackendClient.escapeJsonString()`.
   - **Suite 10 — Expanded Strategies, Boss Stagger, Tactical Relics & Leaderboard**: Verifies `HoppingHorizontalStrategy`, `SineWaveHorizontalStrategy`, `BossEnrageMovementStrategy`, Phase 2/3 boss interruptible charge stagger (`+3.0s` pushback & `BOSS_STAGGERED`), `TacticalPickup` / `Player.heal()`, Stage Select unlock preservation across New Game, persisted audio preferences, and Top-5 Leaderboard ranking.
3. **Export Deliverables**:
   - **Runnable Fat JAR**: `.\gradlew.bat lwjgl3:jar` → `lwjgl3\build\libs\KLIWON-1.0.0.jar`
   - **Windows `.exe` Bundle (itch.io)**: `.\gradlew.bat lwjgl3:packageWinX64` → `lwjgl3\build\construo\dist\`
