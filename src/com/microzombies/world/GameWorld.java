package com.microzombies.world;

import com.microzombies.engine.InputHandler;
import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * Tu sandbox. Todo el estado y la lógica del juego arrancan acá.
 * Regla: update() cambia estado, render() solo dibuja (nunca al revés).
 * Cuando esto crezca, sacá cosas a clases propias (Player, Zombie, Bullet, RoundManager...).
 */
public class GameWorld {
    private final int width;
    private final int height;
    private final InputHandler input;

    // --- Jugador (candidato a mover a su propia clase) ---
    private double playerX;
    private double playerY;
    private final double playerRadius = 14.0;
    private final double playerSpeed = 240.0; // px/seg

    public GameWorld(int width, int height, InputHandler input) {
        this.width = width;
        this.height = height;
        this.input = input;
        this.playerX = width / 2.0;
        this.playerY = height / 2.0;
    }

    /** Se llama 60 veces por segundo, dt fijo = 1/60. */
    public void update(double dt) {
        double dx = 0;
        double dy = 0;

        if (input.isKeyDown(KeyEvent.VK_W)) dy -= 1;
        if (input.isKeyDown(KeyEvent.VK_S)) dy += 1;
        if (input.isKeyDown(KeyEvent.VK_A)) dx -= 1;
        if (input.isKeyDown(KeyEvent.VK_D)) dx += 1;

        // Normalizar: sin esto en diagonal vas ~41% más rápido
        double len = Math.hypot(dx, dy);
        if (len > 0) {
            dx /= len;
            dy /= len;
        }

        playerX += dx * playerSpeed * dt;
        playerY += dy * playerSpeed * dt;

        // Limitar a los bordes de la arena
        playerX = clamp(playerX, playerRadius, width - playerRadius);
        playerY = clamp(playerY, playerRadius, height - playerRadius);

        // TODO 1: disparo (ver README → Roadmap)
        // TODO 2: zombies que persiguen
        // TODO 3: rondas
    }

    /** Solo dibuja. No modifica estado. */
    public void render(Graphics2D g) {
        // Línea de apuntado hacia el cursor
        g.setColor(new Color(255, 255, 255, 80));
        g.drawLine((int) playerX, (int) playerY, input.getMouseX(), input.getMouseY());

        // Jugador
        g.setColor(new Color(70, 170, 255));
        int d = (int) (playerRadius * 2);
        g.fillOval((int) (playerX - playerRadius), (int) (playerY - playerRadius), d, d);
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
