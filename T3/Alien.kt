/** Alien types, formation, drawing and movement logic */
package pt.isel.canvas

import kotlin.random.Random

enum class AlienType(val points: Int, val rows: Int, val countPerRow: Int, val imageRow: Int) {
    SQUID   (POINTS_SQUID,   2, ALIEN_COLS_SQUID,   0),
    CRAB    (POINTS_CRAB,    2, ALIEN_COLS_CRAB,    2),
    OCTOPUS (POINTS_OCTOPUS, 1, ALIEN_COLS_OCTOPUS, 4)
}

/** Single alien in the formation */
data class Alien(
    val x: Int,
    val y: Int,
    val type: AlienType,
    val frame: Int = 0  // 0 or 1 for animation toggle
)

/** Complete alien formation with movement state */
data class AlienFormation(
    val aliens: List<Alien>,
    val direction: Int = 1,   // 1 = right, -1 = left
    val stepCount: Int = 0    // increments each movement, used for frame toggle
)

/** Creates the initial alien formation (98 aliens in 5 rows) */
fun initialFormation(): AlienFormation {
    val aliens = mutableListOf<Alien>()
    var y = ALIEN_START_Y

    for (alienType in AlienType.values()) {
        repeat(alienType.rows) { row ->
            val cols = alienType.countPerRow
            // Center the row horizontally
            val totalWidth = cols * ALIEN_DRAW_WIDTH + (cols - 1) * ALIEN_H_SPACING
            var x = (WIDTH - totalWidth) / 2

            repeat(cols) {
                aliens.add(Alien(x, y, alienType, 0))
                x += ALIEN_DRAW_WIDTH + ALIEN_H_SPACING
            }
            y += ALIEN_DRAW_HEIGHT + ALIEN_V_SPACING
        }
    }
    return AlienFormation(aliens.toList())
}

/** invaders.png */
fun Canvas.drawAlien(alien: Alien) {
    val srcX = alien.frame * ALIEN_SRC_WIDTH
    val srcY = alien.type.imageRow * ALIEN_SRC_HEIGHT
    val subImage = "$INVADERS_IMG|$srcX,$srcY,$ALIEN_SRC_WIDTH,$ALIEN_SRC_HEIGHT"
    drawImage(subImage, alien.x, alien.y, ALIEN_DRAW_WIDTH, ALIEN_DRAW_HEIGHT)
}

/** Moves the formation horizontally, reverses at edges and drops down */
fun moveFormation(formation: AlienFormation): AlienFormation {
    val aliens = formation.aliens
    if (aliens.isEmpty()) return formation

    val minX = aliens.minByOrNull { it.x }!!.x
    val maxX = aliens.maxByOrNull { it.x }!!.x + ALIEN_DRAW_WIDTH

    var direction = formation.direction
    var moveDown = false

    // Check edge collision
    if (direction == 1 && maxX + ALIEN_MOVE_DX >= WIDTH) {
        direction = -1
        moveDown = true
    } else if (direction == -1 && minX - ALIEN_MOVE_DX <= 0) {
        direction = 1
        moveDown = true
    }

    val newAliens = aliens.map { alien ->
        var newX = alien.x + direction * ALIEN_MOVE_DX
        var newY = alien.y
        if (moveDown) newY += ALIEN_MOVE_DY
        // Toggle animation frame on each movement step
        val newFrame = (formation.stepCount + 1) % 2
        alien.copy(x = newX, y = newY, frame = newFrame)
    }

    return AlienFormation(newAliens, direction, formation.stepCount + 1)
}

/** Returns a random alien shot from the formation, or null if empty */
fun randomAlienShot(formation: AlienFormation): Shot? {
    val aliens = formation.aliens
    if (aliens.isEmpty()) return null
    val alien = aliens.random()
    val shotX = alien.x + (ALIEN_DRAW_WIDTH - ALIEN_WIDTH) / 2
    val shotY = alien.y + ALIEN_DRAW_HEIGHT
    val speed = Random.nextInt(1, 5)  // 1-4 pixels per frame (like T2)
    return Shot(shotX, shotY, speed)
}

/** Shot data class extended with speed for alien shots */
data class Shot(val x: Int, val y: Int, val speed: Int = SHOT_SPEED)