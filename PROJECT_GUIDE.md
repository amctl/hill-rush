# Hill Rush — Complete Project & Physics Guide

**Hill Rush** is a 2D physics-based hill-climbing game built with **Java 21**, **LibGDX**, and **Box2D** (with an **LWJGL3** desktop launcher and optional **MySQL/MariaDB** profile persistence).

---

## 1. Project Structure & Gradle Setup

The repository is organized as a multi-module Gradle project:

- **`build.gradle`** / **`settings.gradle`** — Root Gradle configuration, Java 21 toolchain, asset list generation (`generateAssetList`), and terrain test tasks (`runTerrainChunkGeneratorTest`, `runTerrainChunkSmoothingTest`).
- **`lwjgl3/`** — Desktop launcher module ([`Lwjgl3Launcher.java`](lwjgl3/src/main/java/com/pihu/hillclimb/lwjgl3/Lwjgl3Launcher.java), [`StartupHelper.java`](lwjgl3/src/main/java/com/pihu/hillclimb/lwjgl3/StartupHelper.java)). Configures VSync, foreground FPS, `800×450` windowed mode (or fullscreen via `-Dfullscreen=true` / `-Dmode=fullscreen`), and packaging via Construo/JAR tasks.
- **`core/`** — Platform-independent game logic, physics, terrain generation, rendering, screens, collectibles, and JDBC database code:
  - `com.pihu.hillclimb` — [`HillClimbGame.java`](core/src/main/java/com/pihu/hillclimb/HillClimbGame.java), [`GameConfig.java`](core/src/main/java/com/pihu/hillclimb/GameConfig.java), [`GameCamera.java`](core/src/main/java/com/pihu/hillclimb/GameCamera.java)
  - `com.pihu.hillclimb.physics` — [`GamePhysics.java`](core/src/main/java/com/pihu/hillclimb/physics/GamePhysics.java)
  - `com.pihu.hillclimb.car` — [`Car.java`](core/src/main/java/com/pihu/hillclimb/car/Car.java)
  - `com.pihu.hillclimb.terrain` — Procedural terrain pipeline & rock obstacles
  - `com.pihu.hillclimb.collectibles` — Coins & fuel cans
  - `com.pihu.hillclimb.rendering` — Vector shape renderers, HUDs, parallax backdrop, and particle manager
  - `com.pihu.hillclimb.screens` — Splash, main menu, profile selection, and gameplay screens
  - `com.pihu.hillclimb.database` — MySQL/MariaDB connection & player progress persistence
  - `com.pihu.hillclimb.util` — [`ScreenshotHelper.java`](core/src/main/java/com/pihu/hillclimb/util/ScreenshotHelper.java)
- **`assets/`** — Bitmap font (`fonts/game_font.fnt`, `fonts/game_font.png`), particle definitions (`particles/tire_dirt.p`, `particles/coin_spark.p`), and `libgdx.png`.

### Run & Build Commands

```bash
./gradlew lwjgl3:run        # Run the desktop game
./gradlew build             # Build the project
./gradlew core:runDatabaseTest
./gradlew runTerrainChunkGeneratorTest
./gradlew runTerrainChunkSmoothingTest
```

---

## 2. Application Lifecycle & Screen Flow

[`HillClimbGame.java`](core/src/main/java/com/pihu/hillclimb/HillClimbGame.java) extends LibGDX's `Game` and owns shared resources (`SpriteBatch`, `BitmapFont`, `ShapeRenderer`, `ScenicBackdropRenderer`, and `PlayerProgressData`). All UI and gameplay screens use a virtual resolution of **`800×450`** (`GameConfig.VIRTUAL_WIDTH` × `GameConfig.VIRTUAL_HEIGHT`) with a `FitViewport`.

```text
SplashScreen ──(3.2s or SPACE/ENTER/Click)──▶ MainMenuScreen ──(START RACE)──▶ ProfileScreen ──▶ GamePlayScreen
```

1. **[`SplashScreen.java`](core/src/main/java/com/pihu/hillclimb/screens/SplashScreen.java)**
   Fades `"TEAM PID-1 PRESENTS"` in (`1.2s`), holds (`1.0s`), and fades out (`1.0s`) over the shared scenic backdrop. Can be skipped via click, `SPACE`, or `ENTER`.
2. **[`MainMenuScreen.java`](core/src/main/java/com/pihu/hillclimb/screens/MainMenuScreen.java)**
   Displays the bobbing `"HILL RUSH"` title with `START RACE` and `EXIT` buttons.
3. **[`ProfileScreen.java`](core/src/main/java/com/pihu/hillclimb/screens/ProfileScreen.java)**
   Split-panel driver selector: create a new profile or pick a saved profile from MySQL on the right, or click **`>> PLAY AS GUEST <<`** to play offline without saving.
4. **[`GamePlayScreen.java`](core/src/main/java/com/pihu/hillclimb/screens/GamePlayScreen.java)**
   Runs the main loop each frame: polls input → checks crash/fuel game-over state → updates `Car` → steps `GamePhysics` → updates `GameCamera` → streams terrain & syncs Box2D chain → spawns/collects/culls coins, fuel cans, and obstacles → renders world, car, particles, and HUDs.

---

## 3. Deep Dive: `GamePhysics` (Box2D Simulation)

File: [`GamePhysics.java`](core/src/main/java/com/pihu/hillclimb/physics/GamePhysics.java)

Box2D operates in **MKS units** (meters, kilograms, seconds), whereas LibGDX's camera and `ShapeRenderer` operate in **pixels** (`800×450` virtual screen). `GamePhysics` manages the Box2D `World`, fixed-timestep stepping, and terrain collision surface.

### A. Pixel-to-Meter Scaling (`PIXELS_PER_METER = 30f`)

- **1 meter in Box2D = 30 pixels on screen.**
- Box2D's internal solver tolerances (slop, restitution thresholds, max translation per step) are tuned for bodies roughly `0.1 m` to `10 m` in size. At `30 px/m`, a `72 px` car body is `2.4 m` wide, which keeps collisions and wheel springs stable.

> **Note on scale consistency in the codebase:**
> `GamePhysics`, `Car`, and `ObstacleManager` all use `GamePhysics.PIXELS_PER_METER` (`30f`). However, [`GamePlayScreen.java`](core/src/main/java/com/pihu/hillclimb/screens/GamePlayScreen.java#L65) declares its own `PIXELS_PER_METER = 25f` for `distanceMeters` and `createLeftWorldBoundary()`, and [`DashboardHudRenderer.java`](core/src/main/java/com/pihu/hillclimb/rendering/DashboardHudRenderer.java#L127) divides `car.getSpeed()` by `25f` for the speedometer readout. Thus physics simulation runs at `30 px/m` while HUD distance/speed displays use `25 px/m`.

### B. World Configuration & Continuous Collision Detection (CCD)

In the `GamePhysics()` constructor:
- `Box2D.init()` initializes the native Box2D library.
- `new World(new Vector2(0f, -9.8f), true)` sets downward Earth gravity (`-9.8 m/s²`) and allows inactive bodies to sleep (`true`).
- `world.setContinuousPhysics(true)` enables swept Time-of-Impact (TOI) collision checking so fast-moving bullet bodies (such as the car chassis) do not tunnel through the thin terrain `ChainShape`.

### C. Fixed-Timestep Accumulator (`step(float deltaTime)`)

```java
timeRemainder += Math.min(deltaTime, 0.1f);
while (timeRemainder >= TIME_STEP) {
    world.step(TIME_STEP, 8, 3);
    timeRemainder -= TIME_STEP;
}
```

- **`TIME_STEP = 1f / 60f` (60 Hz):** Spring-damper joints (`WheelJoint`) become stiff, jittery, or explosive if stepped with variable frame deltas. Using a fixed `1/60 s` step ensures consistent suspension behavior across different frame rates.
- **`Math.min(deltaTime, 0.1f)`:** Clamps frame lag spikes to `0.1 s` (at most 6 physics steps per render frame) to prevent a physics "spiral of death".
- **`velocityIterations = 8`, `positionIterations = 3`:** Standard Box2D solver iteration counts per step.

### D. Terrain Collision Geometry (`syncTerrain(TerrainWorld)`)

Whenever `TerrainWorldManager` appends a new terrain chunk, `GamePlayScreen` detects that `terrainFixtureChunkCount` changed and calls `physics.syncTerrain(terrainWorld)`:

1. Verifies `!world.isLocked()` (Box2D bodies cannot be destroyed/created mid-step).
2. Destroys the previous `terrainBody` if it exists.
3. Converts all `TerrainWorld` points from pixels to meters in **reverse order** (`pointIndex = count - 1 - i`).
4. Builds a `StaticBody` with a `ChainShape` (`friction = 0.9f`, `restitution = 0f`).

**Why reverse the vertex order?**
Box2D `ChainShape` edges are **single-sided**: their collision normal points to the **right-hand side** of the edge traversal vector. Because `TerrainWorld` stores points left-to-right (increasing `X`), reversing them to right-to-left (decreasing `X`) flips the right-hand normal **upward (`+Y`)** toward the vehicle.

---

## 4. Deep Dive: `Car` (Chassis, Suspension, Motor & Crash Physics)

File: [`Car.java`](core/src/main/java/com/pihu/hillclimb/car/Car.java)

The vehicle is a **3-body rigid-body assembly** connected by **2 `WheelJoint`s**:

```text
          [ Chassis: DynamicBody, PolygonShape (2.10m x 0.68m), bullet=true ]
             / (WheelJoint: rearSuspension)       \ (WheelJoint: frontSuspension)
            /  axis=(0,-1), motor=ENABLED          \  axis=(0,-1), motor=DISABLED
    ( Rear Wheel )                          ( Front Wheel )
    CircleShape r=0.44m                     CircleShape r=0.44m
    density=1.5, friction=1.6               density=1.5, friction=1.6
```

### A. Bodies & Physical Properties

| Component | Shape & Size (Box2D Meters) | Pixel Equivalent (`×30`) | Key Properties |
|---|---|---|---|
| **Chassis** | `PolygonShape` box: half-width `1.05m` (`2.10m` wide), half-height `0.34m` (`0.68m` tall) | `63 px × 20.4 px` | `density = 1.2f`, `friction = 0.35f`, `angularDamping = 0.35f`, `linearDamping = 0.04f`, `bullet = true` |
| **Rear Wheel** | `CircleShape` radius `0.44m`, offset `-0.72m` X | `13.2 px` radius, `-21.6 px` X | `density = 1.5f`, `friction = 1.6f`, `restitution = 0f`, `angularDamping = 0.08f` |
| **Front Wheel** | `CircleShape` radius `0.44m`, offset `+0.72m` X | `13.2 px` radius, `+21.6 px` X | `density = 1.5f`, `friction = 1.6f`, `restitution = 0f`, `angularDamping = 0.08f` |

- At spawn (and `reset`), `wheelY = groundY + 0.44m` and `chassisY = groundY + 1.14m`.
- **High wheel friction (`1.6f`) + zero restitution (`0f`)** keeps the tires planted after jumps and helps climb steep slopes.
- **High wheel density (`1.5f`)** lowers the vehicle's center of mass and gives rotational inertia to the tires.
- **Chassis `bullet = true`** enables continuous collision detection so the chassis never passes through the ground on heavy landings.

### B. `WheelJoint` Suspension (`attachWheel`)

Each wheel connects to the chassis via a Box2D `WheelJoint`:
- **Suspension axis:** `new Vector2(0f, -1f)` (vertical travel relative to the chassis).
- **`frequencyHz = 3.5f`:** Spring stiffness (natural frequency in Hertz). Soft enough to soak up bumps, stiff enough to hold the chassis off the ground.
- **`dampingRatio = 0.72f`:** Shock-absorber damping (`< 1.0` = slightly underdamped, giving responsive bounce-back without endless oscillation).
- **`maxMotorTorque = 18f` (`MOTOR_TORQUE`):** Caps the torque the axle motor can exert.

### C. Rear-Wheel Drive & Motor Sign Convention (`update`)

- **Rear-wheel drive only:** `frontSuspension.enableMotor(false)`. Driving only the rear wheel causes natural weight transfer and wheelies when climbing steep hills.
- **Coasting when idle:** `rearSuspension.enableMotor(accelerating || braking)`. When neither gas nor brake is held, the motor turns off so the rear wheel coasts freely instead of locking up.
- **Motor speed signs:**
  - `FORWARD_MOTOR_SPEED = -24f` rad/s
  - `REVERSE_MOTOR_SPEED = 14f` rad/s
  In Box2D, **positive angular velocity is counter-clockwise**. For a wheel rolling forward to the right (`+X`), the tire must spin **clockwise**, which requires a **negative** motor speed (`-24f`).
- **Torque-limited acceleration:** Because `maxMotorTorque` is `18f`, the wheel accelerates smoothly up to `-24 rad/s` on flat ground and naturally bogs down on steep inclines.

### D. Mid-Air Pitch Control (Flips)

When `!isAnyWheelGrounded()`:
- **Accelerating (`gas`):** `chassis.applyTorque(+14f, true)` → pitches the nose **up** (backflip).
- **Braking (`brake`):** `chassis.applyTorque(-14f, true)` → pitches the nose **down** (frontflip).

This allows players to stabilize their landing angle over jumps or perform flips.

### E. Grounding & Flip-Crash Detection

- **`isWheelGrounded(Body targetWheel)`:** Iterates `world.getContactList()` checking for `contact.isTouching()` between the wheel and any body other than `chassis` (i.e., terrain or rock obstacles).
- **`isFlippedAndCrashed()`:**
  1. Wraps `chassis` angle into `[-180°, +180°]`.
  2. Returns `false` if `Math.abs(angle) < 105f`.
  3. Checks `world.getContactList()` to see if `chassis` is actively touching any body other than `rearWheel` or `frontWheel`.
  4. In [`GamePlayScreen.java`](core/src/main/java/com/pihu/hillclimb/screens/GamePlayScreen.java#L256-L266), `isFlippedAndCrashed()` must stay `true` for **`0.35s`** (`crashTimer >= 0.35f`) before setting `driverCrashed = true` ("DRIVER DOWN!"), avoiding false triggers from momentary scrapes.

### F. Simulated RPM (`updateRpm`)

Reads `Math.abs(rearWheel.getAngularVelocity()) / 24f` (`wheelRatio`, clamped to `1.0f`), sets a target RPM (`>= 0.35f` on gas, `>= 0.25f` on brake, `>= 0.12f` idle), and smooths `currentRpmRatio` toward the target by `15%` per frame (`currentRpmRatio += (targetRpm - currentRpmRatio) * 0.15f`).

---

## 5. Procedural Terrain Pipeline

All terrain classes live in `com.pihu.hillclimb.terrain`:

1. **[`TerrainConfig.java`](core/src/main/java/com/pihu/hillclimb/terrain/TerrainConfig.java)**
   Holds generation parameters. `GamePlayScreen` initializes it with:
   - `subdivisionsPerSegment = 20`, `chunkWidth = 500f`, `seed = 12345L`, `controlPointsPerChunk = 5`
   - `maxHeightChange = 68f`, `maxHeightOffset = 220f`, `maxSlopeAngle = 42f`, `maxCurvature = 0.0022f`
2. **[`TerrainPattern.java`](core/src/main/java/com/pihu/hillclimb/terrain/TerrainPattern.java)** & **[`TerrainPatternSelector.java`](core/src/main/java/com/pihu/hillclimb/terrain/TerrainPatternSelector.java)**
   Selects a chunk pattern (`FLAT`, `ROLLING_HILLS`, `STEEP_CLIMB`, `STEEP_DESCENT`, `BUMPY`, `MOUNTAIN`) using distance-weighted probabilities that ramp up difficulty across thresholds at `2500f`, `7500f`, and `15000f` px.
3. **[`TerrainGenerator.java`](core/src/main/java/com/pihu/hillclimb/terrain/TerrainGenerator.java)** & **[`TerrainChunk.java`](core/src/main/java/com/pihu/hillclimb/terrain/TerrainChunk.java)**
   Generates control points using a seeded `Random`, progressive difficulty scaling up to `MAX_ESCALATION_DISTANCE = 15000f`, a restoring pull toward `baselineHeight` (`RESTORING_STRENGTH = 0.12f`), and clamping on max height delta, slope angle (capped at `52°`), and curvature.
4. **[`TerrainSmoother.java`](core/src/main/java/com/pihu/hillclimb/terrain/TerrainSmoother.java)** & **[`Terrain.java`](core/src/main/java/com/pihu/hillclimb/terrain/Terrain.java)**
   Interpolates `20` smooth points per segment using **Catmull–Rom splines**, passing neighbor control points across chunk boundaries so joins remain smooth.
5. **[`TerrainWorld.java`](core/src/main/java/com/pihu/hillclimb/terrain/TerrainWorld.java)** & **[`TerrainWorldManager.java`](core/src/main/java/com/pihu/hillclimb/terrain/TerrainWorldManager.java)**
   - Stitches chunks together, applies iterative bidirectional curvature limiting (`limitWorldCurvature()`, up to 4096 passes), and provides $O(\log n)$ binary-search queries (`getHeightAt(x)`, `getSlopeAt(x)`, `getAngleAt(x)`).
   - `TerrainWorldManager` keeps a one-chunk lookahead buffer (`pendingChunk`) and generates chunks whenever `terrainWorld.getEndX() < cameraRightEdge + chunkWidth`.

---

## 6. Obstacles, Collectibles & Fuel

- **Obstacles** ([`Obstacle.java`](core/src/main/java/com/pihu/hillclimb/terrain/Obstacle.java), [`ObstacleManager.java`](core/src/main/java/com/pihu/hillclimb/terrain/ObstacleManager.java))
  Spawns static Box2D `CircleShape` rocks (`radius` `14–18 px`, `friction = 0.75f`, `restitution = 0.15f`) embedded 35% into the terrain (`groundY + radius * 0.65f`), starting at `startX + 1100f`. Spacing tightens down to `0.65x` over distance; old rocks behind `cameraLeftEdge - 300f` have their Box2D bodies destroyed.
- **Coins** ([`Coin.java`](core/src/main/java/com/pihu/hillclimb/collectibles/Coin.java), [`CoinDenomination.java`](core/src/main/java/com/pihu/hillclimb/collectibles/CoinDenomination.java), [`CoinGenerator.java`](core/src/main/java/com/pihu/hillclimb/collectibles/CoinGenerator.java), [`CoinManager.java`](core/src/main/java/com/pihu/hillclimb/collectibles/CoinManager.java))
  Weighted coin denominations (`1, 5, 10, 25, 100, 500`) with a 20% chance for higher-floating bonus coins. Collected via circle-circle overlap (`CAR_COLLECT_RADIUS = 38f`) rather than Box2D sensor fixtures.
- **Fuel** ([`FuelCan.java`](core/src/main/java/com/pihu/hillclimb/collectibles/FuelCan.java), [`FuelManager.java`](core/src/main/java/com/pihu/hillclimb/collectibles/FuelManager.java))
  Starts at `MAX_FUEL = 100f`, drains at `5.2f/s` while accelerating or `1.8f/s` when idle (stops draining if `driverCrashed`). Collecting a can refills fuel to `100f`; spawn spacing increases from `1500f` up to `2600f` px.

---

## 7. Camera, Rendering & Particle Effects

- **[`GameCamera.java`](core/src/main/java/com/pihu/hillclimb/GameCamera.java)** — Uses an `OrthographicCamera` with exponential smoothing (`alpha = 1f - exp(-4f * deltaTime)`), offsetting `+15%` viewport width ahead and `-15f` vertically so the car and road stay above the bottom dashboard dials.
- **[`CarRenderer.java`](core/src/main/java/com/pihu/hillclimb/rendering/CarRenderer.java)** — Draws the chassis using local-to-world 2D rotation (`cosDeg`/`sinDeg` of `car.getAngle()`) and draws rotating tire treads and spokes using `car.getFrontWheelAngle()` / `car.getRearWheelAngle()`. (Visual wheel radius is `14f` px vs `13.2f` px in Box2D.)
- **[`EnvironmentRenderer.java`](core/src/main/java/com/pihu/hillclimb/rendering/EnvironmentRenderer.java)** & **[`ScenicBackdropRenderer.java`](core/src/main/java/com/pihu/hillclimb/rendering/ScenicBackdropRenderer.java)** — Procedural parallax clouds, snow-capped mountains, and rolling hills (`EnvironmentRenderer` for gameplay; `ScenicBackdropRenderer` for menu/splash backgrounds).
- **[`TerrainRenderer.java`](core/src/main/java/com/pihu/hillclimb/rendering/TerrainRenderer.java)** — Renders visible terrain segments as triangle strips (grass top + soil below + surface line), plus `F3` debug dots and chunk boundaries.
- **[`ObstacleRenderer.java`](core/src/main/java/com/pihu/hillclimb/rendering/ObstacleRenderer.java)**, **[`CoinRenderer.java`](core/src/main/java/com/pihu/hillclimb/rendering/CoinRenderer.java)**, **[`FuelAndHudRenderer.java`](core/src/main/java/com/pihu/hillclimb/rendering/FuelAndHudRenderer.java)** — Render rocks, coins + floating `+$value` popups, jerrycans, `BEST` distance, `LOW FUEL!`, and `OUT OF FUEL!` / `DRIVER DOWN!` banners.
- **[`DashboardHudRenderer.java`](core/src/main/java/com/pihu/hillclimb/rendering/DashboardHudRenderer.java)** — Draws the 3 analog gauges (`RPM` + distance, `E–F` Fuel, and `SPEED`) and polls multi-touch pedal hitboxes (`updateInput()`).
- **[`ParticleManager.java`](core/src/main/java/com/pihu/hillclimb/rendering/ParticleManager.java)** — Generates an in-memory `16×16` radial-alpha white circle `Texture` to drive `particles/tire_dirt.p` (continuous rear-wheel dirt when accelerating on ground) and pooled `particles/coin_spark.p` bursts.

---

## 8. Database Persistence

- **[`DatabaseManager.java`](core/src/main/java/com/pihu/hillclimb/database/DatabaseManager.java)** — Connects via JDBC to `jdbc:mysql://127.0.0.1:3306/hillclimb` (user `root`, password from `MYSQL_PASSWORD` env var). Performs a `300ms` TCP socket check cached for `5s` so offline/Guest mode never stalls, and auto-creates the `players` table (`player_id`, `username`, `highest_distance`, `total_coins`, `created_at`).
- **[`PlayerProgressData.java`](core/src/main/java/com/pihu/hillclimb/database/PlayerProgressData.java)** — Provides profile listing, creation, `loadOrCreate`, and `saveProgress()` (additive `total_coins`, `GREATEST` for `highest_distance`, skipped for Guest profiles). Saved on crash, `ESC`, screen hide, or dispose.

---

## 9. Controls Summary

| Input | Action |
|---|---|
| `Right Arrow` / `D` / Gas touch zone | Accelerate (and pitch nose up / backflip in mid-air) |
| `Left Arrow` / `A` / Brake touch zone | Reverse / Brake (and pitch nose down / frontflip in mid-air) |
| `R` | Reset run |
| `F3` | Toggle terrain debug points & chunk boundaries |
| `F11` | Toggle fullscreen |
| `F12` | Save screenshot |
| `ESC` | Save progress and return to Profile screen |
