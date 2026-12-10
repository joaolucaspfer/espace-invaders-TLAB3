# Compilar o jogo

No PowerShell, execute:

```powershell
Set-Location "C:\Users\Admin\Desktop\ISEL\Prog ISEL\Space Invaders T3\T3"
kotlinc Alien.kt Canvas.kt Constants.kt Game.kt Main.kt Shot.kt SpaceShip.kt -include-runtime -d game.jar
java -jar game.jar