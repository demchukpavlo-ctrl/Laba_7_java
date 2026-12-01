package task2.model;

/**
 * Об'єкт симуляції: транспортний засіб з ієрархії лабораторної роботи №3
 * разом із його положенням і напрямком руху в області симуляції.
 * Координати змінюються тільки потоком-AI під блокуванням спільної колекції.
 */
public class Unit {

    private final Vehicle vehicle;
    private final int width;   // розміри зображення, px
    private final int height;
    private double x;
    private double y;
    private int dir;           // +1 або -1

    public Unit(Vehicle vehicle, double x, double y, int dir, int width, int height) {
        this.vehicle = vehicle;
        this.x = x;
        this.y = y;
        this.dir = dir >= 0 ? 1 : -1;
        this.width = width;
        this.height = height;
    }

    public Vehicle getVehicle() { return vehicle; }
    public double getX() { return x; }
    public double getY() { return y; }
    public int getDir() { return dir; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public void setDir(int dir) { this.dir = dir >= 0 ? 1 : -1; }

    @Override
    public String toString() {
        return String.format("%s '%s' (%.0f; %.0f)", vehicle.getType(), vehicle.getName(), x, y);
    }
}
