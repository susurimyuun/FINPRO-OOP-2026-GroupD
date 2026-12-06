# KLIWON — Indonesian Folklore Exorcist Shooter

**KLIWON** is a 2D rail-shooter built in pure Java 8 and **LibGDX** for the **OOP Final Project (Group D)**. Players defend the night across 3 escalating stages culminating in the **Stage 3: Elite Swarm** onslaught, featuring strict Air/Ground spatial separation, aspect-accurate trimmed hand-painted folklore ghost artwork (*Kuntilanak*, *Kuyang*, *Pocong*, *Genderuwo*) over a haunted photo backdrop, culturally authentic ghost movement (*Pocong* hopping, *Kuntilanak* swooping), shootable survival-horror pickups (**Special Gun**, **Medkit**, **Adderall**), 13 spatial/event SFX & 3 looping BGM tracks (Main Menu, Night, Stage Clear), unified analog-horror typography baked from `assets/fonts/poster.ttf` (*Cutive Mono*, `80px` mipmapped atlas across every screen), a cohesive 5-swatch **Colorways** menu palette (*Red Velvet*, *Bleached Bone Dry*, *Real Buttercream*, *Aged Brass Fixture*, *Warm Charcoal Soot*), an animated ritual `LoadingScreen`, an 8-layer choreographed analog-horror dossier main menu, naturally integrated torn-paper stage banners & clipboard overlays (`label_paper.png`, `paper_board.png`, `clipboard.png`), an open floating horror HUD (`HudSkin` with paper badges, painted heart/HP bar + delayed-drain trail, stitched-parchment weapon & ammo panels featuring the `ammo.png` ammo-box emblem, equipped `special_gun.png` icon, and RE4 hollow-outline bullets), high-contrast flashlight vignette, and all-black GLSL pixel-dissolve disintegration.

## Controls
| Input | Action |
| :--- | :--- |
| **Left Click (LMB)** | Shoot at crosshair |
| **Right Click (RMB)** or **R** | Manual 0.5s Reload (when ammo < max) |
| **ESC** | Pause / Resume clipboard menu (clean headerless clip layout with SFX/BGM volume controls) |
| **M** | Toggle audio mute (persisted across sessions) |
| **F3** | Toggle live Debug Overlay (Air/Ground zones, hitboxes, FPS, draw calls, pool telemetry) |
| **SPACE / ENTER** | Jump Stage Intro banners to 3..2..1 Countdown / Quick Restart on Game Over |

## Run & Verify
```powershell
# Run the desktop game (LWJGL3) — connects to the hosted Railway Spring Boot backend by default
.\gradlew.bat lwjgl3:run

# Build the HTML5/WebGL browser version via TeaVM (outputs to teavm/build/dist/webapp/)
.\gradlew.bat teavm:build

# Run the automated 10-suite mechanics & backend-contract verification runner
.\gradlew.bat core:verifyMechanics

# Compile or run the standalone Spring Boot Scoring Backend locally (after setting backend/src/main/resources/application.properties)
.\backend\gradlew.bat -p backend compileJava
.\backend\gradlew.bat -p backend bootRun
```
*(On macOS/Linux, replace `.\gradlew.bat` / `.\backend\gradlew.bat` with `./gradlew` / `./backend/gradlew`. Override the backend URL with `-Dkliwon.backend.url=http://localhost:8080`.)*

## Key Features
- **3 Escalating Stages + Stage Select:** Haunted Courtyard → Night of Terror → **Stage 3: Elite Swarm** (Final Stage — exact `3:1` elite-to-normal ratio). Unlocked stages are replayable from Main Menu Stage Select.
- **Shootable Tactical Pickups:** 10% **Special Gun** (`special_gun.png`, 8 rounds, 2x DMG, 5.0s, shown in the bottom-left HUD while active), **Medkit** (`medkit.png`, +25 HP heal), and **Adderall** (`adderal.png`, 4.5s enemy time-slow), paired with the survival-horror `ammo.png` emblem in the bottom-right HUD ammo panel.
- **Choreographed 8-Layer Dossier Main Menu, Stage Select & Leaderboard:** 8 independent trilinear-mipmapped layers (`assets/ui/menu/*.png`) with `MenuAnimations` staggered pop-in entrance, gentle portrait sway & polaroid float, opposing parallax, `1.07x` hover lift/tilt on `PLAY` / `EXIT?`, fade-to-black exit curtain, `Cutive Mono` inline `NAME:` typing on `file.png`, `CONFIDENTIAL` stamp → Case Files (New Game, Continue & unlocked Stages 1–3), `portrait.png` → Top-5 Hall of Exorcists leaderboard, `ghost.png`/`mystery.png` → folklore evidence notes, and Spring Boot backend sync (with offline fallback).
- **Stage Clear Bonuses & Combo Multipliers:** Hit streak multipliers (`5+ -> 1.5x`, `10+ -> 2.0x`, `20+ -> 3.0x`), plus `+300` No-Damage and `+200` Sharp-Aim (`>=70%`) stage bonuses.
- **HTML5/WebGL Browser Build (`teavm/` & `itch-build.zip`):** Built with `gdx-teavm 1.1.0` (TeaVM `0.11.0`) for zero-download browser play on itch.io with responsive full-frame canvas, right-click context menu suppression (`[RMB]` Reload), WebGL 1.0/2.0 NPOT texture safety, Web Audio autoplay resume, and live HTTPS/CORS Railway cloud leaderboard sync.
- **Spring Boot + PostgreSQL Cloud Scoring Backend (`backend/`):** Full standalone Spring Boot 4.1.1 REST API (`GET /api/health`, `POST /api/scores`, `GET /api/scores/leaderboard?limit=N`, `GET /api/scores/highest`, `GET /api/scores/recent`, `GET /api/scores/above/{minValue}`, `DELETE /api/scores/{scoreId}`, `Dockerfile`, and `KLIWON_Scores_API.postman_collection.json`), wired to `ScoreBackendClient` / `ScoreEntry` / `ScoreJsonCodec` for live Cloud Leaderboard sync across `MainMenuScreen`, `GameplayScreen`, `LeaderboardOverlay`, and `VictoryScreen` with automatic local offline fallback.

## Architecture & OOP Design Patterns
- **Singleton:** `GameManager`, `GameEventBus`, `AssetLoader`, `SaveManager`
- **Observer:** `GameEventBus` (zero-GC `SnapshotArray`), `AudioManager`, `HudRenderer`, `ComboTracker`
- **Strategy:** `MovementStrategy` (`HorizontalMovementStrategy`, `VerticalMovementStrategy`, `HoppingHorizontalStrategy`, `SineWaveHorizontalStrategy`) & `HudSkin` (`KliwonSkin`, `ClassicSkin`)
- **State:** `WeaponState` (`ReadyState`, `ReloadingState`) & `GameplayScreen.ScreenState`
- **Factory:** `EnemyFactory`, `WeaponDropFactory`, `TacticalPickupFactory`, `StageWaveGenerator`, `HudSkinFactory`
- **Command:** `InputCommand` (`ShootCommand`, `ReloadCommand`)
- **Object Pool:** `VfxManager` (`Pool<Spark>`, `Pool<Disintegration>`, `Pool<FloatingText>`, `Pool<AmbientWisp>`)
- **Memento:** `StageSnapshot` captured/restored by `GameManager` on stage entry and restart

See [`context.md`](context.md) for the complete changelog of pure-LibGDX upgrades.
