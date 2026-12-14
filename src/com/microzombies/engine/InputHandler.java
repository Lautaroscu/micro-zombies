package com.microzombies.engine;

import java.awt.event.*;
import java.util.concurrent.atomic.AtomicIntegerArray;

/**
 * Puente entre el hilo de Swing (EDT), que recibe los eventos,
 * y el hilo del game loop, que los lee en cada update.
 * AtomicIntegerArray garantiza que el game loop vea las teclas actualizadas.
 */
public class InputHandler implements KeyListener, MouseListener, MouseMotionListener {
    private static final int MAX_KEYS = 256;

    private final AtomicIntegerArray keys = new AtomicIntegerArray(MAX_KEYS);
    private volatile int mouseX;
    private volatile int mouseY;
    private volatile boolean mouseDown;

    public boolean isKeyDown(int keyCode) {
        return keyCode >= 0 && keyCode < MAX_KEYS && keys.get(keyCode) == 1;
    }

    public int getMouseX() { return mouseX; }
    public int getMouseY() { return mouseY; }
    public boolean isMouseDown() { return mouseDown; }

    private void setKey(int code, boolean down) {
        if (code >= 0 && code < MAX_KEYS) keys.set(code, down ? 1 : 0);
    }

    @Override public void keyPressed(KeyEvent e)  { setKey(e.getKeyCode(), true); }
    @Override public void keyReleased(KeyEvent e) { setKey(e.getKeyCode(), false); }

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) mouseDown = true;
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) mouseDown = false;
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    @Override public void keyTyped(KeyEvent e) {}
    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}
