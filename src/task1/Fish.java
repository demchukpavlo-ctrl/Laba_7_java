package task1;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Базовий клас рибки в акваріумі (область симуляції).
 * Зберігає координати, напрямок руху та розмір.
 */
public abstract class Fish {

    protected double x;      // координата лівого верхнього кута
    protected double y;
    protected int dir;       // напрямок руху: +1 або -1
    protected final int size; // довжина рибки, px
    protected final Color color;

    protected Fish(double x, double y, int dir, int size, Color color) {
        this.x = x;
        this.y = y;
        this.dir = dir >= 0 ? 1 : -1;
        this.size = size;
        this.color = color;
    }

    /**
     * Один крок руху зі швидкістю speed у межах області width × height.
     * Досягнувши краю, рибка розвертається у зворотному напрямку.
     */
    public abstract void move(double speed, int width, int height);

    /** Малювання рибки. */
    public abstract void draw(Graphics2D g);

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getDir() {
        return dir;
    }

    public int getSize() {
        return size;
    }

    /** Назва виду рибки. */
    public abstract String getKind();

    @Override
    public String toString() {
        return String.format("%s{x=%.0f, y=%.0f, dir=%d}", getKind(), x, y, dir);
    }
}
