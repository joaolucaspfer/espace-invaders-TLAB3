/** Shot data type and drawing functions */
package pt.isel.canvas

/** Shot with optional speed */
data class Shot(val x: Int, val y: Int, val speed: Int = SHOT_SPEED)

/** Draws player shot */
fun Canvas.drawPlayerShot(shot: Shot) {
    drawRect(shot.x, shot.y, ALIEN_WIDTH, ALIEN_HEIGHT, WHITE)
}

/** Draws alien shot */
fun Canvas.drawAlienShot(shot: Shot) {
    drawRect(shot.x, shot.y, ALIEN_WIDTH, ALIEN_HEIGHT, RED)
}