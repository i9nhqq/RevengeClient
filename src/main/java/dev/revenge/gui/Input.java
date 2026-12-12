package dev.revenge.gui;

import org.lwjgl.glfw.GLFW;

/** Polled left-mouse state, so screens don't depend on Screen click method signatures. */
public final class Input {
    public int mx, my;
    public boolean down, pressed, released;
    private boolean was;

    public void update(long window, int mx, int my) {
        boolean d = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        pressed = d && !was;
        released = !d && was;
        down = d;
        was = d;
        this.mx = mx;
        this.my = my;
    }

    /** Call on open so a click that opened the screen isn't counted. */
    public void reset() { was = true; }

    public boolean in(int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
}
