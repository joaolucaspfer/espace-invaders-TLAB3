/** Spaceship drawing and position handling */
package pt.isel.canvas

fun Canvas.drawShip(x: Int) {
    drawImage(SPACESHIP_IMG, x, NAV_Y, SHIP_DRAW_WIDTH, SHIP_DRAW_HEIGHT)
}