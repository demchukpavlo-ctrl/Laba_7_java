package task2.ai;

import java.util.List;

import task2.model.Unit;

/**
 * Базова поведінка (AI) об'єктів одного виду, що працює в окремому потоці.
 * Потік працює зі спільною колекцією об'єктів (synchronizedList) і змінює
 * координати лише тих об'єктів, якими керує (метод controls()).
 *
 * Призупинення та відновлення реалізовано керуючим прапорцем paused
 * і методами монітора wait() / notifyAll() (без застарілих suspend()/resume()).
 */
public abstract class BaseAI extends Thread {

    /** Інтервал між кроками симуляції, мс. */
    public static final int DELAY = 20;
    /** Масштаб: швидкість V (px/крок) = максимальна швидкість ТЗ (км/год) × SPEED_SCALE. */
    public static final double SPEED_SCALE = 0.025;

    protected final List<Unit> units;
    protected final SimulationArea area;

    private final Object pauseLock = new Object();
    private boolean paused;           // захищено монітором pauseLock
    private volatile boolean running = true;
    private volatile long steps;

    protected BaseAI(String name, List<Unit> units, SimulationArea area) {
        super(name);
        this.units = units;
        this.area = area;
        setDaemon(true);
        // потік успадковує пріоритет потоку-творця (EDT має 6), тому задаємо явно
        setPriority(NORM_PRIORITY);
    }

    /** Чи керує цей AI заданим об'єктом. */
    protected abstract boolean controls(Unit unit);

    /** Один крок переміщення об'єкта в області width × height. */
    protected abstract void move(Unit unit, double speed, int width, int height);

    /** Назва виду об'єктів, якими керує AI. */
    public abstract String getKindName();

    @Override
    public final void run() {
        try {
            while (running) {
                waitWhilePaused();
                int w = area.getAreaWidth();
                int h = area.getAreaHeight();
                if (w > 0 && h > 0) {
                    synchronized (units) {
                        for (Unit u : units) {
                            if (controls(u)) {
                                move(u, speedOf(u), w, h);
                            }
                        }
                    }
                    steps++;
                }
                Thread.sleep(DELAY);
            }
        } catch (InterruptedException e) {
            // потік перервано — завершуємо роботу
        }
    }

    /** Якщо встановлено прапорець паузи, потік чекає на моніторі pauseLock. */
    private void waitWhilePaused() throws InterruptedException {
        synchronized (pauseLock) {
            while (paused && running) {
                pauseLock.wait();
            }
        }
    }

    /** Швидкість V об'єкта, пікселів за крок. */
    protected double speedOf(Unit unit) {
        return Math.max(1.0, unit.getVehicle().getMaxSpeed() * SPEED_SCALE);
    }

    /** Призупинити потік («Пауза»). */
    public void pauseAI() {
        synchronized (pauseLock) {
            paused = true;
        }
    }

    /** Відновити потік («Продовжити»). */
    public void resumeAI() {
        synchronized (pauseLock) {
            paused = false;
            pauseLock.notifyAll();
        }
    }

    public boolean isPaused() {
        synchronized (pauseLock) {
            return paused;
        }
    }

    /** Повна зупинка потоку (при закритті вікна). */
    public void shutdown() {
        running = false;
        resumeAI();
        interrupt();
    }

    public long getSteps() {
        return steps;
    }
}
