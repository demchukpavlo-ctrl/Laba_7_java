package task2;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import task2.ai.BaseAI;
import task2.ai.CarAI;
import task2.ai.MotorcycleAI;
import task2.model.Car;
import task2.model.Motorcycle;
import task2.model.Unit;
import task2.model.Vehicle;

/**
 * Завдання 2 (варіант 8). Доопрацювання програми з лабораторної роботи №3
 * (ієрархія транспортних засобів): автомобілі рухаються вздовж осі X,
 * мотоцикли — вздовж осі Y. Кожен вид керується окремим потоком-нащадком BaseAI.
 * На панелі керування — кнопки «Пауза» / «Продовжити» та вибір пріоритету
 * (JComboBox) для кожного потоку.
 */
public class SimulationFrame extends JFrame {

    private static final String[] PRIORITY_NAMES = {
            "MIN_PRIORITY (1)", "NORM_PRIORITY (5)", "MAX_PRIORITY (10)"
    };
    private static final int[] PRIORITY_VALUES = {
            Thread.MIN_PRIORITY, Thread.NORM_PRIORITY, Thread.MAX_PRIORITY
    };

    private static final String[][] CAR_DATA = {
            { "Corolla", "180", "Toyota" }, { "Golf", "200", "Volkswagen" }, { "Model 3", "225", "Tesla" },
            { "Logan", "170", "Renault" }, { "Octavia", "210", "Skoda" }
    };
    private static final String[][] MOTO_DATA = {
            { "Ninja", "250" }, { "Іж", "120" }, { "Harley", "180" }, { "Yamaha R1", "290" }, { "Дніпро", "105" }
    };

    private final List<Unit> units = Collections.synchronizedList(new ArrayList<>());
    private final SimulationPanel panel = new SimulationPanel(units);
    private final List<BaseAI> ais = new ArrayList<>();
    private final List<JLabel> stateLabels = new ArrayList<>();
    private final Random random = new Random();
    private int carCounter;
    private int motoCounter;

    public SimulationFrame() {
        super("Завдання 2 (варіант 8): автомобілі та мотоцикли — потоки BaseAI");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        add(panel, BorderLayout.CENTER);

        ais.add(new CarAI(units, panel));
        ais.add(new MotorcycleAI(units, panel));

        add(createControlPanel(), BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);

        for (int i = 0; i < 3; i++) {
            addCar();
            addMotorcycle();
        }
        for (BaseAI ai : ais) {
            ai.start();
        }

        Timer status = new Timer(150, e -> updateStates());
        status.start();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                status.stop();
                panel.stopRepaint();
                for (BaseAI ai : ais) {
                    ai.shutdown();
                }
            }
        });
    }

    private JPanel createControlPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Панель керування потоками"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 5, 3, 5);
        c.anchor = GridBagConstraints.WEST;

        int row = 0;
        for (BaseAI ai : ais) {
            c.gridy = row++;
            c.gridx = 0;
            JLabel name = new JLabel(ai.getKindName() + ":");
            name.setFont(name.getFont().deriveFont(Font.BOLD));
            p.add(name, c);

            JButton pause = new JButton("Пауза");
            JButton resume = new JButton("Продовжити");
            resume.setEnabled(false);
            pause.addActionListener(e -> {
                ai.pauseAI();
                pause.setEnabled(false);
                resume.setEnabled(true);
            });
            resume.addActionListener(e -> {
                ai.resumeAI();
                pause.setEnabled(true);
                resume.setEnabled(false);
            });
            c.gridx = 1;
            p.add(pause, c);
            c.gridx = 2;
            p.add(resume, c);

            c.gridx = 3;
            p.add(new JLabel("Пріоритет:"), c);
            JComboBox<String> priority = new JComboBox<>(PRIORITY_NAMES);
            priority.setSelectedIndex(1);
            priority.addActionListener(e -> ai.setPriority(PRIORITY_VALUES[priority.getSelectedIndex()]));
            c.gridx = 4;
            p.add(priority, c);

            JLabel state = new JLabel();
            state.setPreferredSize(new java.awt.Dimension(250, 20));
            stateLabels.add(state);
            c.gridx = 5;
            p.add(state, c);
        }

        JPanel extra = new JPanel();
        JButton addCar = new JButton("Додати автомобіль");
        JButton addMoto = new JButton("Додати мотоцикл");
        JButton list = new JButton("Список об'єктів");
        addCar.addActionListener(e -> addCar());
        addMoto.addActionListener(e -> addMotorcycle());
        list.addActionListener(e -> showList());
        extra.add(addCar);
        extra.add(addMoto);
        extra.add(list);
        c.gridy = row;
        c.gridx = 0;
        c.gridwidth = 6;
        c.anchor = GridBagConstraints.CENTER;
        p.add(extra, c);
        return p;
    }

    /** Додавання автомобіля у випадковій позиції (додавання — під монітором колекції). */
    private void addCar() {
        String[] d = CAR_DATA[carCounter++ % CAR_DATA.length];
        Car car = new Car(d[0], Integer.parseInt(d[1]), 5, 2015 + random.nextInt(11), d[2], "бензин", 4);
        int w = 60, h = 30;
        int areaW = Math.max(panel.getAreaWidth(), panel.getPreferredSize().width);
        int areaH = Math.max(panel.getAreaHeight(), panel.getPreferredSize().height);
        units.add(new Unit(car, random.nextInt(areaW - w), 20 + random.nextInt(areaH - h - 40),
                random.nextBoolean() ? 1 : -1, w, h));
    }

    private void addMotorcycle() {
        String[] d = MOTO_DATA[motoCounter++ % MOTO_DATA.length];
        Motorcycle moto = new Motorcycle(d[0], Integer.parseInt(d[1]), 2, 2010 + random.nextInt(16),
                250 + 250 * random.nextInt(4), random.nextBoolean());
        int w = 18, h = 44;
        int areaW = Math.max(panel.getAreaWidth(), panel.getPreferredSize().width);
        int areaH = Math.max(panel.getAreaHeight(), panel.getPreferredSize().height);
        units.add(new Unit(moto, 20 + random.nextInt(areaW - w - 80), random.nextInt(areaH - h),
                random.nextBoolean() ? 1 : -1, w, h));
    }

    /** Вікно зі списком об'єктів (дані транспортних засобів з лаб. роботи №3). */
    private void showList() {
        StringBuilder sb = new StringBuilder();
        synchronized (units) {
            int i = 1;
            for (Unit u : units) {
                Vehicle v = u.getVehicle();
                sb.append(i++).append(". ").append(v.getType()).append(" «").append(v.getName()).append("», ")
                        .append(v.getMaxSpeed()).append(" км/год, ").append(v.getYear()).append(" р.");
                if (v instanceof Car car) {
                    sb.append(", марка ").append(car.getBrand());
                } else if (v instanceof Motorcycle m) {
                    sb.append(", ").append(m.getEngineVolume()).append(" см³")
                            .append(m.hasSidecar() ? ", з коляскою" : "");
                }
                sb.append(String.format(" — (%.0f; %.0f)%n", u.getX(), u.getY()));
            }
        }
        JTextArea text = new JTextArea(sb.toString(), 12, 80);
        text.setEditable(false);
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(text), "Об'єкти симуляції",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateStates() {
        for (int i = 0; i < ais.size(); i++) {
            BaseAI ai = ais.get(i);
            JLabel l = stateLabels.get(i);
            l.setText(String.format("%s, пріоритет %d, кроків %d", ai.getState(), ai.getPriority(), ai.getSteps()));
            l.setForeground(ai.isPaused() ? new Color(190, 40, 40) : new Color(30, 130, 50));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimulationFrame().setVisible(true));
    }
}
