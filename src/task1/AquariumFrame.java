package task1;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Завдання 1, варіант 3. Два окремі потоки керують рухом об'єктів:
 * потік «Золоті рибки» рухає рибок вздовж осі X, потік «Гупі» — вздовж осі Y.
 * Швидкість V та інтервал задано константами класу FishMover.
 */
public class AquariumFrame extends JFrame {

    private static final int GOLD_COUNT = 4;
    private static final int GUPPY_COUNT = 6;

    private final List<GoldFish> goldFishes = Collections.synchronizedList(new ArrayList<>());
    private final List<Guppy> guppies = Collections.synchronizedList(new ArrayList<>());
    private final AquariumPanel aquarium = new AquariumPanel(goldFishes, guppies);
    private final JLabel status = new JLabel();
    private final JButton startStop = new JButton("Зупинити");
    private final Random random = new Random();

    private FishMover goldMover;
    private FishMover guppyMover;
    private Thread goldThread;
    private Thread guppyThread;

    public AquariumFrame() {
        super("Завдання 1 (варіант 3): золоті рибки та гупі");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        add(aquarium, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        bottom.add(startStop, BorderLayout.WEST);
        status.setText("<html>&nbsp;<br>&nbsp;</html>"); // резервуємо два рядки під стан потоків
        bottom.add(status, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        startStop.addActionListener(e -> {
            if (isRunning()) {
                stopThreads();
            } else {
                startThreads();
            }
        });

        pack();
        setLocationRelativeTo(null);
        createFishes();
        startThreads();

        // оновлення рядка стану раз на 200 мс (Swing Timer працює в EDT)
        Timer info = new Timer(200, e -> updateStatus());
        info.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                info.stop();
                stopThreads();
            }
        });
    }

    /** Створення рибок у випадкових позиціях. */
    private void createFishes() {
        int w = aquarium.getPreferredSize().width;
        int h = aquarium.getPreferredSize().height;
        for (int i = 0; i < GOLD_COUNT; i++) {
            double y = 30 + i * (h - 80) / (double) (GOLD_COUNT - 1);
            goldFishes.add(new GoldFish(random.nextInt(w - 60), y, random.nextBoolean() ? 1 : -1));
        }
        for (int i = 0; i < GUPPY_COUNT; i++) {
            double x = 40 + i * (w - 80) / (double) GUPPY_COUNT;
            guppies.add(new Guppy(x, random.nextInt(h - 40), random.nextBoolean() ? 1 : -1, i));
        }
    }

    private void startThreads() {
        goldMover = new FishMover(goldFishes, aquarium);
        guppyMover = new FishMover(guppies, aquarium);
        goldThread = new Thread(goldMover, "Потік-ЗолотіРибки");
        guppyThread = new Thread(guppyMover, "Потік-Гупі");
        goldThread.setDaemon(true);
        guppyThread.setDaemon(true);
        // нові потоки успадковують пріоритет EDT, тому задаємо звичайний явно
        goldThread.setPriority(Thread.NORM_PRIORITY);
        guppyThread.setPriority(Thread.NORM_PRIORITY);
        goldThread.start();
        guppyThread.start();
        startStop.setText("Зупинити");
    }

    private void stopThreads() {
        if (goldMover != null) {
            goldMover.stop();
            guppyMover.stop();
            goldThread.interrupt();
            guppyThread.interrupt();
        }
        startStop.setText("Запустити");
    }

    private boolean isRunning() {
        return goldThread != null && goldThread.isAlive();
    }

    private void updateStatus() {
        if (goldThread == null) {
            return;
        }
        status.setText(String.format("<html>V = %.0f px за %d мс<br>%s: %s, кроків %d;&nbsp; %s: %s, кроків %d</html>",
                FishMover.SPEED, FishMover.DELAY,
                goldThread.getName(), goldThread.getState(), goldMover.getSteps(),
                guppyThread.getName(), guppyThread.getState(), guppyMover.getSteps()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AquariumFrame().setVisible(true));
    }
}
