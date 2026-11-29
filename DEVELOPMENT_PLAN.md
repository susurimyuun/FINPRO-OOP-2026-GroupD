# Development Plan: KLIWAN (Duck Hunt-Inspired LibGDX Shooter)

## 1. Executive Summary & Project Context

This document is the living software architecture, UML design, and development specification for **KLIWAN**, a 2.5D fixed-perspective arcade shooter inspired by *Nintendo Duck Hunt*, implemented in **Java (sourceCompatibility 8)** with **LibGDX 1.13.1 (LWJGL3)** in the `FINPRO-OOP-2026-GroupD` repository (`com.groupd.frontend`).

Everything documented below directly reflects the implemented codebase:
- **4 regular enemy archetypes** (*Kuntilanak*, *Kuyang*, *Pocong*, *Genderuwo*) + **Stage 4 Final Boss** (*Buto Ijo*, 3 phases × 50 HP).
- **Strict Air/Ground spatial separation** (`AIR_ZONE` vs. `GROUND_ZONE` split at `HORIZON_Y = 350`).
- **Hit-timer pseudo-3D approach scaling** and `"Hit Player"` damage leading to Game Over & stage restart.
- **15-round Exorcist Pistol** (`1` dmg, `0.5s` auto/manual `R` reload with full-magazine guard) + **10% random shoot-to-equip Sacred Revolver drops** (`8` rounds, `2` dmg, `5.0s` active timer).
- **4-Stage campaign** with persistent auto-save (`PreferencesSaveStorage`), 3-button Main Menu (`Start New Game` with overwrite, `Continue Last Stage`, `Quit`), Victory screen, and async **Spring Boot** score client (`ScoreBackendClient`) with offline fallback.
- Full compliance with the **Netlab OOP Practicum Final Project** requirements: **Four Pillars of OOP** and **6 Design Patterns**, backed by **8 automated behavioral verification suites** (`./gradlew :core:verifyMechanics`).

---

## 2. Alignment with OOP Pillars & Design Patterns

### 2.1 Four Pillars of Object-Oriented Programming
1. **Abstraction**: Abstract classes (`Enemy`, `AirEnemy`, `GroundEnemy`) and interfaces (`MovementStrategy`, `WeaponState`, `InputCommand`, `GameObserver`, `SaveStorage`, `ShootCommand.ShotResolver`, `ScoreBackendClient.Callback`) define behavioral contracts decoupled from rendering, input polling, and storage backends.
2. **Inheritance**:
   - **Enemy Hierarchy**: `Enemy` → `AirEnemy` (`FlyingNormalEnemy`, `FlyingGlassCannonEnemy`) and `Enemy` → `GroundEnemy` (`GroundNormalEnemy`, `GroundTankEnemy`, `ButoIjoBoss`).
   - **Weapon Hierarchy**: `Weapon` (`Exorcist Pistol`: 15 rounds, 1 dmg) → `SacredRevolverWeapon` (`Sacred Revolver`: 8 rounds, 2 dmg).
   - **LibGDX Screens**: `Main` extends `Game`; `MainMenuScreen`, `GameplayScreen`, and `VictoryScreen` extend `ScreenAdapter`.
3. **Polymorphism**:
   - `GameplayScreen` updates, depth-sorts, and renders all active enemies uniformly as `List<Enemy>`, while `ButoIjoBoss` polymorphically overrides `onDamaged()`, `getMinScale()`, `getMaxScale()`, `render()`, and `getDisplayName()`.
   - `Player.getWeapon()` returns the currently active `Weapon` (`defaultWeapon` or temporary `SacredRevolverWeapon`), allowing `ShootCommand`, `ReloadCommand`, and `HudRenderer` to operate across both weapons transparently.
4. **Encapsulation**: Entity state (`currentHp`, `currentAmmo`, `currentHitTimer`, `reloadTimeRemaining`, `specialWeaponTimer`, `currentPhase`, `nextDropThreshold`) is `private` and mutated strictly through validated domain methods (for example, `ReadyState.onManualReload()` blocks reload when `currentAmmo >= maxAmmo`, and `Enemy.getZoneBounds()` returns a defensive copy).

### 2.2 Six Design Patterns (Netlab Curriculum Requirement)
| # | Design Pattern | Implemented Classes & Purpose |
| :--- | :--- | :--- |
| 1 | **Strategy Pattern** | `MovementStrategy` (`HorizontalMovementStrategy`, `VerticalMovementStrategy`) decouples movement trajectories from enemy types while clamping every entity inside its assigned Air or Ground zone. |
| 2 | **Factory Pattern** | `EnemyFactory` (creates all 4 enemy types + `ButoIjoBoss`), `StageWaveGenerator` (generates Stages 1–4 `StageDefinition` queues with exact ratios), and `WeaponDropFactory` (rolls the 10% drop chance and spawns `WeaponDrop` pickups). |
| 3 | **Singleton Pattern** | `GameManager`, `SaveManager`, `AssetLoader`, and `GameEventBus` provide single points of truth for session stats, auto-save persistence, procedural texture/font resources, and event routing. |
| 4 | **Observer Pattern** | `GameEventBus` + `GameObserver` + `GameEvent` decouple gameplay entities from `GameplayScreen` and `HudRenderer` across 19 domain events (`PLAYER_SHOT`, `SHOT_HIT`, `SHOT_MISSED`, `AMMO_CHANGED`, `RELOAD_STARTED`, `RELOAD_COMPLETED`, `RELOAD_BLOCKED_FULL`, `WEAPON_DROPPED`, `WEAPON_PICKUP_COLLECTED`, `WEAPON_EXPIRED`, `ENEMY_SPAWNED`, `ENEMY_KILLED`, `ENEMY_HIT_PLAYER`, `BOSS_PHASE_CHANGED`, `PLAYER_DAMAGED`, `PLAYER_DIED`, `STAGE_STARTED`, `STAGE_CLEARED`, `GAME_WON`). |
| 5 | **State Pattern** | `WeaponState` (`ReadyState`, `ReloadingState`) governs firing and 0.5s reload transitions, while LibGDX `Screen` states (`MainMenuScreen`, `GameplayScreen`, `VictoryScreen`) + `GameplayScreen.ScreenState` (`PLAYING`, `STAGE_CLEAR`, `GAME_OVER`) govern game flow. |
| 6 | **Command Pattern** | `InputCommand` (`ShootCommand` bound to Left Click with `ShotResolver`, `ReloadCommand` bound to `R`) decouples input bindings from weapon and combat resolution logic. |

---

## 3. System Architecture & UML Design

### 3.1 UML Class Diagram — Entities, Weapons, Drops, Enemies & Boss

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
        +isReloading() boolean
        +getStateName() String
    }

    class ReloadingState {
        +onShoot(Weapon weapon) boolean
        +onManualReload(Weapon weapon) boolean
        +update(Weapon weapon, float delta) void
        +isReloading() boolean
        +getStateName() String
    }

    class WeaponDrop {
        -float centerX
        -float baseCenterY
        -float size
        -Weapon weaponToGrant
        -float activeDurationSeconds
        -float lifetimeRemaining
        -float age
        -boolean collected
        +update(float delta) void
        +getRenderCenterY() float
        +getBounds() Rectangle
        +containsPoint(float worldX, float worldY) boolean
        +collectBy(Player player) boolean
        +render(SpriteBatch batch, Texture goldRingTex, BitmapFont smallFont) void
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
        #getMinScale() float
        #getMaxScale() float
        +getApproachProgress() float
        +getApproachScale() float
        +clampInsideZone() void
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
        #onDamaged(int damage, int previousHp, int newHp) void
        #getMinScale() float
        #getMaxScale() float
        +pollPendingWeaponDrop() boolean
        +getCurrentPhase() int
        +getTotalPhases() int
        +getPhaseMaxHp() int
        +getCurrentPhaseHp() int
        +render(SpriteBatch batch, Texture warningRingTex) void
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
        +getPatternName() String
    }

    class VerticalMovementStrategy {
        -float direction
        +move(Enemy enemy, float delta, Rectangle zoneBounds) void
        +getDirection() float
        +getPatternName() String
    }

    Player *-- "1" Weapon : defaultWeapon
    Player o-- "1" Weapon : activeWeapon
    Weapon <|-- SacredRevolverWeapon
    Weapon *-- "1" WeaponState : currentState
    WeaponState <|.. ReadyState
    WeaponState <|.. ReloadingState
    WeaponDrop o-- "1" Weapon : grants
    WeaponDrop ..> Player : equips on shoot

    Enemy --> EnemyType
    Enemy o-- "1" MovementStrategy : movementStrategy
    Enemy ..> Player : attacks on hitTimer 0
    MovementStrategy <|.. HorizontalMovementStrategy
    MovementStrategy <|.. VerticalMovementStrategy

    Enemy <|-- AirEnemy
    Enemy <|-- GroundEnemy
    AirEnemy <|-- FlyingNormalEnemy
    AirEnemy <|-- FlyingGlassCannonEnemy
    GroundEnemy <|-- GroundNormalEnemy
    GroundEnemy <|-- GroundTankEnemy
    GroundEnemy <|-- ButoIjoBoss
```

---

### 3.2 UML Class Diagram — Engine, Factories, Commands, Observer, Persistence & Screens

```mermaid
classDiagram
    direction TB

    class Main {
        -SpriteBatch batch
        -ScoreBackendClient backendClient
        +create() void
        +setScreen(Screen screen) void
        +getBatch() SpriteBatch
        +getBackendClient() ScoreBackendClient
        +dispose() void
    }

    class GameConfig {
        <<utility>>
        +float WORLD_WIDTH$
        +float WORLD_HEIGHT$
        +float HORIZON_Y$
        +Rectangle AIR_ZONE$
        +Rectangle GROUND_ZONE$
        +int PLAYER_MAX_HP$
        +int WEAPON_MAX_AMMO$
        +int WEAPON_SHOT_DAMAGE$
        +float WEAPON_RELOAD_COOLDOWN$
        +float WEAPON_DROP_CHANCE$
        +float WEAPON_DROP_LIFETIME$
        +int SPECIAL_WEAPON_MAX_AMMO$
        +int SPECIAL_WEAPON_SHOT_DAMAGE$
        +float SPECIAL_WEAPON_DURATION$
        +int BOSS_TOTAL_HP$
        +int MIN_STAGE$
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
        +getInstance() GameManager$
        +resetSession(int startStage) void
        +addScore(int points) void
        +recordShotFired() void
        +recordShotHit() void
        +recordKill() void
        +getAccuracyPercent() float
    }

    class AssetLoader {
        <<singleton>>
        -AssetLoader instance$
        -boolean initialized
        +getInstance() AssetLoader$
        +load() void
        +getButoIjoTex() Texture
        +getWeaponDropTex() Texture
        +getSpecialBulletFullTex() Texture
        +getGoldRingTex() Texture
        +dispose() void
    }

    class SaveStorage {
        <<interface>>
        +contains(String key) boolean
        +getInteger(String key, int defaultValue) int
        +getBoolean(String key, boolean defaultValue) boolean
        +putInteger(String key, int value) void
        +putBoolean(String key, boolean value) void
        +flush() void
    }

    class PreferencesSaveStorage {
        -Preferences preferences
        +contains(String key) boolean
        +getInteger(String key, int defaultValue) int
        +getBoolean(String key, boolean defaultValue) boolean
        +putInteger(String key, int value) void
        +putBoolean(String key, boolean value) void
        +flush() void
    }

    class SaveManager {
        <<singleton>>
        -SaveManager instance$
        -SaveStorage storage
        +getInstance() SaveManager$
        +setStorage(SaveStorage storage) void
        +hasSaveData() boolean
        +saveStage(int stageNumber) void
        +loadLastStage() int
        +overwriteNewGame() void
        +updateBestScore(int score) void
        +getBestScore() int
    }

    class ScoreBackendClient {
        -String baseUrl
        -String authToken
        +setAuthToken(String token) void
        +isAuthenticated() boolean
        +submitScoreAsync(String username, int score, int stageReached, Callback callback) void
    }

    class GameEventBus {
        <<singleton>>
        -GameEventBus instance$
        -List~GameObserver~ observers
        +getInstance() GameEventBus$
        +subscribe(GameObserver observer) void
        +unsubscribe(GameObserver observer) void
        +clearObservers() void
        +publish(GameEvent event) void
        +publish(GameEvent event, Object payload) void
    }

    class GameObserver {
        <<interface>>
        +onGameEvent(GameEvent event, Object payload) void
    }

    class GameEvent {
        <<enumeration>>
        PLAYER_SHOT
        SHOT_HIT
        SHOT_MISSED
        AMMO_CHANGED
        RELOAD_STARTED
        RELOAD_COMPLETED
        RELOAD_BLOCKED_FULL
        WEAPON_DROPPED
        WEAPON_PICKUP_COLLECTED
        WEAPON_EXPIRED
        ENEMY_SPAWNED
        ENEMY_KILLED
        ENEMY_HIT_PLAYER
        BOSS_PHASE_CHANGED
        PLAYER_DAMAGED
        PLAYER_DIED
        STAGE_STARTED
        STAGE_CLEARED
        GAME_WON
    }

    class InputCommand {
        <<interface>>
        +execute() boolean
    }

    class ShootCommand {
        -Player player
        -ShotResolver resolver
        -float worldX
        -float worldY
        +execute() boolean
    }

    class ReloadCommand {
        -Player player
        +execute() boolean
    }

    class EnemyFactory {
        -Random random
        +createEnemy(EnemyType type) Enemy
        +createEnemy(EnemyType type, AssetLoader assets) Enemy
    }

    class StageWaveGenerator {
        -Random random
        +createStage(int stageNumber) StageDefinition
    }

    class WeaponDropFactory {
        -Random random
        +rollAndCreateDrop(float x, float y) WeaponDrop
        +rollAndCreateDrop(float x, float y, AssetLoader assets) WeaponDrop
        +createDropAt(float x, float y, AssetLoader assets) WeaponDrop
    }

    class MainMenuScreen {
        -Rectangle startNewGameBtn
        -Rectangle continueBtn
        -Rectangle quitBtn
        -String noticeMessage
        -float noticeTimer
        +render(float delta) void
        +resize(int width, int height) void
    }

    class GameplayScreen {
        -Player player
        -List~Enemy~ activeEnemies
        -List~WeaponDrop~ activeDrops
        -Queue~EnemyType~ pendingSpawns
        -int stageNumber
        -ScreenState screenState
        +resolveShotAt(float worldX, float worldY, int damage) void
        +onGameEvent(GameEvent event, Object payload) void
        +render(float delta) void
        +resize(int width, int height) void
    }

    class HudRenderer {
        -float damageFlashTimer
        -float muzzleFlashTimer
        -float toastTimer
        -String toastMessage
        +onGameEvent(GameEvent event, Object payload) void
        +showToast(String message, float duration) void
        +update(float delta) void
        +render(SpriteBatch batch, Player player, ButoIjoBoss activeBoss, int stageNumber, String stageTitle, int remainingEnemies, float mouseX, float mouseY, boolean showCrosshair) void
    }

    class GameOverOverlay {
        -Rectangle restartButton
        -Rectangle menuButton
        +isRestartClicked(float x, float y) boolean
        +isMenuClicked(float x, float y) boolean
        +render(SpriteBatch batch, int stageNumber, float mouseX, float mouseY) void
    }

    class VictoryScreen {
        -Rectangle playAgainBtn
        -Rectangle mainMenuBtn
        -String backendStatus
        +render(float delta) void
        +resize(int width, int height) void
    }

    Main *-- ScoreBackendClient
    Main ..> AssetLoader : loads and disposes
    Main ..> MainMenuScreen : starts
    MainMenuScreen ..> SaveManager : overwrite and continue
    MainMenuScreen ..> GameplayScreen : transitions
    GameplayScreen ..> VictoryScreen : on Stage 4 clear
    GameplayScreen ..> MainMenuScreen : on ESC or Menu click
    VictoryScreen ..> ScoreBackendClient : async POST /api/scores
    VictoryScreen ..> MainMenuScreen : returns

    SaveManager o-- SaveStorage
    SaveStorage <|.. PreferencesSaveStorage
    GameManager ..> SaveManager : updates best score

    GameEventBus o-- "*" GameObserver
    GameEventBus ..> GameEvent
    GameObserver <|.. GameplayScreen
    GameObserver <|.. HudRenderer

    InputCommand <|.. ShootCommand
    InputCommand <|.. ReloadCommand
    GameplayScreen ..> ShootCommand : invokes on LMB (as ShotResolver)
    GameplayScreen ..> ReloadCommand : invokes on R

    GameplayScreen *-- EnemyFactory
    GameplayScreen *-- StageWaveGenerator
    GameplayScreen *-- WeaponDropFactory
    GameplayScreen *-- HudRenderer
    GameplayScreen *-- GameOverOverlay
    EnemyFactory ..> GameConfig : reads zone and stats
    WeaponDropFactory ..> GameConfig : drop chance and 5s duration
```

---

### 3.3 UML Sequence Diagram — Shooting, Weapon Drop Pickup & Boss Phase Transition

```mermaid
sequenceDiagram
    actor User as Player Input
    participant GS as GameplayScreen
    participant SC as ShootCommand
    participant PL as Player
    participant WP as Weapon (Active)
    participant WD as WeaponDrop
    participant EN as Enemy / ButoIjoBoss
    participant EB as GameEventBus
    participant HUD as HudRenderer

    User->>GS: Left Mouse Click (worldX, worldY)
    GS->>SC: execute()
    SC->>PL: getWeapon().shoot()
    PL->>WP: ReadyState.onShoot(weapon)
    WP->>WP: consumeBullet()
    WP->>EB: publish(PLAYER_SHOT / AMMO_CHANGED)
    EB->>HUD: onGameEvent(PLAYER_SHOT)
    opt currentAmmo == 0
        WP->>WP: enterReloadState() (0.5s)
        WP->>EB: publish(RELOAD_STARTED)
    end
    SC->>GS: resolveShotAt(worldX, worldY, weapon.getShotDamage())

    alt Shot hits an active WeaponDrop
        GS->>WD: collectBy(player)
        WD->>PL: equipTemporaryWeapon(SacredRevolverWeapon, 5.0s)
        PL->>EB: publish(WEAPON_PICKUP_COLLECTED)
        EB->>HUD: Show 5.0s Sacred Revolver bar and 8 heavy rounds
    else Shot hits closest overlapping Enemy / Boss
        GS->>EN: takeShot(damage)
        opt ButoIjoBoss crosses 25 HP milestone (125, 100, 75, 50, 25)
            GS->>GS: pollPendingWeaponDrop() and spawn WeaponDrop at y=435
            GS->>EB: publish(WEAPON_DROPPED)
        end
        alt ButoIjoBoss crosses 50 HP phase threshold
            EN->>EN: advancePhase (15s to 10s to 8s) and resetHitTimer()
            EN->>EB: publish(BOSS_PHASE_CHANGED)
            EB->>HUD: Show enraged phase toast and update Boss bar
        end
        alt Regular Enemy dies (HP reaches 0)
            EN->>EB: publish(ENEMY_KILLED)
            EB->>GS: roll WeaponDropFactory (10 pct) and spawn WeaponDrop
        end
    end
```

---

### 3.4 UML State Diagram — Weapon Reload & Temporary Power Weapon Lifecycle

```mermaid
stateDiagram-v2
    [*] --> ReadyState : Stage Start (15/15 ammo, 1 dmg)

    state ReadyState {
        [*] --> Armed
        Armed --> Armed : Left Click (ammo above 1) - ammo minus 1
        Armed --> Armed : Key R (ammo equals maxAmmo) - blocked
    }

    ReadyState --> ReloadingState : Left Click (last bullet hits 0) - auto-reload 0.5s
    ReadyState --> ReloadingState : Key R (ammo below maxAmmo) - manual reload 0.5s
    ReloadingState --> ReadyState : reloadTimer reaches 0 - replenish to maxAmmo

    note right of ReadyState
        Shooting a WeaponDrop equips SacredRevolverWeapon
        (8/8 ammo, 2 dmg, 5.0s active timer).
        When 5.0s expires, Player automatically reverts
        to the original Exorcist Pistol (15 ammo, 1 dmg).
    end note
```

---

### 3.5 Implemented Repository & Package Structure

```text
FINPRO-OOP-2026-GroupD/
├── core/src/
│   ├── main/java/com/groupd/frontend/
│   │   ├── Main.java                                # Extends com.badlogic.gdx.Game; owns SpriteBatch & ScoreBackendClient
│   │   ├── config/
│   │   │   └── GameConfig.java                      # All virtual viewport, zone, player, weapon, drop, enemy, boss & stage constants
│   │   ├── core/
│   │   │   ├── AssetLoader.java                     # Singleton generating 15 procedural textures & 4 scaled BitmapFonts
│   │   │   ├── GameManager.java                     # Singleton tracking active stage, score, shots fired/hit, accuracy, kills
│   │   │   ├── SaveManager.java                     # Singleton handling auto-save, Continue, New Game overwrite, best score
│   │   │   ├── SaveStorage.java                     # Persistence abstraction interface
│   │   │   └── PreferencesSaveStorage.java          # LibGDX Preferences ("kliwan_groupd_save_v1") storage backend
│   │   ├── entity/
│   │   │   ├── enemy/
│   │   │   │   ├── Enemy.java                       # Abstract base enemy (HP, hitTimer, approach scale, zone clamping, render)
│   │   │   │   ├── AirEnemy.java                    # Abstract Air-zone enemy (strictly bound to AIR_ZONE)
│   │   │   │   ├── GroundEnemy.java                 # Abstract Ground-zone enemy (strictly bound to GROUND_ZONE, H movement)
│   │   │   │   ├── EnemyType.java                   # Enum: 4 regular enemy archetypes + BOSS_BUTO_IJO
│   │   │   │   ├── FlyingNormalEnemy.java           # Air, 3 HP, 3.0s timer, 200 px/s, 15 dmg, 100 pts, H or V
│   │   │   │   ├── FlyingGlassCannonEnemy.java      # Air, 3 HP, 2.0s timer, 300 px/s (1.5x), 20 dmg, 200 pts, H or V
│   │   │   │   ├── GroundNormalEnemy.java           # Ground, 4 HP, 3.0s timer, 180 px/s, 15 dmg, 120 pts, H only
│   │   │   │   ├── GroundTankEnemy.java             # Ground, 6 HP, 5.0s timer, 54 px/s (0.3x), 30 dmg, 300 pts, H only
│   │   │   │   ├── ButoIjoBoss.java                 # Stage 4 Boss: 3x50 HP (150), 15s/10s/8s strikes, 20 dmg, 1500 pts
│   │   │   │   └── movement/
│   │   │   │       ├── MovementStrategy.java        # Strategy Pattern interface
│   │   │   │       ├── HorizontalMovementStrategy.java
│   │   │   │       └── VerticalMovementStrategy.java
│   │   │   ├── item/
│   │   │   │   └── WeaponDrop.java                  # 64x64 shootable drop (6.5s lifetime, grants 5s SacredRevolverWeapon)
│   │   │   └── player/
│   │   │       ├── Player.java                      # 100 HP, original weapon, 5.0s temporary weapon & safe revert
│   │   │       ├── Weapon.java                      # Exorcist Pistol: 15 bullets, 1 dmg, 0.5s reload via WeaponState
│   │   │       ├── SacredRevolverWeapon.java        # Subclass: 8 bullets, 2 dmg, 0.5s reload
│   │   │       └── state/
│   │   │           ├── WeaponState.java             # State Pattern interface
│   │   │           ├── ReadyState.java              # Fires, auto-reloads at 0, blocks 'R' at full ammo
│   │   │           └── ReloadingState.java          # Ticks 0.5s reload timer & replenishes full ammo
│   │   ├── factory/
│   │   │   ├── EnemyFactory.java                    # Creates all 4 regular enemies + ButoIjoBoss
│   │   │   ├── StageWaveGenerator.java              # Creates Stages 1-4 StageDefinition queues
│   │   │   └── WeaponDropFactory.java               # 10% drop roll & WeaponDrop instantiation
│   │   ├── input/
│   │   │   ├── InputCommand.java                    # Command Pattern interface
│   │   │   ├── ShootCommand.java                    # Left-click command + ShotResolver interface
│   │   │   └── ReloadCommand.java                   # 'R' key manual reload command
│   │   ├── network/
│   │   │   └── ScoreBackendClient.java              # Async HTTP POST /api/scores (3s timeout, Bearer auth, offline fallback)
│   │   ├── observer/
│   │   │   ├── GameEvent.java                       # 19 domain events
│   │   │   ├── GameObserver.java                    # Observer interface
│   │   │   └── GameEventBus.java                    # Singleton Event Bus subject
│   │   └── screen/
│   │       ├── MainMenuScreen.java                  # 3 Buttons (Start New Game, Continue Last Stage, Quit) + Best Score
│   │       ├── GameplayScreen.java                  # Arena loop, depth-sorted enemies, drops, boss phases, particles, overlays
│   │       └── ui/
│   │           ├── HudRenderer.java                 # Top/bottom HUD, 15/8 ammo icons, 0.5s reload bar, Boss HUD, 5s weapon bar
│   │           ├── GameOverOverlay.java             # Restart Stage (Click / Enter / Space) & Main Menu overlay
│   │           └── VictoryScreen.java               # Post-Stage 4 stats, Play Again, Main Menu & backend sync status
│   └── test/java/com/groupd/frontend/
│       └── GameVerificationRunner.java              # 8 automated behavioral verification suites (./gradlew :core:verifyMechanics)
└── lwjgl3/src/main/java/com/groupd/frontend/lwjgl3/
    ├── Lwjgl3Launcher.java                          # Desktop entry point: "KLIWAN - OOP Group D", 1280x720, VSync
    └── StartupHelper.java                           # Cross-platform JVM startup helper
```

---

## 4. Detailed Feature & Behavioral Specifications (Exact Code Values)

### 4.1 Screen Partitioning: Air Zone vs. Ground Zone
The stage viewport (`1280 × 720` virtual resolution using LibGDX `FitViewport`) is divided at `HORIZON_Y = 350f` into two strict, non-overlapping bounding rectangles defined in `GameConfig`:
- **Air (Sky) Zone (`AIR_ZONE`)**: `x: 20..1260`, `y: 360..660` (`1240 × 300` px).
  - Only `FlyingNormalEnemy` and `FlyingGlassCannonEnemy` spawn and move inside `AIR_ZONE`.
  - `VerticalMovementStrategy` bounces strictly off `y = 360 + halfH` and `y = 660 - halfH`, and `Enemy.clampInsideZone()` runs every frame after movement and scaling so flying enemies never enter the Ground Zone.
- **Ground Zone (`GROUND_ZONE`)**: `x: 20..1260`, `y: 50..340` (`1240 × 290` px).
  - Only `GroundNormalEnemy`, `GroundTankEnemy`, and `ButoIjoBoss` spawn and move inside `GROUND_ZONE`.
  - Ground enemies move strictly horizontally (`HorizontalMovementStrategy`) and never cross into the Air Zone.

### 4.2 Enemy & Boss Behavioral Matrix (Exact `GameConfig` Values)

| Enemy Type | Spawn Zone | Base Size (px) | HP (Dmg) | Hit Timer | Movement Pattern | Effective Speed | Attack Dmg | Score |
| :--- | :--- | :---: | :---: | :---: | :--- | :--- | :---: | :---: |
| **Flying Normal** (*Kuntilanak*) | Air Zone | `72 × 78` | `3` | `3.0s` | Purely Horizontal **OR** Vertical (random on spawn) | `200 px/s` ($1.0\times$ air) | `15` | `100` |
| **Flying Glasscannon** (*Kuyang*) | Air Zone | `66 × 70` | `3` | `2.0s` | Purely Horizontal **OR** Vertical (random on spawn) | `300 px/s` ($1.5\times$ air) | `20` | `200` |
| **Ground Normal** (*Pocong*) | Ground Zone | `68 × 82` | `4` | `3.0s` | Strictly Horizontal (Left $\leftrightarrow$ Right) | `180 px/s` ($1.0\times$ ground) | `15` | `120` |
| **Ground Tank** (*Genderuwo*) | Ground Zone | `92 × 92` | `6` | `5.0s` | Strictly Horizontal (Left $\leftrightarrow$ Right) | `54 px/s` ($0.3\times$ ground) | `30` | `300` |
| **Final Boss** (*Buto Ijo* — Stage 4) | Ground Zone | `136 × 154` | `3 × 50` (`150`) | `15.0s` / `10.0s` / `8.0s` | Strictly Horizontal (Left $\leftrightarrow$ Right) | `105` / `145` / `185 px/s` | `20` | `1500` |

### 4.3 Enemy Approach Scaling (`hitTimer`) & "Hit Player" Behavior
- **Approach Scaling Formula**:
  Each enemy counts `currentHitTimer` down from `maxHitTimer` toward `0`. Its visual and hitbox scale interpolates linearly from `minScale` to `maxScale`:
  $$\text{progress} = 1.0 - \max\left(0.0, \frac{\text{currentHitTimer}}{\text{maxHitTimer}}\right)$$
  $$\text{scale} = \text{SCALE}_{\min} + (\text{SCALE}_{\max} - \text{SCALE}_{\min}) \times \text{progress}$$
  - Regular enemies: `ENEMY_MIN_SCALE = 0.60f`, `ENEMY_MAX_SCALE = 1.65f`.
  - `ButoIjoBoss`: `BOSS_MIN_SCALE = 0.75f`, `BOSS_MAX_SCALE = 1.45f`.
  - Active enemies are depth-sorted by `getApproachScale()` ascending before rendering so closer enemies render in front, and a pulsing red warning halo appears during the final `35%` (`progress >= 0.65f`) of an enemy's hit timer. Regular enemy HP bars remain hidden to preserve horror tension.
- **"Hit Player" Action (`currentHitTimer <= 0`)**:
  - Calls `attackPlayer(player)` → reduces `player.currentHp` by `attackDamage`, triggers red screen damage vignette (`0.35s`) + camera shake (`0.25s`), publishes `ENEMY_HIT_PLAYER`, and resets `currentHitTimer = maxHitTimer` so the player must defeat every enemy to clear the stage.
- **Game Over & Stage Restart (`Player HP == 0`)**:
  - When `player.isDead()`, `GameplayScreen` transitions to `ScreenState.GAME_OVER` and displays `GameOverOverlay` (`Restart Stage X` button, `ENTER`/`SPACE` quick restart, or `Main Menu`). Restarting resets player HP to `100`, ammo to `15/15`, active drops, and stage waves.

### 4.4 Player, Weapons & Shoot-to-Equip Weapon Drops
- **Player Health**: `PLAYER_MAX_HP = 100`.
- **Original Weapon (`Exorcist Pistol`)**: `WEAPON_MAX_AMMO = 15`, `WEAPON_SHOT_DAMAGE = 1`, `WEAPON_RELOAD_COOLDOWN = 0.5f`.
- **Shooting (`Left Mouse Click` → `ShootCommand`)**:
  - Allowed only in `ReadyState` when `currentAmmo > 0`.
  - Decrements `currentAmmo` by `1` and delegates to `GameplayScreen.resolveShotAt(worldX, worldY, damage)`:
    1. Checks active `WeaponDrop` pickups first so shooting a drop reliably equips it.
    2. Otherwise checks active enemies, hitting the overlapping enemy closest to the player (highest `getApproachScale()`).
- **Auto-Reload & Manual Reload (`R` → `ReloadCommand`)**:
  - **Auto-Reload**: Firing the final bullet (`currentAmmo == 0`) immediately transitions to `ReloadingState` for `0.5s`, blocking shots until ammo replenishes to `maxAmmo`.
  - **Manual Reload (`R`)**: Blocked when `currentAmmo == maxAmmo` (publishes `RELOAD_BLOCKED_FULL` toast `"MAGAZINE FULL (15/15)"` or `"(8/8)"`); enters `ReloadingState` for `0.5s` when `0 < currentAmmo < maxAmmo`.
- **Dropped Power Weapon (`SacredRevolverWeapon` via `WeaponDrop`)**:
  - **Drop Rate**: `WEAPON_DROP_CHANCE = 0.10f` (`10%`) on regular enemy kill; on Stage 4, `ButoIjoBoss` deterministically triggers drops every `25` HP lost (`125`, `100`, `75`, `50`, `25` HP, capped at `< 2` active drops on screen, spawned at `y = 435` offset `±210px` from the boss).
  - **Pickup Behavior**: `64 × 64` px bobbing golden relic (`"SHOOT! 2x DMG"`) with `WEAPON_DROP_LIFETIME = 6.5s` (blinking during the final `1.5s`). The player **must shoot it** to equip the weapon.
  - **Stats & Revert**: `SPECIAL_WEAPON_MAX_AMMO = 8`, `SPECIAL_WEAPON_SHOT_DAMAGE = 2`, `SPECIAL_WEAPON_RELOAD_COOLDOWN = 0.5f`, active for `SPECIAL_WEAPON_DURATION = 5.0f` seconds (shooting another drop while active refreshes the `5.0s` timer and refills `8/8` rounds). Upon expiration, `Player.revertToDefaultWeapon()` returns to the original `15`-round weapon (automatically resetting it to `15/15` if it had been left empty/reloading when the drop was collected on the last bullet).

### 4.5 4-Stage Campaign Progression & Exact Wave Config (`StageWaveGenerator`)
Entering any stage auto-saves via `SaveManager.saveStage(stageNumber)`. Clearing a stage triggers a `2.2s` `STAGE_CLEAR` celebration banner and auto-saves `stageNumber + 1` (or transitions to `VictoryScreen` after Stage 4). Each stage spawns up to `2` initial enemies immediately on load and caps empty-board spawn delay at `0.35s`:

| Stage | In-Game Title | Total Enemies | Exact Composition | Max Concurrent | Spawn Interval |
| :---: | :--- | :---: | :--- | :---: | :---: |
| **1** | `STAGE 1: HAUNTED COURTYARD` | `12` | `6` Flying Normal + `6` Ground Normal (`100%` normal) | `3` | `1.50s` |
| **2** | `STAGE 2: NIGHT OF TERROR` | `16` | `6` Flying Normal + `6` Ground Normal (`75%`) + `2` Glasscannon + `2` Tank (`25%`) | `4` | `1.35s` |
| **3** | `STAGE 3: ELITE SWARM` | `24` | `9` Glasscannon + `9` Tank (`18` elite) + `3` Flying Normal + `3` Ground Normal (`6` normal) — **exact 3:1 ratio** | `4` | `1.15s` |
| **4** | `STAGE 4: BUTO IJO` *(Final)* | `1` | `1` `ButoIjoBoss` (`3` phases × `50` HP = `150` HP; `15s` → `10s` → `8s` strikes; phase-break stagger & `25`-HP weapon drops) | `1` | `1.00s` |

### 4.6 Main Menu, Controls & Auto-Save Flow (`MainMenuScreen` & `SaveManager`)
- **Controls**: `[Left Click]` Shoot, `[R]` Manual Reload (`0.5s`, when `< maxAmmo`), `[ESC]` Return to Main Menu (preserving auto-save), `[ENTER]` / `[SPACE]` Quick Restart on Game Over.
- **Persistent Storage**: `PreferencesSaveStorage` stores `has_save`, `last_stage` (`1`–`4`), and `best_score` in LibGDX Preferences `"kliwan_groupd_save_v1"`.
- **Main Menu (3 Buttons + Best Score / Auto-Save Status)**:
  1. **Start New Game**: Calls `SaveManager.getInstance().overwriteNewGame()` (overwrites existing save back to Stage `1`), resets `GameManager`, and launches `GameplayScreen(1)`.
  2. **Continue Last Stage**: Active when `hasSaveData()` is `true` (`"CONTINUE LAST STAGE (STAGE X)"`), loading Stage `X` directly; when no save exists yet, renders muted (`"CONTINUE LAST STAGE (NO SAVE)"`) and displays a `2.5s` hint if clicked.
  3. **Quit**: Calls `Gdx.app.exit()` cleanly.
- **Victory Screen (`VictoryScreen`)**: Shown after defeating `ButoIjoBoss` on Stage 4; displays Final Score, Ghosts Banished, Accuracy %, Best Score, Play Again (Stage 1), Main Menu, and async `ScoreBackendClient` sync status (`POST /api/scores`, default `http://localhost:8080`, graceful offline message if unreachable).

---

## 5. Development Phases & Implementation Status

The project follows **6 dependency-ordered phases** aligned with the 4-member team structure:

### 5.1 Phase Dependency Flow

```mermaid
flowchart LR
    P1["Phase 1: Core Engine & Zone Foundation"]
    P2["Phase 2: Player, Weapons & Drops"]
    P3["Phase 3: Enemy AI, Zones & Boss"]
    P4["Phase 4: Stages 1-4, Save & Main Menu"]
    P5["Phase 5: HUD, Art/Audio & Spring Boot"]
    P6["Phase 6: Testing, Balancing & Packaging"]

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
| **Phase 1: Core Engine & Zone Foundation** | `Lwjgl3Launcher` (`1280×720`), `Main` (`Game`), `GameConfig` (Air/Ground zones & constants), `GameManager`, `AssetLoader`, `GameEventBus` / `GameObserver` / `GameEvent`, `SaveStorage`. | **Implemented** |
| **Phase 2: Player, Weapons & Shootable Drops** | `Player` (`100` HP, `5.0s` temporary weapon timer), `Weapon` (`15` rounds, `1` dmg, `0.5s` reload via `ReadyState`/`ReloadingState`), `SacredRevolverWeapon` (`8` rounds, `2` dmg), `WeaponDrop` & `WeaponDropFactory` (`10%` drop, shoot-to-equip), `ShootCommand` & `ReloadCommand`. | **Implemented** |
| **Phase 3: Enemy AI, Zones & Final Boss** | `Enemy`, `AirEnemy`, `GroundEnemy`, `HorizontalMovementStrategy` & `VerticalMovementStrategy` (strict zone clamping), 4 regular enemies (`3`/`3`/`4`/`6` HP), `ButoIjoBoss` (`3×50` HP, `15s`/`10s`/`8s` strikes, `25`-HP weapon drops), `EnemyFactory`. | **Implemented** |
| **Phase 4: Stages 1–4, Auto-Save & Screens** | `StageWaveGenerator` (Stages 1–4 including Stage 3's exact `3:1` ratio & Stage 4 solo Boss), `SaveManager` + `PreferencesSaveStorage`, `MainMenuScreen`, `GameplayScreen`, `GameOverOverlay`, `VictoryScreen`. | **Implemented** |
| **Phase 5: HUD, Art/Audio & Spring Boot** | `HudRenderer` (HP, dynamic `15`/`8` bullets, `0.5s` reload bar, `5.0s` Sacred Revolver bar, 3-segment Buto Ijo Boss HUD), procedural *KLIWAN* sprites in `AssetLoader`, async `ScoreBackendClient` with offline fallback. *(Remaining: optional custom PNG/audio asset swaps in `assets/` and standalone Spring Boot backend server deployment.)* | **Core Implemented** |
| **Phase 6: QA Testing & Release Packaging** | 8 automated verification suites (`./gradlew :core:verifyMechanics`), LWJGL3 runtime smoke test, runnable JAR (`lwjgl3:jar`), Construo Windows `.exe` config (`lwjgl3:packageWinX64`). *(Remaining: final `.exe` export, itch.io page publish & YouTube presentation video.)* | **Verified / Packaging Ready** |

### 5.3 Team Responsibility Matrix Across Phases

| Team Member | Role (from GDD) | Primary Phase Ownership & Contributions |
| :--- | :--- | :--- |
| **Affan** | Enemy Feature | **Lead: Phase 3** (`Enemy` / `AirEnemy` / `GroundEnemy`, 4 regular enemies, `ButoIjoBoss` 3-phase boss, `MovementStrategy` & zone clamping, `EnemyFactory`) + supports **Phase 1** (`GameConfig`) and **Phase 4** (`StageWaveGenerator`). |
| **Navil** | Player Feature | **Lead: Phase 2** (`Player`, `Weapon`, `SacredRevolverWeapon`, `WeaponState`, `WeaponDrop` / `WeaponDropFactory`, `ShootCommand` / `ReloadCommand`) + supports **Phase 1** (`GameEventBus`) and **Phase 5** (`ScoreBackendClient` / Spring Boot integration). |
| **Shannisa** | UI/UX & Visuals | **Lead: Phase 4** (`MainMenuScreen`, `SaveManager`, `PreferencesSaveStorage`, `VictoryScreen`) + **Phase 5** (*KLIWAN* backgrounds, enemy & Buto Ijo sprites). |
| **Said** | UI/UX & Integration | **Lead: Phase 5 & 6** (`HudRenderer`, Boss HUD & power-weapon countdown bar, `GameOverOverlay`, cross-module integration, playtesting, balancing, and itch.io `.exe`/JAR packaging). |

---

## 6. Verification, Build & Export Commands

1. **Run the Game (Desktop LWJGL3)**:
   ```powershell
   .\gradlew.bat lwjgl3:run
   ```
2. **Build & Run All 8 Automated Mechanics Verification Suites** ([GameVerificationRunner.java](core/src/test/java/com/groupd/frontend/GameVerificationRunner.java)):
   ```powershell
   .\gradlew.bat build :core:verifyMechanics
   ```
   - **Suite 1 — Enemy Archetype Stats**: Verifies exact shot-to-kill counts (`3`, `3`, `4`, `6`), hit timers (`3.0s`, `2.0s`, `3.0s`, `5.0s`), and speed multipliers (`1.0x`, `1.5x`, `1.0x`, `0.3x`).
   - **Suite 2 — Strict Zone Separation**: Verifies flying enemies stay strictly inside `AIR_ZONE` across 300 frames with both `HORIZONTAL` and `VERTICAL` patterns, and ground enemies stay strictly inside `GROUND_ZONE` moving strictly `HORIZONTAL`.
   - **Suite 3 — Approach Scaling & Game Over**: Verifies scale monotonically increases as `hitTimer -> 0`, dealing damage on `0` and firing `ENEMY_HIT_PLAYER` & `PLAYER_DIED` at `0 HP`.
   - **Suite 4 — 15-Bullet Weapon & 0.5s Reload Rules**: Verifies `R` is blocked at `15/15`, manual reload at `14/15` takes `0.5s`, and firing all `15` bullets auto-reloads for `0.5s`.
   - **Suite 5 — Stage 1–3 Distributions**: Verifies Stage 1 (`6+6` normal only), Stage 2 (`12` normal : `4` elite), and Stage 3 (`18` elite : `6` normal = exact `3:1`).
   - **Suite 6 — Auto-Save & Menu Flow**: Verifies auto-save for Stages `2`–`4`, Continue loading, and New Game overwriting back to Stage `1`.
   - **Suite 7 — Dropped Power Weapon**: Verifies ~10% drop rate across 10,000 trials, shoot-to-equip requirement, `8` rounds, `2` damage/shot (kills 6-HP Tank in 3 shots), `5.0s` revert to original `15`-round weapon, and last-bullet (`1/15`) pickup recovery.
   - **Suite 8 — Stage 4 Final Boss (`ButoIjoBoss`)**: Verifies Stage 4 spawns exactly `1` enemy (`ButoIjoBoss`), `3 × 50 = 150` HP, exact `15.0s` / `10.0s` / `8.0s` strike timers with phase-break resets, `GROUND_ZONE` clamping, `20` attack damage, and all `5` milestone weapon drop triggers.
3. **Export Deliverables**:
   - **Runnable Fat JAR**: `.\gradlew.bat lwjgl3:jar` → `lwjgl3\build\libs\GROUPD_OOP-1.0.0.jar`
   - **Windows `.exe` Bundle (itch.io)**: `.\gradlew.bat lwjgl3:packageWinX64` → `lwjgl3\build\construo\dist\`
