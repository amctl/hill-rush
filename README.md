# Hill Rush

A 2D side-scrolling hill-climbing game built using **Java and LibGDX**. The project aims to develop a physics-based driving experience with procedurally generated terrain, vehicle mechanics, obstacles, and an interactive game world.

## Tech Stack

- **Java 21** – Core programming language
- **LibGDX 1.14.2** – Game development framework
- **Gradle 9.8.0** – Build automation
- **LWJGL3** – Desktop application backend
- **Box2D** – Planned physics and collision engine

## Getting Started

### Prerequisites

- JDK 21
- Git
- VS Code or IntelliJ IDEA

### Clone the Repository

```bash
git clone https://github.com/amctl/hill-rush.git
cd hill-rush
```

### Build the Project

**Windows (PowerShell):**

```powershell
.\gradlew.bat build
```

**Linux/macOS:**

```bash
./gradlew build
```

### Run the Game

```powershell
.\gradlew.bat lwjgl3:run
```

## Project Architecture

The game is designed using object-oriented programming principles and a modular package structure.

| Module | Responsibility |
|---|---|
| `terrain` | Terrain generation and mathematical calculations |
| `rendering` | Drawing terrain and game objects |
| `physics` | Vehicle physics and collision handling |
| `car` | Vehicle movement and controls |
| `environment` | World elements and background |
| `obstacles` | Objects and challenges in the game |

The architecture will evolve as development progresses.

## Current Implementation

**Development Phase: Terrain & World Engineering**

Currently implemented:

- Terrain control points
- Catmull-Rom spline interpolation
- Smooth terrain generation
- Filled terrain rendering using triangles
- Terrain height, slope, and angle calculations

## Upcoming Milestones

- Vehicle model and movement
- Physics and collision detection using Box2D
- Camera following the vehicle
- Procedural terrain generation
- Obstacles and environmental elements
- Game mechanics and user interface

## Development Guidelines

- Follow object-oriented programming principles.
- Keep classes modular and responsibilities separate.
- Use meaningful names and maintain readable code.
- Avoid unnecessary dependencies.
- Use multithreading where it provides a genuine performance benefit.

## Contributing

1. Create a feature branch.
2. Make your changes.
3. Test your implementation.
4. Commit with a meaningful message.
5. Push your branch and open a pull request.

Example:

```bash
git checkout -b feature/your-feature-name
git add .
git commit -m "feat: describe your changes"
git push -u origin feature/your-feature-name
```

---

**Built with Java and LibGDX.**