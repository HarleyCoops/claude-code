# Arkanoid 3D

A 3D clone of the classic Arkanoid arcade game built with JavaFX and featuring speech synthesis.

## Features

- **Full 3D Graphics**: Rendered using JavaFX 3D with realistic lighting and materials
- **Multi-layer Brick System**: Bricks arranged in 3D space with depth
- **Progressive Difficulty**: Levels increase in complexity with more bricks and faster ball
- **Speech Synthesis**: Audio feedback for game events (cross-platform support)
- **Smooth Controls**: Responsive paddle movement in 2D (left/right and forward/back)

## Controls

| Key | Action |
|-----|--------|
| ← / A | Move paddle left |
| → / D | Move paddle right |
| ↑ / W | Move paddle forward (away from camera) |
| ↓ / S | Move paddle backward (toward camera) |
| Space | Start game / Pause / Resume / Restart |
| Escape | Quit game |

## Requirements

- Java 17 or later
- Maven 3.6+
- For speech synthesis (optional):
  - **Linux**: `espeak`, `festival`, or `spd-say`
  - **macOS**: Built-in `say` command
  - **Windows**: Built-in PowerShell SAPI

## Building and Running

### Using Maven

```bash
# Compile and run
mvn clean javafx:run

# Or build a JAR
mvn clean package

# Run the JAR (requires JavaFX in module path)
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.graphics -jar target/arkanoid3d-1.0.0.jar
```

### Installing Speech Dependencies (Linux)

```bash
# Ubuntu/Debian
sudo apt-get install espeak

# Fedora
sudo dnf install espeak

# Arch
sudo pacman -S espeak
```

## Game Mechanics

1. **Objective**: Destroy all bricks by bouncing the ball off the paddle
2. **Scoring**:
   - Hitting a brick: 5 points
   - Destroying a brick: 10 × brick hit points
3. **Lives**: Start with 3 lives; lose one when ball goes past the paddle
4. **Levels**: Complete a level by destroying all bricks; each level adds more bricks

## Architecture

```
arkanoid3d/
├── src/main/java/com/arkanoid3d/
│   ├── Arkanoid3D.java      # Main game class with 3D rendering
│   ├── Brick.java           # Brick object with hit points
│   └── SpeechSynthesizer.java # Cross-platform TTS
└── pom.xml                  # Maven build configuration
```

## Screenshot

```
    ╔═══════════════════════════════════════════╗
    ║  Score: 150    Lives: 3    Level: 1       ║
    ║                                           ║
    ║    [■][■][■][■][■][■][■][■]              ║
    ║      [■][■][■][■][■][■][■][■]            ║
    ║        [■][■][■][■][■][■][■][■]          ║
    ║                                           ║
    ║               ●                           ║
    ║                                           ║
    ║                                           ║
    ║            [═══════]                      ║
    ╚═══════════════════════════════════════════╝
```

## License

MIT License - Feel free to modify and distribute!
