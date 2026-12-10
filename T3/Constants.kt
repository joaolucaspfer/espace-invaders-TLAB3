/** Game constants and configuration */
package pt.isel.canvas

// Canvas dimensions
const val WIDTH = 700
const val HEIGHT = 500

// Colors (Int ARGB format)
const val BLACK  = 0xFF000000.toInt()
const val WHITE  = 0xFFFFFFFF.toInt()
const val RED    = 0xFFFF0000.toInt()
const val GREEN  = 0xFF00FF00.toInt()
const val BLUE   = 0xFF0000FF.toInt()
const val YELLOW = 0xFFFFFF00.toInt()
const val CYAN   = 0xFF00FFFF.toInt()
const val MAGENTA= 0xFFFF00FF.toInt()

// Spaceship (rectangle-based in T2, sprite in T3)
const val NAV_WIDTH = 50
const val NAV_HEIGHT = 10
const val AMARE_WIDTH = 4
const val AMARE_HEIGHT = 5
const val NAV_Y = 450
// Ship sprite dimensions (T3)
const val SHIP_DRAW_WIDTH = 50
const val SHIP_DRAW_HEIGHT = 30

// Shot dimensions (used for both alien shots and ship shots)
const val ALIEN_WIDTH = 4
const val ALIEN_HEIGHT = 7
const val SHOT_SPEED = 4

// Alien sprite dimensions (T3)
const val ALIEN_DRAW_WIDTH = 56
const val ALIEN_DRAW_HEIGHT = 50
const val ALIEN_SRC_WIDTH = 112
const val ALIEN_SRC_HEIGHT = 80

// Alien formation (T3)
const val ALIEN_ROWS = 5
const val ALIEN_COLS_SQUID = 22
const val ALIEN_COLS_CRAB = 22
const val ALIEN_COLS_OCTOPUS = 11
const val ALIEN_H_SPACING = 16
const val ALIEN_V_SPACING = 10
const val ALIEN_START_Y = 50
const val ALIEN_MOVE_INTERVAL = 1000
const val ALIEN_MOVE_DX = 4
const val ALIEN_MOVE_DY = 20

// Scoring (T3)
const val POINTS_SQUID = 30
const val POINTS_CRAB = 20
const val POINTS_OCTOPUS = 10
const val POINTS_SHOT_CANCEL = 1

// Image files (T3)
const val INVADERS_IMG = "invaders.png"
const val SPACESHIP_IMG = "spaceship.png"

// Game loop
const val FPS = 70
const val ALIEN_SPAWN_INTERVAL = 250
const val ALIEN_SPAWN_PROBABILITY = 50