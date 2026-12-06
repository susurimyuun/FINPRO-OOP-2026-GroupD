# KLIWON — Indonesian Folklore Exorcist Shooter

**KLIWON** is a 2D rail-shooter built in pure Java 8 and **LibGDX** for the **OOP Final Project (Group D)**. Players defend the night across 4 escalating stages culminating in a 3-phase battle against **Buto Ijo**, featuring strict Air/Ground spatial separation, culturally authentic ghost movement (*Pocong* hopping, *Kuntilanak* swooping), shootable sacred relics (*Sacred Revolver*, *Holy Talisman*, *Spirit Bell*), spatial SFX & looping *Pelog*-inspired night/boss BGM, custom outlined typography, and object-pooled visual effects.

## Controls
| Input | Action |
| :--- | :--- |
| **Left Click (LMB)** | Shoot at crosshair |
| **Right Click (RMB)** or **R** | Manual 0.5s Reload (when ammo < max) |
| **ESC** | Pause / Resume menu (with SFX/BGM volume controls) |
| **M** | Toggle audio mute (persisted across sessions) |
| **F3** | Toggle live Debug Overlay (Air/Ground zones, hitboxes, FPS, draw calls, pool telemetry) |
| **SPACE / ENTER** | Jump Stage Intro banners to 3..2..1 Countdown / Quick Restart on Game Over |

## Run & Verify
```powershell
# Run the desktop game (LWJGL3)
.\gradlew.bat lwjgl3:run

# Run the automated 10-suite mechanics verification runner
.\gradlew.bat core:verifyMechanics
```
*(On macOS/Linux, replace `.\gradlew.bat` with `./gradlew`.)*

## Key Features
- **4 Escalating Stages + Stage Select:** Haunted Courtyard → Night of Terror → Elite Swarm (exact 3:1 elite ratio) → Stage 4 Solo Boss (**Buto Ijo**). Unlocked stages are replayable from Main Menu Stage Select.
- **Boss Mechanics (*Buto Ijo*):** 3 phases × 50 HP, escalating dash/feint movement, Phase 2/3 minion summons, periodic Sacred Revolver + relic drops, and an **interruptible charge stagger** (5 hits during his final 2.2s charge pushes back his strike by +3.0s and awards +250 pts).
- **Shootable Sacred Relics:** 10% **Sacred Revolver** (8 rounds, 2x DMG, 5.0s), **Holy Talisman** (+25 HP heal), and **Spirit Bell** (4.5s enemy time-slow).
- **Stage Select & Top-5 Arcade Leaderboard:** Replay unlocked stages, edit your Exorcist name, track your Top-5 local Hall of Exorcists, and sync with the Spring Boot backend (with offline fallback).
- **Stage Clear Bonuses & Combo Multipliers:** Hit streak multipliers (`5+ -> 1.5x`, `10+ -> 2.0x`, `20+ -> 3.0x`), plus `+300` No-Damage and `+200` Sharp-Aim (`>=70%`) stage bonuses.

## Architecture & OOP Design Patterns
- **Singleton:** `GameManager`, `GameEventBus`, `AssetLoader`, `SaveManager`
- **Observer:** `GameEventBus` (zero-GC `SnapshotArray`), `AudioManager`, `HudRenderer`, `ComboTracker`
- **Strategy:** `MovementStrategy` (`HorizontalMovementStrategy`, `VerticalMovementStrategy`, `HoppingHorizontalStrategy`, `SineWaveHorizontalStrategy`, `BossEnrageMovementStrategy`)
- **State:** `WeaponState` (`ReadyState`, `ReloadingState`) & `GameplayScreen.ScreenState`
- **Factory:** `EnemyFactory`, `WeaponDropFactory`, `TacticalPickupFactory`, `StageWaveGenerator`
- **Command:** `InputCommand` (`ShootCommand`, `ReloadCommand`)
- **Object Pool:** `VfxManager` (`Pool<Spark>`, `Pool<Disintegration>`, `Pool<FloatingText>`, `Pool<AmbientWisp>`)
- **Memento:** `StageSnapshot` captured/restored by `GameManager` on stage entry and restart

See [`context.md`](context.md) for the complete changelog of pure-LibGDX upgrades.
