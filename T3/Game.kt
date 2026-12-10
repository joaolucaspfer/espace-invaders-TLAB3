/** Main game logic and event handling */
package pt.isel.canvas

/**
 * Complete game state - Estado completo do jogo
 * Single mutability point: var game: Game in runGame()
 */
data class Game(
    val shipX: Int,
    val playerShot: Shot?,
    val alienShots: List<Shot>,
    val formation: AlienFormation,
    val score: Int = 0,
    val over: Boolean = false,
    val won: Boolean = false
)

fun runGame() {
    val initialGame = Game(
        shipX = (WIDTH - SHIP_DRAW_WIDTH) / 2,
        playerShot = null,
        alienShots = listOf(),
        formation = initialFormation()
    )

    var game = initialGame

    onStart {
        val cv = Canvas(WIDTH, HEIGHT, BLACK)

        fun shoot() {
            if (game.playerShot == null && !game.over && !game.won) {
                val shotX = game.shipX + (SHIP_DRAW_WIDTH - ALIEN_WIDTH) / 2
                val shotY = NAV_Y - ALIEN_HEIGHT
                game = game.copy(playerShot = Shot(shotX, shotY))
            }
        }

        // Initial render
        render(cv, game)

        cv.onMouseMove { mouseEvent ->
            if (!game.over && !game.won) {
                var newX = mouseEvent.x - SHIP_DRAW_WIDTH / 2
                if (newX < 0) newX = 0
                if (newX > WIDTH - SHIP_DRAW_WIDTH) newX = WIDTH - SHIP_DRAW_WIDTH
                game = game.copy(shipX = newX)
            }
        }

        cv.onMouseDown {
            shoot()
        }

        cv.onKeyPressed { keyEvent ->
            if (keyEvent.char == ' ' || keyEvent.code == 32) {
                shoot()
            }
        }

        // Timer 1: Alien movement + shooting (1000ms)
        cv.onTimeProgress(ALIEN_MOVE_INTERVAL) {
            if (game.over || game.won) return@onTimeProgress

            // Move formation
            val newFormation = moveFormation(game.formation)

            // Random alien fires a shot
            val alienShot = randomAlienShot(newFormation)
            val newAlienShots =
                if (alienShot == null) game.alienShots else game.alienShots + alienShot

            game = game.copy(formation = newFormation, alienShots = newAlienShots)
            render(cv, game)
        }

        // Timer 2: Game loop at FPS
        cv.onTimeProgress(1000 / FPS) {
            if (game.over || game.won) return@onTimeProgress

            // Move player shot upward
            val shotToMove = game.playerShot
            if (shotToMove != null) {
                val shot = shotToMove
                val newY = shot.y - SHOT_SPEED
                game = game.copy(
                    playerShot = if (newY + ALIEN_HEIGHT > 0) shot.copy(y = newY) else null
                )
            }

            // Move alien shots downward
            val movedAlienShots = game.alienShots
                .map { it.copy(y = it.y + it.speed) }
                .filter { it.y < HEIGHT }
            game = game.copy(alienShots = movedAlienShots)

            // Collision: Player shot vs Alien
            val shotForAlienCollision = game.playerShot
            if (shotForAlienCollision != null) {
                val playerShot = shotForAlienCollision
                var hitAlien: Alien? = null
                for (alien in game.formation.aliens) {
                    if (playerShot.x < alien.x + ALIEN_DRAW_WIDTH &&
                        playerShot.x + ALIEN_WIDTH > alien.x &&
                        playerShot.y < alien.y + ALIEN_DRAW_HEIGHT &&
                        playerShot.y + ALIEN_HEIGHT > alien.y
                    ) {
                        hitAlien = alien
                        break
                    }
                }
                if (hitAlien != null) {
                    // Remove alien, add score, remove player shot
                    val remainingAliens = game.formation.aliens.filter { it != hitAlien }
                    val newFormation = game.formation.copy(aliens = remainingAliens)
                    val points = hitAlien.type.points
                    game = game.copy(
                        formation = newFormation,
                        score = game.score + points,
                        playerShot = null
                    )
                }
            }

            // Collision: Player shot vs Alien shot
            val shotForShotCollision = game.playerShot
            if (shotForShotCollision != null) {
                val playerShot = shotForShotCollision
                var hitAlienShotIndex = -1
                var index = 0
                while (index < game.alienShots.size && hitAlienShotIndex == -1) {
                    val alienShot = game.alienShots[index]
                    if (playerShot.x < alienShot.x + ALIEN_WIDTH &&
                        playerShot.x + ALIEN_WIDTH > alienShot.x &&
                        playerShot.y < alienShot.y + ALIEN_HEIGHT &&
                        playerShot.y + ALIEN_HEIGHT > alienShot.y
                    ) {
                        hitAlienShotIndex = index
                    }
                    index++
                }
                if (hitAlienShotIndex >= 0) {
                    val remainingAlienShots = mutableListOf<Shot>()
                    var index = 0
                    while (index < game.alienShots.size) {
                        if (index != hitAlienShotIndex) {
                            remainingAlienShots.add(game.alienShots[index])
                        }
                        index++
                    }
                    game = game.copy(
                        alienShots = remainingAlienShots,
                        score = game.score + POINTS_SHOT_CANCEL,
                        playerShot = null
                    )
                }
            }

            // Collision: Alien shot vs Ship
            var shipHit = false
            for (alienShot in game.alienShots) {
                if (alienShot.x < game.shipX + SHIP_DRAW_WIDTH &&
                    alienShot.x + ALIEN_WIDTH > game.shipX &&
                    alienShot.y + ALIEN_HEIGHT >= NAV_Y &&
                    alienShot.y <= NAV_Y + SHIP_DRAW_HEIGHT
                ) {
                    shipHit = true
                }
            }
            if (shipHit) {
                game = game.copy(over = true)
            }

            // Check: Any alien reaches ship line (NAV_Y)
            var alienReachedShip = false
            for (alien in game.formation.aliens) {
                if (alien.y + ALIEN_DRAW_HEIGHT >= NAV_Y) {
                    alienReachedShip = true
                }
            }
            if (alienReachedShip) {
                game = game.copy(over = true)
            }

            // Check: Win condition - all aliens destroyed
            if (game.formation.aliens.isEmpty()) {
                game = game.copy(won = true)
            }

            render(cv, game)
        }
    }
}

/** Renders the current game state */
fun render(cv: Canvas, game: Game) {
    cv.erase()

    // Draw ship
    cv.drawShip(game.shipX)

    // Draw player shot
    val playerShot = game.playerShot
    if (playerShot != null) {
        cv.drawPlayerShot(playerShot)
    }

    // Draw alien shots
    for (shot in game.alienShots) {
        cv.drawAlienShot(shot)
    }

    // Draw aliens
    for (alien in game.formation.aliens) {
        cv.drawAlien(alien)
    }

    // Draw score
    cv.drawText(SCORE_X, SCORE_Y, "${game.score}", WHITE, SCORE_FONT_SIZE)

    // Draw game over / win message
    if (game.over) {
        cv.drawText(WIDTH / 2 - 80, HEIGHT / 2, "GAME OVER", RED, 32)
    } else if (game.won) {
        cv.drawText(WIDTH / 2 - 60, HEIGHT / 2, "YOU WIN!", GREEN, 32)
    }
}