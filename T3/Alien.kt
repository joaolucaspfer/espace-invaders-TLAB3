/** Alien types, formation, drawing and movement logic */
package pt.isel.canvas

import kotlin.random.Random

enum class AlienType(val points: Int, val rows: Int, val countPerRow: Int, val imageRow: Int) {
    SQUID   (POINTS_SQUID,   2, ALIEN_COLS_SQUID,   0),
    CRAB    (POINTS_CRAB,    2, ALIEN_COLS_CRAB,    1),
    OCTOPUS (POINTS_OCTOPUS, 1, ALIEN_COLS_OCTOPUS, 2)
}

/** Single alien in the formation */
data class Alien(
    val x: Int,
    val y: Int,
    val type: AlienType,
    val frame: Int = 0  
)

/** Complete alien formation with movement state - Estado Completo da Formação de Aliens */
data class AlienFormation(
    val aliens: List<Alien>,
    val direction: Int = 1,  
    val stepCount: Int = 0    
)

/** Creates the initial alien formation (55 aliens in 5 rows) */
fun initialFormation(): AlienFormation {
    val aliens = mutableListOf<Alien>()
    var y = ALIEN_START_Y

    val alienTypes = listOf(AlienType.SQUID, AlienType.CRAB, AlienType.OCTOPUS)
    for (alienType in alienTypes) {
        repeat(alienType.rows) { row ->
            val cols = alienType.countPerRow
            val totalWidth = cols * ALIEN_DRAW_WIDTH + (cols - 1) * ALIEN_H_SPACING
            var x = (WIDTH - totalWidth) / 2

            repeat(cols) {
                aliens.add(Alien(x, y, alienType, 0))
                x += ALIEN_DRAW_WIDTH + ALIEN_H_SPACING
            }
            y += ALIEN_DRAW_HEIGHT + ALIEN_V_SPACING
        }
    }
    return AlienFormation(aliens)
}

/** Draws the selected alien frame from invaders.png. */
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

    var minX = aliens[0].x
    var maxX = aliens[0].x + ALIEN_DRAW_WIDTH
    for (alien in aliens) {
        if (alien.x < minX) minX = alien.x
        if (alien.x + ALIEN_DRAW_WIDTH > maxX) maxX = alien.x + ALIEN_DRAW_WIDTH
    }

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
        val newX = alien.x + direction * ALIEN_MOVE_DX
        val newY = if (moveDown) alien.y + ALIEN_MOVE_DY else alien.y
        val newFrame = (formation.stepCount + 1) % 2
        alien.copy(x = newX, y = newY, frame = newFrame)
    }

    return AlienFormation(newAliens, direction, formation.stepCount + 1)
}

/** Returns a random alien shot from the formation, or null if empty */
fun randomAlienShot(formation: AlienFormation): Shot? {
    val aliens = formation.aliens
    if (aliens.isEmpty()) return null
    val alien = aliens[Random.nextInt(aliens.size)]
    val shotX = alien.x + (ALIEN_DRAW_WIDTH - ALIEN_WIDTH) / 2
    val shotY = alien.y + ALIEN_DRAW_HEIGHT
    val speed = Random.nextInt(1, 5)
    return Shot(shotX, shotY, speed)
}