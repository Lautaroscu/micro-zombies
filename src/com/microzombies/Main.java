package com.microzombies;

import com.microzombies.engine.GameEngine;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Micro-Zombies 2D");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            GameEngine engine = new GameEngine(WIDTH, HEIGHT);
            frame.add(engine);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            engine.start();
        });
    }
}
