# Hill Rush

A 2D hill-climbing game prototype built with Java 21, LibGDX 1.14.2, and Box2D. The desktop launcher uses LWJGL3.

## Run

```bash
./gradlew lwjgl3:run
```

Build the desktop project with:

```bash
./gradlew build
```

## Controls

- **Right arrow:** accelerate
- **Left arrow:** reverse
- **D:** show or hide terrain debug points

## Code layout

- `core/.../terrain`: seeded terrain generation, Catmull–Rom smoothing, world queries, and chunk streaming
- `core/.../physics`: Box2D world, fixed-step simulation, and terrain collision fixture
- `core/.../car`: chassis, suspension, wheel motors, and vehicle state
- `core/.../rendering`: terrain, car, and parallax environment drawing
- `lwjgl3`: desktop application launcher

The current build uses shape-based placeholder art. Fuel, collectibles, vehicle upgrades, menus, and game-over flow have not been implemented yet.
