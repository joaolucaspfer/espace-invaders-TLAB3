/** Shot data type and drawing functions */
package pt.isel.canvas

/** Shot with optional speed (player shots use SHOT_SPEED, alien shots have variable speed) */
data class Shot(val x: Int, val y: Int, val speed: Int = SHOT_SPEED)

/** Draws player shot (white) */
fun Canvas.drawPlayerShot(shot: Shot) {
    drawRect(shot.x, shot.y, ALIEN_WIDTH, ALIEN_HEIGHT, WHITE)
}

/** Draws alien shot (red) */
fun Canvas.drawAlienShot(shot: Shot) {
    drawRect(shot.x, shot.y, ALIEN_WIDTH, ALIEN_HEIGHT, RED)
}