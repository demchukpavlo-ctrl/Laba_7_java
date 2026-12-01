package task1;

import java.util.List;

/**
 * Завдання потоку, який керує рухом групи рибок одного виду.
 * Реалізує інтерфейс Runnable: об'єкт передається в конструктор Thread.
 * Кожні DELAY мілісекунд усі рибки групи зміщуються на SPEED пікселів.
 */
public class FishMover implements Runnable {

    /** Швидкість руху V, пікселів за один крок. */
    public static final double SPEED = 3.0;
    /** Інтервал між кроками, мс. */
    public static final int DELAY = 20;

    private final List<? extends Fish> fishes;
    private final AquariumPanel area;
    private volatile boolean running = true;
    private volatile long steps;

    /**
     * @param fishes спільна колекція рибок (synchronizedList), якою керує потік
     * @param area   область симуляції (з неї беруться розміри)
     */
    public FishMover(List<? extends Fish> fishes, AquariumPanel area) {
        this.fishes = fishes;
        this.area = area;
    }

    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            int w = area.getAreaWidth();
            int h = area.getAreaHeight();
            if (w > 0 && h > 0) {
                synchronized (fishes) {
                    for (Fish f : fishes) {
                        f.move(SPEED, w, h);
                    }
                }
                steps++;
                area.repaint(); // repaint() потокобезпечний: малювання виконає EDT
            }
            try {
                Thread.sleep(DELAY);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // відновлюємо прапорець і виходимо
            }
        }
    }

    /** М'яка зупинка потоку. */
    public void stop() {
        running = false;
    }

    public long getSteps() {
        return steps;
    }
}
