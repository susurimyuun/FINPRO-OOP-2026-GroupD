package com.groupd.frontend;

import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.ComboTracker;
import com.groupd.frontend.core.GameManager;
import com.groupd.frontend.core.SaveManager;
import com.groupd.frontend.core.SaveStorage;
import com.groupd.frontend.entity.enemy.ButoIjoBoss;
import com.groupd.frontend.entity.enemy.Enemy;
import com.groupd.frontend.entity.enemy.EnemyType;
import com.groupd.frontend.entity.enemy.FlyingGlassCannonEnemy;
import com.groupd.frontend.entity.enemy.FlyingNormalEnemy;
import com.groupd.frontend.entity.enemy.GroundNormalEnemy;
import com.groupd.frontend.entity.enemy.GroundTankEnemy;
import com.groupd.frontend.entity.enemy.movement.BossEnrageMovementStrategy;
import com.groupd.frontend.entity.enemy.movement.HoppingHorizontalStrategy;
import com.groupd.frontend.entity.enemy.movement.HorizontalMovementStrategy;
import com.groupd.frontend.entity.enemy.movement.SineWaveHorizontalStrategy;
import com.groupd.frontend.entity.enemy.movement.VerticalMovementStrategy;
import com.groupd.frontend.entity.item.TacticalPickup;
import com.groupd.frontend.entity.item.WeaponDrop;
import com.groupd.frontend.entity.player.Player;
import com.groupd.frontend.entity.player.SacredRevolverWeapon;
import com.groupd.frontend.entity.player.Weapon;
import com.groupd.frontend.factory.EnemyFactory;
import com.groupd.frontend.factory.StageWaveGenerator;
import com.groupd.frontend.factory.TacticalPickupFactory;
import com.groupd.frontend.factory.WeaponDropFactory;
import com.groupd.frontend.input.ReloadCommand;
import com.groupd.frontend.input.ShootCommand;
import com.groupd.frontend.network.ScoreBackendClient;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameEventBus;
import com.groupd.frontend.observer.GameObserver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Automated zero-dependency behavioral test suite verifying core
 * requirements of KLIWON:
 * - 4 Enemy specs (HP, Hit Timer, Speed ratios, Movement patterns)
 * - Strict Air vs. Ground zone clamping (never cross boundaries)
 * - Consistent enemy sizing & "Hit Player" damage -> Game Over
 * - 15-bullet Weapon, Left-click shoot, 0.5s Auto-Reload, 0.5s Manual 'R' Reload &
 *   full-ammo guard
 * - 4-Stage wave composition (Stage 1 normal only, Stage 2 mostly normal, Stage
 *   3 exact 3:1 ratio, Stage 4 Buto Ijo 3-phase boss)
 * - Auto-save, Continue Last Stage, New Game save overwrite, Memento rollback,
 *   ComboTracker event ordering, and SnapshotArray EventBus resilience
 */
public class GameVerificationRunner {

    private static class InMemorySaveStorage implements SaveStorage {
        private final Map<String, Object> map = new HashMap<String, Object>();

        @Override
        public boolean contains(String key) {
            return map.containsKey(key);
        }

        @Override
        public int getInteger(String key, int defaultValue) {
            Object val = map.get(key);
            return val instanceof Integer ? ((Integer) val).intValue() : defaultValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defaultValue) {
            Object val = map.get(key);
            return val instanceof Boolean ? ((Boolean) val).booleanValue() : defaultValue;
        }

        @Override
        public void putInteger(String key, int value) {
            map.put(key, Integer.valueOf(value));
        }

        @Override
        public void putBoolean(String key, boolean value) {
            map.put(key, Boolean.valueOf(value));
        }

        @Override
        public String getString(String key, String defaultValue) {
            Object val = map.get(key);
            return val instanceof String ? (String) val : defaultValue;
        }

        @Override
        public void putString(String key, String value) {
            map.put(key, value);
        }

        @Override
        public float getFloat(String key, float defaultValue) {
            Object val = map.get(key);
            return val instanceof Float ? ((Float) val).floatValue() : defaultValue;
        }

        @Override
        public void putFloat(String key, float value) {
            map.put(key, Float.valueOf(value));
        }

        @Override
        public void flush() {
            // No-op in memory
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Running KLIWON Automated Mechanics Verification ===");

        testEnemyStatsAndShotCounts();
        testStrictZoneSeparationAndMovement();
        testApproachScalingAndHitPlayerGameOver();
        testWeaponMagazineAndReloadRules();
        testStageCompositionsAndStage3Ratio();
        testSaveAutoSaveAndOverwrite();
        testDroppedSpecialWeaponBehavior();
        testStage4ButoIjoBoss();
        testMementoRollbackComboAndSnapshotEventBus();
        testNewStrategiesBossStaggerTacticalPickupsAndLeaderboard();

        System.out.println("=== ALL 10 VERIFICATION SUITES PASSED SUCCESSFULLY ===");
    }

    private static void testEnemyStatsAndShotCounts() {
        FlyingNormalEnemy fNorm = new FlyingNormalEnemy(400f, 500f, new HorizontalMovementStrategy(true), null);
        FlyingGlassCannonEnemy fFast = new FlyingGlassCannonEnemy(400f, 500f, new VerticalMovementStrategy(true), null);
        GroundNormalEnemy gNorm = new GroundNormalEnemy(400f, 200f, new HorizontalMovementStrategy(true), null);
        GroundTankEnemy gTank = new GroundTankEnemy(400f, 200f, new HorizontalMovementStrategy(false), null);

        // Verify HP & Hit Timers
        assertEquals(3, fNorm.getMaxHp(), "FlyingNormal HP");
        assertFloatEquals(2.5f, fNorm.getMaxHitTimer(), 0.001f, "FlyingNormal HitTimer");

        assertEquals(3, fFast.getMaxHp(), "FlyingGlassCannon HP");
        assertFloatEquals(1.7f, fFast.getMaxHitTimer(), 0.001f, "FlyingGlassCannon HitTimer");

        assertEquals(4, gNorm.getMaxHp(), "GroundNormal HP");
        assertFloatEquals(2.5f, gNorm.getMaxHitTimer(), 0.001f, "GroundNormal HitTimer");

        assertEquals(6, gTank.getMaxHp(), "GroundTank HP");
        assertFloatEquals(4.2f, gTank.getMaxHitTimer(), 0.001f, "GroundTank HitTimer");

        // Verify Speed Ratios
        assertFloatEquals(1.5f * fNorm.getEffectiveSpeed(), fFast.getEffectiveSpeed(), 0.01f,
                "FlyingGlassCannon must be 1.5x FlyingNormal speed");
        assertFloatEquals(0.3f * gNorm.getEffectiveSpeed(), gTank.getEffectiveSpeed(), 0.01f,
                "GroundTank must be 0.3x GroundNormal speed");

        // Verify Exact Shots-to-Kill
        verifyShotsToKill(fNorm, 3);
        verifyShotsToKill(fFast, 3);
        verifyShotsToKill(gNorm, 4);
        verifyShotsToKill(gTank, 6);

        System.out.println("[PASS] 1. Enemy HP, Hit Timers, and Speed Multipliers verified.");
    }

    private static void verifyShotsToKill(Enemy enemy, int expectedShots) {
        for (int i = 1; i < expectedShots; i++) {
            boolean died = enemy.takeShot(1);
            assertTrue(!died && !enemy.isDead(), enemy.getDisplayName() + " should survive shot " + i);
        }
        boolean died = enemy.takeShot(1);
        assertTrue(died && enemy.isDead(), enemy.getDisplayName() + " must die on shot " + expectedShots);
    }

    private static void testStrictZoneSeparationAndMovement() {
        Player player = new Player(10000, new Weapon()); // High HP to observe movement over many seconds
        EnemyFactory factory = new EnemyFactory(new Random(42));

        int flyHoriz = 0;
        int flyVert = 0;

        for (int i = 0; i < 60; i++) {
            Enemy fly = factory.createEnemy(i % 2 == 0 ? EnemyType.FLYING_NORMAL : EnemyType.FLYING_GLASSCANNON, null);
            String pattern = fly.getMovementStrategy().getPatternName();
            if ("HORIZONTAL".equals(pattern))
                flyHoriz++;
            else if ("VERTICAL".equals(pattern))
                flyVert++;
            else
                throw new AssertionError("Invalid flying movement pattern: " + pattern);

            for (int step = 0; step < 300; step++) {
                fly.update(0.016f, player);
                Rectangle b = fly.getBounds();
                assertTrue(b.y >= GameConfig.AIR_ZONE.y - 0.01f,
                        "Flying enemy crossed below Air Zone! y=" + b.y);
                assertTrue(b.y + b.height <= GameConfig.AIR_ZONE.y + GameConfig.AIR_ZONE.height + 0.01f,
                        "Flying enemy exceeded top of Air Zone!");
                assertTrue(b.x >= GameConfig.AIR_ZONE.x - 0.01f,
                        "Flying enemy crossed left of Air Zone!");
                assertTrue(b.x + b.width <= GameConfig.AIR_ZONE.x + GameConfig.AIR_ZONE.width + 0.01f,
                        "Flying enemy crossed right of Air Zone!");
            }
        }
        assertTrue(flyHoriz > 0 && flyVert > 0, "Flying enemies must exhibit both HORIZONTAL and VERTICAL patterns");

        for (int i = 0; i < 60; i++) {
            Enemy ground = factory.createEnemy(i % 2 == 0 ? EnemyType.GROUND_NORMAL : EnemyType.GROUND_TANK, null);
            assertEquals("HORIZONTAL", ground.getMovementStrategy().getPatternName(),
                    "Ground enemies must move strictly HORIZONTAL");

            float initialY = ground.getCenterY();
            for (int step = 0; step < 300; step++) {
                ground.update(0.016f, player);
                Rectangle b = ground.getBounds();
                assertTrue(b.y >= GameConfig.GROUND_ZONE.y - 0.01f,
                        "Ground enemy dropped below Ground Zone!");
                assertTrue(b.y + b.height <= GameConfig.GROUND_ZONE.y + GameConfig.GROUND_ZONE.height + 0.01f,
                        "Ground enemy crossed into Air Zone! top=" + (b.y + b.height));
                assertTrue(b.x >= GameConfig.GROUND_ZONE.x - 0.01f
                        && b.x + b.width <= GameConfig.GROUND_ZONE.x + GameConfig.GROUND_ZONE.width + 0.01f,
                        "Ground enemy left Ground Zone X bounds!");
            }
            // Confirm Y stayed clamped in Ground Zone (only changes if near edge when
            // scaling)
            assertTrue(Math.abs(ground.getCenterY() - initialY) < 60f, "Ground enemy Y should stay grounded");
        }

        System.out.println("[PASS] 2. Strict Air/Ground Zone separation & movement patterns verified ("
                + flyHoriz + " H / " + flyVert + " V flying).");
    }

    private static void testApproachScalingAndHitPlayerGameOver() {
        GameEventBus.getInstance().clearObservers();
        final List<GameEvent> receivedEvents = new ArrayList<GameEvent>();
        GameEventBus.getInstance().subscribe(new GameObserver() {
            @Override
            public void onGameEvent(GameEvent event, Object payload) {
                receivedEvents.add(event);
            }
        });

        Player player = new Player(30, new Weapon());
        GroundTankEnemy tank = new GroundTankEnemy(640f, 180f, new HorizontalMovementStrategy(true), null);

        float scaleStart = tank.getApproachScale();
        tank.update(1.5f, player);
        float scaleMid = tank.getApproachScale();
        tank.update(2.0f, player);
        float scaleNearHit = tank.getApproachScale();

        assertFloatEquals(1.0f, scaleStart, 0.001f, "Enemy scale must remain consistent (1.0f)");
        assertFloatEquals(1.0f, scaleMid, 0.001f, "Enemy scale must remain consistent mid-approach");
        assertFloatEquals(1.0f, scaleNearHit, 0.001f, "Enemy scale must remain consistent near hit");
        assertEquals(30, player.getCurrentHp(), "Player should not take damage before hitTimer reaches 0");

        // Advance remaining 0.75s to reach hitTimer <= 0 (total 4.25s >= 4.2s)
        tank.update(0.75f, player);
        assertEquals(0, player.getCurrentHp(), "Ground Tank attack (30 dmg) should reduce 30 HP player to 0");
        assertTrue(player.isDead(), "Player must be dead (Game Over) at 0 HP");
        assertTrue(receivedEvents.contains(GameEvent.ENEMY_HIT_PLAYER), "ENEMY_HIT_PLAYER event must fire");
        assertTrue(receivedEvents.contains(GameEvent.PLAYER_DIED), "PLAYER_DIED event must fire");

        GameEventBus.getInstance().clearObservers();
        System.out.println("[PASS] 3. Consistent enemy sizing & Hit Player -> Game Over verified.");
    }

    private static void testWeaponMagazineAndReloadRules() {
        Player player = new Player();
        Weapon weapon = player.getWeapon();

        assertEquals(15, weapon.getCurrentAmmo(), "Weapon must start with 15 bullets");
        assertFloatEquals(0.5f, weapon.getReloadCooldown(), 0.001f, "Weapon reload cooldown must be 0.5s");
        assertTrue(!weapon.isReloading(), "Weapon must start ready");

        // Pressing R when full (15/15) MUST be blocked
        boolean fullReloadAllowed = new ReloadCommand(player).execute();
        assertTrue(!fullReloadAllowed, "Manual reload at 15/15 full ammo MUST NOT be allowed");
        assertTrue(!weapon.isReloading(), "Weapon must remain READY when manual reload is blocked");

        // Fire 1 shot -> 14/15
        assertTrue(new ShootCommand(player, null, 0f, 0f).execute(), "1st shot should succeed");
        assertEquals(14, weapon.getCurrentAmmo(), "Ammo should drop to 14 after 1 shot");

        // Press R with 14/15 -> MUST start 0.5s manual reload
        assertTrue(new ReloadCommand(player).execute(), "Manual reload at 14/15 MUST succeed");
        assertTrue(weapon.isReloading(), "Weapon must be in RELOADING state");

        // Cannot shoot while reloading
        assertTrue(!new ShootCommand(player, null, 0f, 0f).execute(), "Shooting must be blocked while reloading");

        // After 0.35s (< 0.5s), still reloading
        player.update(0.35f);
        assertTrue(weapon.isReloading(), "Reload must not finish before 0.5s");
        assertTrue(!weapon.shoot(), "Still blocked at 0.35s");

        // After another 0.16s (total 0.51s >= 0.5s), ammo replenished to 15
        player.update(0.16f);
        assertTrue(!weapon.isReloading(), "Reload must complete at 0.5s");
        assertEquals(15, weapon.getCurrentAmmo(), "Ammo must replenish to 15 after manual reload");

        // Fire all 15 bullets -> auto-reload MUST trigger on 15th shot
        for (int i = 1; i <= 15; i++) {
            assertTrue(new ShootCommand(player, null, 0f, 0f).execute(), "Shot " + i + " should fire");
        }
        assertEquals(0, weapon.getCurrentAmmo(), "Ammo should be 0 after 15 shots");
        assertTrue(weapon.isReloading(), "Auto-reload MUST trigger automatically at 0 ammo");
        assertTrue(!weapon.shoot(), "Cannot shoot during auto-reload");

        player.update(0.48f);
        assertTrue(weapon.isReloading(), "Auto-reload still active at 0.48s");
        player.update(0.03f);
        assertTrue(!weapon.isReloading(), "Auto-reload finishes at 0.5s");
        assertEquals(15, weapon.getCurrentAmmo(), "Ammo replenished back to 15 after auto-reload");

        System.out.println("[PASS] 4. 15-bullet Weapon, 0.5s Auto-Reload, and guarded 'R' Manual Reload verified.");
    }

    private static void testStageCompositionsAndStage3Ratio() {
        StageWaveGenerator gen = new StageWaveGenerator(new Random(7));

        // Stage 1: ONLY Normal Ground and Normal Flying
        StageWaveGenerator.StageDefinition s1 = gen.createStage(1);
        int s1FlyNorm = countType(s1.getEnemyQueue(), EnemyType.FLYING_NORMAL);
        int s1GroundNorm = countType(s1.getEnemyQueue(), EnemyType.GROUND_NORMAL);
        int s1Glass = countType(s1.getEnemyQueue(), EnemyType.FLYING_GLASSCANNON);
        int s1Tank = countType(s1.getEnemyQueue(), EnemyType.GROUND_TANK);
        assertTrue(s1FlyNorm > 0 && s1GroundNorm > 0, "Stage 1 must have normal flying & normal ground");
        assertEquals(0, s1Glass, "Stage 1 must have 0 Glasscannon");
        assertEquals(0, s1Tank, "Stage 1 must have 0 Tank");

        // Stage 2: Majority normal + some Glasscannon & Tank
        StageWaveGenerator.StageDefinition s2 = gen.createStage(2);
        int s2Normal = countType(s2.getEnemyQueue(), EnemyType.FLYING_NORMAL)
                + countType(s2.getEnemyQueue(), EnemyType.GROUND_NORMAL);
        int s2Glass = countType(s2.getEnemyQueue(), EnemyType.FLYING_GLASSCANNON);
        int s2Tank = countType(s2.getEnemyQueue(), EnemyType.GROUND_TANK);
        int s2Elite = s2Glass + s2Tank;
        assertTrue(s2Normal > s2Elite && s2Glass > 0 && s2Tank > 0,
                "Stage 2 must have mostly normal enemies plus some Glasscannon & Tank");

        // Stage 3: Exact 3:1 ratio of (Glasscannon + Tank) to (Normal Flying + Normal
        // Ground)
        StageWaveGenerator.StageDefinition s3 = gen.createStage(3);
        int s3Normal = countType(s3.getEnemyQueue(), EnemyType.FLYING_NORMAL)
                + countType(s3.getEnemyQueue(), EnemyType.GROUND_NORMAL);
        int s3Glass = countType(s3.getEnemyQueue(), EnemyType.FLYING_GLASSCANNON);
        int s3Tank = countType(s3.getEnemyQueue(), EnemyType.GROUND_TANK);
        int s3Elite = s3Glass + s3Tank;
        assertTrue(s3Glass > 0 && s3Tank > 0 && s3Normal > 0, "Stage 3 must include all 4 types");
        assertEquals(s3Normal * 3, s3Elite,
                "Stage 3 MUST have exact 3:1 ratio of (Glasscannon+Tank) to (NormalFlying+NormalGround)");

        System.out.println("[PASS] 5. Stage 1 (" + s1FlyNorm + "+" + s1GroundNorm + "), Stage 2 ("
                + s2Normal + " normal : " + s2Elite + " elite), Stage 3 (" + s3Elite + " elite : "
                + s3Normal + " normal = 3:1) verified.");
    }

    private static void testSaveAutoSaveAndOverwrite() {
        SaveManager sm = SaveManager.getInstance();
        sm.setStorage(new InMemorySaveStorage());

        assertTrue(!sm.hasSaveData(), "Fresh save should have no data");
        assertEquals(1, sm.loadLastStage(), "Default stage without save should be 1");

        // Auto-save reaching stage 2 & 3
        sm.saveStage(2);
        assertTrue(sm.hasSaveData(), "Save should exist after Stage 2 auto-save");
        assertEquals(2, sm.loadLastStage(), "Continue must load Stage 2");

        sm.saveStage(3);
        assertEquals(3, sm.loadLastStage(), "Continue must load Stage 3");

        sm.saveStage(4);
        assertEquals(4, sm.loadLastStage(), "Continue must load Stage 4 (Final Boss)");

        // Start New Game -> MUST overwrite save back to Stage 1
        sm.overwriteNewGame();
        assertTrue(sm.hasSaveData(), "Save should exist after Start New Game");
        assertEquals(1, sm.loadLastStage(), "Start New Game MUST overwrite previous Stage 4 save to Stage 1");

        System.out.println("[PASS] 6. SaveManager auto-save, Continue Last Stage, and New Game overwrite verified.");
    }

    private static void testDroppedSpecialWeaponBehavior() {
        GameEventBus.getInstance().clearObservers();
        final List<GameEvent> events = new ArrayList<GameEvent>();
        GameEventBus.getInstance().subscribe(new GameObserver() {
            @Override
            public void onGameEvent(GameEvent event, Object payload) {
                events.add(event);
            }
        });

        // 1. Verify ~10% random drop chance over 10,000 kills
        WeaponDropFactory dropFactory = new WeaponDropFactory(new Random(2026));
        int drops = 0;
        int trials = 10000;
        for (int i = 0; i < trials; i++) {
            WeaponDrop d = dropFactory.rollAndCreateDrop(500f, 300f, null);
            if (d != null) {
                drops++;
            }
        }
        float rate = (float) drops / (float) trials;
        assertTrue(rate >= 0.09f && rate <= 0.11f,
                "Drop chance must be ~10% (0.09..0.11), observed=" + rate);

        // 2. Verify player MUST shoot the drop to equip it
        final Player player = new Player();
        final WeaponDrop drop = dropFactory.createDropAt(640f, 360f, null);
        assertTrue(!player.isSpecialWeaponActive(), "Drop spawning must NOT auto-equip weapon");

        ShootCommand.ShotResolver dropResolver = new ShootCommand.ShotResolver() {
            @Override
            public void resolveShotAt(float worldX, float worldY, int damage) {
                if (drop.containsPoint(worldX, worldY)) {
                    drop.collectBy(player);
                }
            }
        };

        // Missing shot far away does NOT collect drop
        new ShootCommand(player, dropResolver, 50f, 50f).execute();
        assertTrue(!drop.isCollected() && !player.isSpecialWeaponActive(),
                "Missing the drop must NOT activate the new weapon");

        // Shooting directly on the drop equips the Sacred Revolver
        new ShootCommand(player, dropResolver, drop.getCenterX(), drop.getRenderCenterY()).execute();
        assertTrue(drop.isCollected(), "Shooting the drop must collect it");
        assertTrue(player.isSpecialWeaponActive(), "Player must now hold the new weapon");
        assertTrue(player.getWeapon() instanceof SacredRevolverWeapon, "Active weapon must be SacredRevolverWeapon");
        assertTrue(events.contains(GameEvent.WEAPON_PICKUP_COLLECTED), "WEAPON_PICKUP_COLLECTED event must fire");

        // 3. Verify 8 bullets and 2 damage per shot
        assertEquals(8, player.getWeapon().getMaxAmmo(), "New weapon must have 8 max bullets");
        assertEquals(8, player.getWeapon().getCurrentAmmo(), "New weapon must start full with 8 bullets");
        assertEquals(2, player.getWeapon().getShotDamage(), "New weapon must deal 2 damage per shot");
        assertFloatEquals(5.0f, player.getSpecialWeaponTimeRemaining(), 0.001f,
                "New weapon must have 5.0s active duration");

        // Verify 2 damage per shot kills a 6-HP Ground Tank in exactly 3 shots and 4-HP Ground Normal in 2 shots
        final GroundTankEnemy tank = new GroundTankEnemy(640f, 200f, new HorizontalMovementStrategy(true), null);
        ShootCommand.ShotResolver tankResolver = new ShootCommand.ShotResolver() {
            @Override
            public void resolveShotAt(float worldX, float worldY, int damage) {
                tank.takeShot(damage);
            }
        };
        new ShootCommand(player, tankResolver, 640f, 200f).execute(); // 6 -> 4
        assertEquals(4, tank.getCurrentHp(), "Tank HP after 1 special shot (2 dmg)");
        new ShootCommand(player, tankResolver, 640f, 200f).execute(); // 4 -> 2
        assertEquals(2, tank.getCurrentHp(), "Tank HP after 2 special shots (4 dmg)");
        new ShootCommand(player, tankResolver, 640f, 200f).execute(); // 2 -> 0
        assertTrue(tank.isDead(), "6-HP Tank must die in 3 shots of the 2-damage weapon");
        assertEquals(5, player.getWeapon().getCurrentAmmo(), "Ammo should be 5/8 after 3 shots");

        // Verify 5.0s timer: still active at 4.9s, reverts to original weapon at 5.0s
        player.update(4.9f);
        assertTrue(player.isSpecialWeaponActive(), "Special weapon must still be active at 4.9s");
        assertEquals(8, player.getWeapon().getMaxAmmo(), "Still 8-round special weapon at 4.9s");

        player.update(0.15f);
        assertTrue(!player.isSpecialWeaponActive(), "Special weapon must expire after 5.0s");
        assertEquals(15, player.getWeapon().getMaxAmmo(), "Must revert to original 15-round weapon");
        assertEquals(1, player.getWeapon().getShotDamage(), "Must revert to original 1-damage weapon");
        assertTrue(events.contains(GameEvent.WEAPON_EXPIRED), "WEAPON_EXPIRED event must fire");

        // 4. Edge case: shooting a drop with the very last bullet (1/15) immediately grants usable 8/8 special weapon
        // and returns cleanly to ready 15/15 original weapon after 5.0s
        player.reset();
        for (int i = 0; i < 14; i++) {
            assertTrue(new ShootCommand(player, null, 0f, 0f).execute(), "Drain bullet " + (i + 1));
        }
        assertEquals(1, player.getWeapon().getCurrentAmmo(), "Down to last bullet (1/15)");
        final WeaponDrop lastShotDrop = dropFactory.createDropAt(400f, 400f, null);
        new ShootCommand(player, new ShootCommand.ShotResolver() {
            @Override
            public void resolveShotAt(float worldX, float worldY, int damage) {
                if (lastShotDrop.containsPoint(worldX, worldY)) {
                    lastShotDrop.collectBy(player);
                }
            }
        }, lastShotDrop.getCenterX(), lastShotDrop.getRenderCenterY()).execute();

        assertTrue(player.isSpecialWeaponActive(), "Last-bullet drop shot must equip special weapon");
        assertTrue(!player.getWeapon().isReloading(), "Newly equipped special weapon must be immediately ready");
        assertEquals(8, player.getWeapon().getCurrentAmmo(), "Newly equipped special weapon must have 8/8 bullets");
        assertTrue(new ShootCommand(player, null, 0f, 0f).execute(), "Must immediately fire special weapon");

        player.update(5.05f);
        assertTrue(!player.isSpecialWeaponActive(), "Reverted after 5s");
        assertTrue(!player.getWeapon().isReloading(), "Original weapon must not be stuck reloading on return");
        assertEquals(15, player.getWeapon().getCurrentAmmo(), "Empty original weapon cleanly restored to 15/15");

        GameEventBus.getInstance().clearObservers();
        System.out.println(String.format("[PASS] 7. Dropped Power Weapon verified (dropRate=%.2f%%, shoot-to-equip, 8 rounds, 2 dmg, 5.0s timer).", rate * 100f));
    }

    private static void testStage4ButoIjoBoss() {
        GameEventBus.getInstance().clearObservers();
        final List<GameEvent> events = new ArrayList<GameEvent>();
        GameEventBus.getInstance().subscribe(new GameObserver() {
            @Override
            public void onGameEvent(GameEvent event, Object payload) {
                events.add(event);
            }
        });

        // 1. Stage 4 is the new final stage with ONLY 1 enemy: Buto Ijo
        assertEquals(4, GameConfig.MAX_STAGE, "MAX_STAGE must be 4");
        StageWaveGenerator gen = new StageWaveGenerator(new Random(11));
        StageWaveGenerator.StageDefinition s4 = gen.createStage(4);
        assertEquals(4, s4.getStageNumber(), "Stage 4 number");
        assertEquals(1, s4.getTotalEnemies(), "Stage 4 must have ONLY 1 enemy (the Boss)");
        assertEquals(EnemyType.BOSS_BUTO_IJO.name(), s4.getEnemyQueue().get(0).name(),
                "Stage 4 enemy must be BOSS_BUTO_IJO");

        EnemyFactory factory = new EnemyFactory(new Random(11));
        Enemy created = factory.createEnemy(EnemyType.BOSS_BUTO_IJO, null);
        assertTrue(created instanceof ButoIjoBoss, "EnemyFactory must create ButoIjoBoss");
        ButoIjoBoss boss = (ButoIjoBoss) created;

        // 2. Verify 3 phases x 50 HP = 150 HP total, Phase 1 = 12.5s strike timer
        assertEquals(150, boss.getMaxHp(), "Boss total HP must be 150 (3 phases x 50 HP)");
        assertEquals(1, boss.getCurrentPhase(), "Boss starts in Phase 1");
        assertEquals(50, boss.getCurrentPhaseHp(), "Phase 1 HP must be 50");
        assertFloatEquals(12.5f, boss.getMaxHitTimer(), 0.001f, "Phase 1 hit timer must be 12.5s");

        Player player = new Player(); // 100 HP
        // Verify Phase 1 does NOT strike before 12.5s, DOES strike at 12.5s
        boss.update(12.4f, player);
        assertEquals(100, player.getCurrentHp(), "Boss must NOT hit player at 12.4s in Phase 1");
        boss.update(0.15f, player);
        assertEquals(80, player.getCurrentHp(), "Boss strike must deal balanced 20 damage in Phase 1");

        // Verify boss stays strictly inside GROUND_ZONE across 300 movement frames
        for (int i = 0; i < 300; i++) {
            boss.update(0.016f, new Player(1000, new Weapon()));
            Rectangle b = boss.getBounds();
            assertTrue(b.y >= GameConfig.GROUND_ZONE.y - 0.01f
                    && b.y + b.height <= GameConfig.GROUND_ZONE.y + GameConfig.GROUND_ZONE.height + 0.01f,
                    "Buto Ijo boss must stay inside GROUND_ZONE");
        }

        // 3. Deal 25 damage -> verify balanced power-weapon drop triggers mid-phase
        int dropsTriggered = 0;
        for (int i = 0; i < 25; i++) {
            boss.takeShot(1);
            if (boss.pollPendingWeaponDrop()) dropsTriggered++;
        }
        assertEquals(1, dropsTriggered, "Boss should trigger a balanced weapon drop at 125 HP");
        assertEquals(1, boss.getCurrentPhase(), "Still Phase 1 at 125 HP (25/50 remaining)");
        assertEquals(25, boss.getCurrentPhaseHp(), "Phase 1 remaining HP should be 25");

        // Deal 25 more damage (total 50) -> Phase 2 (50 HP, 8.5s hit timer, resets timer!)
        for (int i = 0; i < 25; i++) {
            boss.takeShot(1);
            if (boss.pollPendingWeaponDrop()) dropsTriggered++;
        }
        assertEquals(2, boss.getCurrentPhase(), "Boss must enter Phase 2 after 50 damage");
        assertEquals(50, boss.getCurrentPhaseHp(), "Phase 2 must start with 50 HP");
        assertFloatEquals(8.5f, boss.getMaxHitTimer(), 0.001f, "Phase 2 hit timer must be 8.5s");
        assertFloatEquals(8.5f, boss.getCurrentHitTimer(), 0.001f, "Phase 2 transition must reset hit timer to 8.5s");
        assertTrue(events.contains(GameEvent.BOSS_PHASE_CHANGED), "BOSS_PHASE_CHANGED must fire for Phase 2");

        // Verify Phase 2 strikes at 8.5s, NOT before
        boss.update(8.4f, player);
        assertEquals(80, player.getCurrentHp(), "Boss must NOT strike at 8.4s in Phase 2");
        boss.update(0.15f, player);
        assertEquals(60, player.getCurrentHp(), "Boss strike at 8.5s in Phase 2 deals 20 dmg");

        // 4. Deal 50 damage in Phase 2 (using 2-damage shots like Sacred Revolver -> 25 shots) -> Phase 3 (50 HP, 6.5s)
        events.clear();
        for (int i = 0; i < 25; i++) {
            boss.takeShot(2);
            if (boss.pollPendingWeaponDrop()) dropsTriggered++;
        }
        assertEquals(3, boss.getCurrentPhase(), "Boss must enter Phase 3 after 100 total damage");
        assertEquals(50, boss.getCurrentPhaseHp(), "Phase 3 must start with 50 HP");
        assertFloatEquals(6.5f, boss.getMaxHitTimer(), 0.001f, "Phase 3 hit timer must be 6.5s");
        assertFloatEquals(6.5f, boss.getCurrentHitTimer(), 0.001f, "Phase 3 transition must reset hit timer to 6.5s");
        assertTrue(events.contains(GameEvent.BOSS_PHASE_CHANGED), "BOSS_PHASE_CHANGED must fire for Phase 3");

        // Verify Phase 3 strikes at 6.5s, NOT before
        boss.update(6.4f, player);
        assertEquals(60, player.getCurrentHp(), "Boss must NOT strike at 6.4s in Phase 3");
        boss.update(0.15f, player);
        assertEquals(40, player.getCurrentHp(), "Boss strike at 6.5s in Phase 3 deals 20 dmg (player still alive!)");

        // 5. Deal final 50 damage -> Boss defeated!
        for (int i = 0; i < 49; i++) {
            assertTrue(!boss.takeShot(1), "Boss should stay alive until 150th damage");
            if (boss.pollPendingWeaponDrop()) dropsTriggered++;
        }
        assertTrue(boss.takeShot(1), "150th damage must kill Buto Ijo Boss");
        assertTrue(boss.isDead(), "Boss must be dead");
        assertTrue(events.contains(GameEvent.ENEMY_KILLED), "ENEMY_KILLED must fire on boss defeat");
        assertEquals(5, dropsTriggered, "Boss should trigger 5 balanced weapon drops across the 3 phases");

        GameEventBus.getInstance().clearObservers();
        System.out.println("[PASS] 8. Stage 4 Final Boss (Buto Ijo: 3 phases x 50 HP, 12.5s/8.5s/6.5s strikes, balanced drops) verified.");
    }


    private static void testMementoRollbackComboAndSnapshotEventBus() {
        // 1. Verify Memento stage snapshot rollback closes the restart score-farming exploit
        SaveManager.getInstance().setStorage(new InMemorySaveStorage());
        GameManager gm = GameManager.getInstance();
        gm.resetSession(1);
        gm.addScore(500);
        gm.recordKill();
        gm.recordShotFired();
        gm.recordShotHit();

        // Enter Stage 2 -> snapshot captured
        gm.captureStageSnapshot();
        gm.addScore(900);
        gm.recordKill();
        gm.recordKill();
        gm.recordShotFired();
        assertEquals(1400, gm.getScore(), "Score before restart rollback");

        // Player dies & restarts Stage 2 -> stats cleanly roll back to stage entry
        gm.restoreStageSnapshot();
        assertEquals(500, gm.getScore(), "Memento rollback must restore stage-entry score");
        assertEquals(1, gm.getTotalKills(), "Memento rollback must restore stage-entry kills");
        assertEquals(1, gm.getShotsFired(), "Memento rollback must restore stage-entry shotsFired");
        assertEquals(1, gm.getShotsHit(), "Memento rollback must restore stage-entry shotsHit");

        // 2. Verify ComboTracker multiplier thresholds and reset events
        GameEventBus bus = GameEventBus.getInstance();
        bus.clearObservers();
        ComboTracker combo = new ComboTracker();
        bus.subscribe(combo);

        assertFloatEquals(1.0f, combo.getMultiplier(), 0.001f, "Initial multiplier must be 1.0x");
        for (int i = 0; i < 5; i++) {
            bus.publish(GameEvent.SHOT_HIT, null);
        }
        assertFloatEquals(1.5f, combo.getMultiplier(), 0.001f, "5-hit streak must grant 1.5x");
        assertEquals(150, combo.applyMultiplier(100), "1.5x of 100 must be 150");

        for (int i = 0; i < 5; i++) {
            bus.publish(GameEvent.SHOT_HIT, null);
        }
        assertFloatEquals(2.0f, combo.getMultiplier(), 0.001f, "10-hit streak must grant 2.0x");

        bus.publish(GameEvent.SHOT_MISSED, null);
        assertEquals(0, combo.getStreak(), "SHOT_MISSED must reset combo streak");
        assertEquals(10, combo.getBestStreak(), "Best streak must remain 10");

        // 3. Verify SHOT_HIT fires before ENEMY_KILLED on a killing blow so ComboTracker applies the new tier
        bus.clearObservers();
        final ComboTracker killCombo = new ComboTracker();
        final List<GameEvent> killOrder = new ArrayList<GameEvent>();
        final int[] awardedOnKill = { 0 };
        final boolean[] deadDuringShotHit = { false };
        bus.subscribe(killCombo);
        bus.subscribe(new GameObserver() {
            @Override
            public void onGameEvent(GameEvent event, Object payload) {
                killOrder.add(event);
                if (event == GameEvent.SHOT_HIT && payload instanceof Enemy) {
                    deadDuringShotHit[0] = ((Enemy) payload).isDead();
                } else if (event == GameEvent.ENEMY_KILLED && payload instanceof Enemy) {
                    awardedOnKill[0] = killCombo.applyMultiplier(((Enemy) payload).getScoreValue());
                }
            }
        });
        // Prime streak to 4 hits, then deliver a 5th hit that kills a 100-point FlyingNormalEnemy
        for (int i = 0; i < 4; i++) {
            bus.publish(GameEvent.SHOT_HIT, null);
        }
        killOrder.clear();
        FlyingNormalEnemy target = new FlyingNormalEnemy(500f, 500f, new HorizontalMovementStrategy(true), null);
        target.takeShot(3); // Lethal single shot -> 5th hit -> must reach 1.5x before ENEMY_KILLED
        assertEquals(2, killOrder.size(), "Lethal takeShot must emit SHOT_HIT then ENEMY_KILLED");
        assertEquals(GameEvent.SHOT_HIT.name(), killOrder.get(0).name(), "SHOT_HIT must precede ENEMY_KILLED");
        assertEquals(GameEvent.ENEMY_KILLED.name(), killOrder.get(1).name(), "ENEMY_KILLED must follow SHOT_HIT");
        assertTrue(deadDuringShotHit[0], "Enemy must already report isDead() during lethal SHOT_HIT so AudioManager skips monster_hit");
        assertEquals(150, awardedOnKill[0], "Killing blow on 5th consecutive hit must receive 1.5x multiplier (150)");

        // 4. Verify SnapshotArray EventBus safely handles mid-dispatch unsubscribe and listener exceptions
        bus.clearObservers();
        final int[] calls = { 0 };
        final GameObserver selfRemoving = new GameObserver() {
            @Override
            public void onGameEvent(GameEvent event, Object payload) {
                calls[0]++;
                GameEventBus.getInstance().unsubscribe(this);
            }
        };
        bus.subscribe(selfRemoving);
        bus.publish(GameEvent.STAGE_STARTED, 2);
        bus.publish(GameEvent.STAGE_STARTED, 2);
        assertEquals(1, calls[0], "Self-unsubscribing observer should only receive 1 event without exception");

        final GameObserver throwingObserver = new GameObserver() {
            @Override
            public void onGameEvent(GameEvent event, Object payload) {
                throw new RuntimeException("Simulated observer failure");
            }
        };
        bus.subscribe(throwingObserver);
        boolean caught = false;
        try {
            bus.publish(GameEvent.STAGE_STARTED, 2);
        } catch (RuntimeException expected) {
            caught = true;
        }
        assertTrue(caught, "Observer exception should propagate");
        bus.unsubscribe(throwingObserver);
        final int[] postErrorCalls = { 0 };
        bus.subscribe(new GameObserver() {
            @Override
            public void onGameEvent(GameEvent event, Object payload) {
                postErrorCalls[0]++;
            }
        });
        bus.publish(GameEvent.STAGE_STARTED, 3);
        assertEquals(1, postErrorCalls[0], "EventBus must remain usable after an observer throws");

        // 5. Verify JSON escaping in ScoreBackendClient
        String escaped = ScoreBackendClient.escapeJsonString("exorcist\\\"line1\nline2\t\\");
        assertEquals("exorcist\\\\\\\"line1\\nline2\\t\\\\", escaped, "JSON string escaping");

        // 6. Verify GameManager.commitBestScore persists best score explicitly
        gm.resetSession(1);
        gm.addScore(2500);
        gm.commitBestScore();
        assertEquals(2500, SaveManager.getInstance().getBestScore(), "commitBestScore must persist new best score");

        bus.clearObservers();
        System.out.println("[PASS] 9. Memento rollback, ComboTracker kill ordering, SnapshotArray EventBus, and JSON escaping verified.");
    }

    private static void testNewStrategiesBossStaggerTacticalPickupsAndLeaderboard() {
        // 1. Verify HoppingHorizontalStrategy (Pocong), SineWaveHorizontalStrategy (Kuntilanak),
        //    and BossEnrageMovementStrategy stay strictly inside their zones
        Player dummy = new Player(10000, new Weapon());
        GroundNormalEnemy pocong = new GroundNormalEnemy(400f, 180f, new HoppingHorizontalStrategy(true), null);
        FlyingNormalEnemy kunti = new FlyingNormalEnemy(400f, 500f, new SineWaveHorizontalStrategy(false), null);
        BossEnrageMovementStrategy bossStrat = new BossEnrageMovementStrategy(true);
        ButoIjoBoss boss = new ButoIjoBoss(640f, 190f, bossStrat, null);

        assertEquals("HORIZONTAL", pocong.getMovementStrategy().getPatternName(), "Pocong hop reports HORIZONTAL");
        assertEquals("HORIZONTAL", kunti.getMovementStrategy().getPatternName(), "Kuntilanak swoop reports HORIZONTAL");

        for (int i = 0; i < 250; i++) {
            pocong.update(0.016f, dummy);
            Rectangle pb = pocong.getBounds();
            assertTrue(pb.y >= GameConfig.GROUND_ZONE.y - 0.01f
                    && pb.y + pb.height <= GameConfig.GROUND_ZONE.y + GameConfig.GROUND_ZONE.height + 0.01f,
                    "Hopping Pocong must stay strictly inside GROUND_ZONE");

            kunti.update(0.016f, dummy);
            Rectangle kb = kunti.getBounds();
            assertTrue(kb.y >= GameConfig.AIR_ZONE.y - 0.01f
                    && kb.y + kb.height <= GameConfig.AIR_ZONE.y + GameConfig.AIR_ZONE.height + 0.01f,
                    "Swooping Kuntilanak must stay strictly inside AIR_ZONE");
        }

        // 2. Verify Buto Ijo interruptible charge stagger in Phase 2
        GameEventBus bus = GameEventBus.getInstance();
        bus.clearObservers();
        final int[] staggers = { 0 };
        bus.subscribe(new GameObserver() {
            @Override
            public void onGameEvent(GameEvent event, Object payload) {
                if (event == GameEvent.BOSS_STAGGERED) {
                    staggers[0]++;
                }
            }
        });
        // Push boss into Phase 2 (50 damage -> 100 HP, 8.5s timer)
        for (int i = 0; i < 25; i++) {
            boss.takeShot(2);
        }
        assertEquals(2, boss.getCurrentPhase(), "Boss enters Phase 2");
        assertTrue(!boss.isChargingStrike(), "Boss not charging immediately at 8.5s");
        // Advance to 1.5s left (inside 2.2s stagger window)
        boss.update(7.0f, dummy);
        assertTrue(boss.isChargingStrike(), "Boss must be charging strike at 1.5s remaining");
        float timerBeforeStagger = boss.getCurrentHitTimer();
        for (int i = 0; i < GameConfig.BOSS_STAGGER_HITS_REQUIRED; i++) {
            boss.takeShot(1);
        }
        assertEquals(1, staggers[0], "5 rapid hits during charge must fire BOSS_STAGGERED");
        assertTrue(boss.getCurrentHitTimer() > timerBeforeStagger + 2.5f,
                "Stagger must push back boss hit timer by +3.0s");

        // 3. Verify TacticalPickupFactory & Player.heal
        Player injured = new Player();
        injured.takeDamage(40);
        assertEquals(60, injured.getCurrentHp(), "Player HP after 40 damage");
        TacticalPickupFactory relicFactory = new TacticalPickupFactory(new Random(99));
        TacticalPickup talisman = relicFactory.createPickupAt(TacticalPickup.Kind.HOLY_TALISMAN, 500f, 400f, null);
        assertTrue(talisman.containsPoint(500f, talisman.getRenderCenterY()), "Talisman hitbox detects direct shot");
        assertTrue(talisman.collect(), "Talisman collects once");
        assertTrue(!talisman.collect(), "Talisman cannot be collected twice");
        assertEquals(25, injured.heal(GameConfig.HOLY_TALISMAN_HEAL), "Holy Talisman restores 25 HP");
        assertEquals(85, injured.getCurrentHp(), "Player HP should be 85 after heal");
        assertEquals(15, injured.heal(25), "Heal clamps cleanly at maxHp (100)");

        // 4. Verify SaveManager Stage Unlock preservation, Audio settings, and Top-5 Leaderboard
        SaveManager sm = SaveManager.getInstance();
        sm.setStorage(new InMemorySaveStorage());
        sm.saveStage(4);
        assertEquals(4, sm.getHighestStageUnlocked(), "Highest unlocked stage reaches 4");
        sm.overwriteNewGame();
        assertEquals(1, sm.loadLastStage(), "New Game resets continue stage to 1");
        assertEquals(4, sm.getHighestStageUnlocked(), "New Game preserves Stage Select unlocks");

        sm.setAudioMuted(true);
        sm.setSfxVolume(0.75f);
        sm.setBgmVolume(0.50f);
        sm.setPlayerName("Affan_99!");
        assertTrue(sm.isAudioMuted(), "Muted state persists");
        assertFloatEquals(0.75f, sm.getSfxVolume(), 0.001f, "SFX volume persists");
        assertFloatEquals(0.50f, sm.getBgmVolume(), 0.001f, "BGM volume persists");
        assertEquals("Affan_99", sm.getPlayerName(), "Player name sanitized cleanly");

        sm.recordLeaderboardScore("A", 1200, 2, 65.0f, 6);
        sm.recordLeaderboardScore("B", 4800, 4, 88.5f, 22);
        sm.recordLeaderboardScore("C", 3100, 3, 72.0f, 14);
        sm.recordLeaderboardScore("D", 900, 1, 55.0f, 4);
        sm.recordLeaderboardScore("E", 5200, 4, 91.0f, 25);
        sm.recordLeaderboardScore("F", 2400, 3, 70.0f, 10);
        List<SaveManager.LeaderboardEntry> top = sm.getLeaderboard();
        assertEquals(5, top.size(), "Leaderboard caps at Top 5");
        assertEquals("E", top.get(0).getPlayerName(), "Rank #1 must be highest score (5200)");
        assertEquals(5200, top.get(0).getScore(), "Rank #1 score");
        assertEquals("B", top.get(1).getPlayerName(), "Rank #2 must be 4800");
        assertEquals(1200, top.get(4).getScore(), "Rank #5 must drop 900 entry");

        bus.clearObservers();
        System.out.println("[PASS] 10. New strategies, Boss stagger, Tactical pickups, Stage Select & Leaderboard verified.");
    }

    private static int countType(List<EnemyType> list, EnemyType target) {
        int count = 0;
        for (EnemyType t : list) {
            if (t == target)
                count++;
        }
        return count;
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + message);
        }
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError("Assertion failed (" + message + "): expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertEquals(String expected, String actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("Assertion failed (" + message + "): expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertFloatEquals(float expected, float actual, float eps, String message) {
        if (Math.abs(expected - actual) > eps) {
            throw new AssertionError("Assertion failed (" + message + "): expected=" + expected + ", actual=" + actual);
        }
    }
}
