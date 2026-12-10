# Space Invaders T3 - Spec Driven Development Plan

## Overview
Continuation of T2 (initial version) to create a fully playable Space Invaders game with:
- Structured alien formation (3 types, 5 rows)
- Coordinated alien movement
- Alien shooting
- Scoring system
- Win/Loss conditions
- Sprite-based rendering using provided images

---

## Current T2 Architecture Analysis

### File Structure (to preserve)
```
TLAB2/
├── Main.kt          - Entry point (runGame)
├── Game.kt          - Main game loop, state, input handling
├── Constants.kt     - All constants (WIDTH, HEIGHT, FPS, colors, dimensions)
├── Canvas.kt        - JVM Canvas implementation (Swing/AWT)
├── SpaceShip.kt     - Ship drawing (currently rectangles)
├── Shot.kt          - Shot data class + drawing
├── Alien.kt         - Alien data class + drawing
```

### T2 Key Design Decisions (must preserve)
- **Single mutability point**: `var game: Game` in Game.kt
- **Immutable data classes**: Game, Shot, Alien, SpaceShip
- **Functional updates**: `game = game.copy(...)` pattern
- **Canvas extension functions**: `drawShip`, `drawShot`, `drawAlien`
- **Event-driven**: `onMouseMove`, `onMouseDown`, `onKeyPressed`, `onTimeProgress`

### T2 Constants (Constants.kt)
```kotlin
WIDTH = 700, HEIGHT = 500
FPS = 70
NAV_WIDTH = 50, NAV_HEIGHT = 10, AMARE_WIDTH = 4, AMARE_HEIGHT = 5, NAV_Y = 450
ALIEN_WIDTH = 4, ALIEN_HEIGHT = 7 (used for shots in T2)
SHOT_SPEED = 4
ALIEN_SPAWN_INTERVAL = 250, ALIEN_SPAWN_PROBABILITY = 50
```

---

## T3 Requirements Analysis

### 1. Alien Formation
| Row | Type    | Count | Points | Image Size (source) | Draw Size |
|-----|---------|-------|--------|---------------------|-----------|
| 0-1 | Squid   | 22    | 30     | 112×80              | 56×50     |
| 2-3 | Crab    | 22    | 20     | 112×80              | 56×50     |
| 4   | Octopus | 11    | 10     | 112×80              | 56×50     |

**Total: 98 aliens** (22+22+22+22+11)

### 2. Alien Movement
- Move every **1000ms** (1 second)
- Horizontal: **4 pixels** per step (left/right)
- At edge: reverse direction + move **down 20 pixels**
- **Animation**: Alternate between 2 images per type each movement

### 3. Alien Shooting
- Each movement: **one random alien** fires
- Shot speed: 1-4 pixels/frame (random, like T2 alien shots)
- Shots are red rectangles (4×7) - same as T2

### 4. Scoring
| Event | Points |
|-------|--------|
| Squid destroyed | 30 |
| Crab destroyed | 20 |
| Octopus destroyed | 10 |
| Alien shot cancelled by player shot | 1 |

### 5. Win/Loss Conditions
- **Win**: All aliens destroyed
- **Loss**: Ship hit by alien shot OR any alien reaches ship line (NAV_Y)

### 6. Rendering Changes
- **Aliens**: Use `invaders.png` sprites (56×50 drawn, 112×80 source)
- **Ship**: Use `spaceship.png` (50×30 drawn)
- **Shots**: Keep T2 rectangle rendering (white player, red alien)

### 7. Preserved from T2
- Ship movement (mouse X, clamped to bounds)
- Player shooting (click/space, one shot at a time)
- Player shot speed: 4 pixels/frame upward
- Shot collision detection (AABB)
- 70 FPS game loop
- Single `var game: Game` mutability point

---

## T3 Data Model Design

### New/Modified Types

#### AlienType (sealed class / enum)
```kotlin
enum class AlienType(val points: Int, val rows: Int, val countPerRow: Int, val imageRow: Int) {
    SQUID   (30, 2, 22, 0),  // rows 0-1 in invaders.png
    CRAB    (20, 2, 22, 2),  // rows 2-3
    OCTOPUS (10, 1, 11, 4)   // row 4
}
```

#### Alien (enhanced)
```kotlin
data class Alien(
    val x: Int,
    val y: Int,
    val type: AlienType,
    val frame: Int = 0  // 0 or 1 for animation
)
```

#### AlienFormation (new)
```kotlin
data class AlienFormation(
    val aliens: List<Alien>,
    val direction: Int = 1,  // 1 = right, -1 = left
    val stepCount: Int = 0   // for animation frame toggle
)
```

#### Game (enhanced)
```kotlin
data class Game(
    val shipX: Int,
    val playerShot: Shot?,
    val alienShots: List<Shot>,
    val formation: AlienFormation,
    val score: Int = 0,
    val over: Boolean = false,
    val won: Boolean = false
)
```

---

## File Modification Plan

### 1. Constants.kt - ADD new constants
```kotlin
// Alien formation
const val ALIEN_ROWS = 5
const val ALIEN_COLS_SQUID = 22
const val ALIEN_COLS_CRAB = 22
const val ALIEN_COLS_OCTOPUS = 11
const val ALIEN_DRAW_WIDTH = 56
const val ALIEN_DRAW_HEIGHT = 50
const val ALIEN_SRC_WIDTH = 112
const val ALIEN_SRC_HEIGHT = 80
const val ALIEN_H_SPACING = 16  // calculated: (700 - 22*56) / 23 ≈ 16
const val ALIEN_V_SPACING = 10
const val ALIEN_START_Y = 50
const val ALIEN_MOVE_INTERVAL = 1000
const val ALIEN_MOVE_DX = 4
const val ALIEN_MOVE_DY = 20
const val ALIEN_SHOT_PROBABILITY = 1.0  // one per movement

// Ship sprite
const val SHIP_DRAW_WIDTH = 50
const val SHIP_DRAW_HEIGHT = 30

// Scoring
const val POINTS_SQUID = 30
const val POINTS_CRAB = 20
const val POINTS_OCTOPUS = 10
const val POINTS_SHOT_CANCEL = 1

// Image files
const val INVADERS_IMG = "invaders.png"
const val SPACESHIP_IMG = "spaceship.png"
```

### 2. Alien.kt - REPLACE entirely
- Remove old rectangle-based Alien
- Add `AlienType` enum
- Add new `Alien` data class with type + frame
- Add `AlienFormation` data class
- Add `drawAlien(Canvas, Alien)` using sprites
- Add `initialFormation(): AlienFormation` factory
- Add movement logic: `moveFormation(AlienFormation): AlienFormation`
- Add shooting logic: `randomAlienShot(AlienFormation): Shot?`

### 3. SpaceShip.kt - MODIFY
- Change `drawShip` to use `spaceship.png` sprite
- Update to use `SHIP_DRAW_WIDTH/HEIGHT`
- Keep same positioning logic (centered on shipX)

### 4. Shot.kt - MINOR CHANGES
- Keep `Shot` data class
- Keep `drawShot` for player (white) and alien (red) shots
- May add `isPlayerShot: Boolean` or use separate lists

### 5. Game.kt - MAJOR REFACTOR
- Replace `aliens: List<Alien>` with `formation: AlienFormation`
- Add `score: Int`, `won: Boolean`
- Restructure game loop:
  - **Timer 1 (1000ms)**: Alien movement + random alien shot
  - **Timer 2 (1000/FPS)**: Ship/shot movement, collisions, rendering
- Collision logic:
  - Player shot vs Alien → remove alien, add score, remove shot
  - Player shot vs Alien shot → both removed, +1 point
  - Alien shot vs Ship → game over
  - Alien reaches NAV_Y → game over
  - Formation empty → win
- Input handling unchanged

### 6. Canvas.kt - NO CHANGES (already supports drawImage with subimage)
- `drawImage(fileName, x, y, w, h)` supports sprite sheets via `name|x,y,w,h` syntax
- Sound support already present (optional for UFO)

### 7. Main.kt - NO CHANGES

---

## Implementation Order (Incremental)

### Phase 1: Data Model & Constants
1. **Constants.kt** - Add all new constants
2. **Alien.kt** - Define `AlienType`, new `Alien`, `AlienFormation`, `initialFormation()`

### Phase 2: Rendering
3. **Alien.kt** - Add `drawAlien` using sprites
4. **SpaceShip.kt** - Update `drawShip` to use spaceship.png

### Phase 3: Movement & Shooting
5. **Alien.kt** - Add `moveFormation`, `randomAlienShot`
6. **Game.kt** - Update Game data class, add formation, score, won
7. **Game.kt** - Implement alien movement timer (1000ms)

### Phase 4: Collisions & Scoring
8. **Game.kt** - Player shot vs Alien collision + scoring
9. **Game.kt** - Player shot vs Alien shot collision + 1 point
10. **Game.kt** - Alien shot vs Ship collision
11. **Game.kt** - Alien reaches ship line check
12. **Game.kt** - Win condition (formation empty)

### Phase 5: Polish
13. **Game.kt** - Integrate all timers, clean up rendering
14. **All files** - Verify no magic numbers, proper comments, formatting

---

## Testing Checklist Per Phase

| Phase | Test |
|-------|------|
| 1 | Formation creates 98 aliens in correct positions/types |
| 2 | Aliens render as sprites (2-frame animation), ship renders as sprite |
| 3 | Formation moves left/right 4px/sec, drops 20px at edges, alternates frames |
| 3 | One random alien fires per movement |
| 4 | Player shot kills alien → correct points, alien removed |
| 4 | Player shot cancels alien shot → +1 point, both removed |
| 4 | Alien shot hits ship → GAME OVER |
| 4 | Alien reaches NAV_Y → GAME OVER |
| 4 | All aliens destroyed → WIN |
| 5 | Score displays, game over/win messages show |

---

## Code Quality Rules (from T2, must follow)
- ✅ Single mutability point (`var game: Game`)
- ✅ No code duplication
- ✅ No overly long functions (extract helpers)
- ✅ No magic numbers (all in Constants.kt)
- ✅ One file per type: Game.kt, Alien.kt, SpaceShip.kt, Shot.kt, Constants.kt, Canvas.kt, Main.kt
- ✅ Each file has single-line responsibility comment
- ✅ Proper indentation and comments

---

## Risk Mitigation

| Risk | Mitigation |
|------|------------|
| Sprite sheet coordinates wrong | Test drawImage with subimage syntax first; invaders.png layout: 11 aliens × 5 rows = 55 frames (2 per type × 5 types? Actually 3 types × 2 frames = 6 unique, but 11 per row suggests 11 columns) |
| Formation movement timing | Use separate timer for movement (1000ms) vs render (FPS) |
| Collision detection with new sizes | Update AABB to use ALIEN_DRAW_WIDTH/HEIGHT (56×50) |
| Score display | Add `cv.drawText` for score in render loop |

---

## Approval Required

**Please review this plan and confirm:**
1. Data model design (AlienType, Alien, AlienFormation, Game)
2. File modification scope
3. Implementation order
4. Any missing requirements from T3 PDF

Once approved, I'll implement incrementally starting with Phase 1.