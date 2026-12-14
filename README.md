# Micro-Zombies 2D

Esqueleto mínimo para aprender arquitectura de juegos en **Java puro** (JDK 17+), sin Maven, Gradle ni librerías externas. Solo `javac` + Swing/AWT.

Ya trae: ventana, game loop con timestep fijo a 60 UPS, input thread-safe (teclado + mouse), jugador que se mueve con WASD y HUD de FPS/UPS. Todo lo demás lo construís vos.

## Correr

```bash
./run.sh            # Linux / macOS
.\run.ps1           # Windows PowerShell
```

O a mano:

```bash
javac -d out $(find src -name "*.java")
java -cp out com.microzombies.Main
```

También se abre directo en IntelliJ / VS Code: marcá `src/` como source root y ejecutá `Main`.

## Arquitectura

```
src/com/microzombies/
├── Main.java              ← arma la ventana y arranca el motor
├── engine/
│   ├── GameEngine.java    ← game loop + render (no sabe nada del juego)
│   └── InputHandler.java  ← eventos de Swing → estado consultable desde el loop
└── world/
    └── GameWorld.java     ← tu sandbox: estado + lógica + dibujo del juego
```

Ideas clave que vale la pena entender antes de agregar cosas:

- **Timestep fijo**: `update(dt)` siempre recibe `1/60`. La física y la lógica son deterministas sin importar los FPS. El render va desacoplado.
- **Dos hilos**: Swing recibe eventos en el EDT; el juego corre en `GameLoop-Thread`. `InputHandler` es el único punto de contacto entre ambos.
- **update vs render**: `update` modifica estado, `render` solo lee y dibuja. Si rompés esa regla, aparecen bugs raros.
- **El motor no conoce el juego**: `engine/` no debería importar nada de zombies, balas ni rondas.

## Roadmap (ejercicios en orden)

1. **Disparo** — con `input.isMouseDown()`, crear balas hacia `(mouseX - playerX, mouseY - playerY)` normalizado. Cadencia con `fireCooldown -= dt`. Borrar balas que salen de pantalla.
2. **Refactor a entidades** — sacar `Player` y `Bullet` a clases propias. Pensá: ¿herencia (`Entity` base) o composición? Probá una y anotá qué duele.
3. **Zombies** — lista de enemigos que van hacia el jugador + fuerza de repulsión entre zombies cercanos para que no se apilen.
4. **Colisiones** — círculo vs círculo. Bala→zombie (daño), zombie→jugador (vida). Borrado seguro de entidades mientras iterás.
5. **RoundManager** — `zombiesRemaining`, `maxActive = 12`, vida escalada por ronda, transición cuando no queda nada.
6. **Estados de juego** — menú / jugando / pausa / game over. Buen momento para una interfaz `Scene` en `engine/`.
7. **Economía** — puntos por hit/kill, compras con `E` cerca de zonas del mapa.
8. **Power-ups con ShuffleBag** — bolsa barajada de 3 power-ups para que no repitan seguido.
9. **Extra** — cámara que sigue al jugador en un mapa más grande que la ventana, spatial grid para colisiones, sprites.

Cada paso es un buen commit / branch.
