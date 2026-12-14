package com.microzombies.engine;

import com.microzombies.world.GameWorld;
import java.awt.*;
import java.awt.image.BufferStrategy;

/**
 * Motor: ventana de dibujo + game loop con timestep fijo.
 * update() corre exactamente a 60 UPS; render() lo más rápido que pueda (con techo).
 * Acá no va lógica de juego: eso vive en world/.
 */
public class GameEngine extends Canvas implements Runnable {
    private static final double TARGET_UPS = 60.0;
    private static final double NS_PER_UPDATE = 1_000_000_000.0 / TARGET_UPS;
    private static final double FIXED_DT = 1.0 / TARGET_UPS;
    private static final double MAX_ACCUMULATED_UPDATES = 5.0;

    private static final Color BACKGROUND = new Color(24, 24, 28);
    private static final Font DEBUG_FONT = new Font("Monospaced", Font.PLAIN, 12);

    private final int width;
    private final int height;
    private final InputHandler input;
    private final GameWorld world;

    private volatile boolean running = false;
    private Thread gameThread;
    private int currentFps = 0;
    private int currentUps = 0;

    public GameEngine(int width, int height) {
        this.width = width;
        this.height = height;
        setPreferredSize(new Dimension(width, height));
        setFocusable(true);
        setIgnoreRepaint(true); // dibujamos nosotros, no Swing

        this.input = new InputHandler();
        this.world = new GameWorld(width, height, input);

        addKeyListener(input);
        addMouseListener(input);
        addMouseMotionListener(input);
    }

    public synchronized void start() {
        if (running) return;
        running = true;
        createBufferStrategy(3); // en el EDT, con la ventana ya visible
        gameThread = new Thread(this, "GameLoop-Thread");
        gameThread.start();
        requestFocusInWindow();
    }

    public synchronized void stop() {
        running = false;
    }

    @Override
    public void run() {
        BufferStrategy bs = getBufferStrategy();

        long lastTime = System.nanoTime();
        long statsTimer = System.currentTimeMillis();
        double accumulator = 0.0;
        int frames = 0;
        int updates = 0;

        while (running) {
            long now = System.nanoTime();
            accumulator += (now - lastTime) / NS_PER_UPDATE;
            lastTime = now;

            // Evita la "espiral de la muerte" si el proceso se congela un rato
            if (accumulator > MAX_ACCUMULATED_UPDATES) accumulator = MAX_ACCUMULATED_UPDATES;

            while (accumulator >= 1.0) {
                world.update(FIXED_DT);
                accumulator--;
                updates++;
            }

            render(bs);
            frames++;

            if (System.currentTimeMillis() - statsTimer >= 1000) {
                currentFps = frames;
                currentUps = updates;
                frames = 0;
                updates = 0;
                statsTimer += 1000;
            }

            // Cede CPU: sin esto el loop usa un núcleo al 100%
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }

    private void render(BufferStrategy bs) {
        do {
            do {
                Graphics2D g = (Graphics2D) bs.getDrawGraphics();
                try {
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    g.setColor(BACKGROUND);
                    g.fillRect(0, 0, width, height);

                    world.render(g);

                    // HUD de debug
                    g.setColor(Color.GREEN);
                    g.setFont(DEBUG_FONT);
                    g.drawString("FPS: " + currentFps + "  UPS: " + currentUps, 12, 20);
                } finally {
                    g.dispose();
                }
            } while (bs.contentsRestored());

            bs.show();
            Toolkit.getDefaultToolkit().sync();
        } while (bs.contentsLost());
    }
}
