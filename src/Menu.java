import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import task1.AquariumFrame;
import task2.SimulationFrame;

/**
 * Головне вікно лабораторної роботи №7 — запуск завдань.
 */
public class Menu extends JFrame {

    public Menu() {
        super("Лабораторна робота №7");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(0, 10));

        JLabel title = new JLabel("Багатопотокове програмування в Java", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(16f));
        title.setBorder(BorderFactory.createEmptyBorder(14, 20, 0, 20));
        add(title, BorderLayout.NORTH);

        JButton task1 = new JButton("Завдання 1 (варіант 3): золоті рибки та гупі");
        JButton task2 = new JButton("Завдання 2 (варіант 8): автомобілі та мотоцикли (BaseAI)");
        JButton about = new JButton("Про програму");
        JButton exit = new JButton("Вихід");
        task1.addActionListener(e -> new AquariumFrame().setVisible(true));
        task2.addActionListener(e -> new SimulationFrame().setVisible(true));
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Лабораторна робота №7\nБагатопотокове програмування в Java\n\n"
                        + "Виконав: Демчук Павло, група 241б", "Про програму",
                JOptionPane.INFORMATION_MESSAGE));
        exit.addActionListener(e -> System.exit(0));

        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 8));
        buttons.setBorder(BorderFactory.createEmptyBorder(6, 20, 20, 20));
        buttons.add(task1);
        buttons.add(task2);
        buttons.add(about);
        buttons.add(exit);
        add(buttons, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // залишаємо стандартний вигляд
            }
            new Menu().setVisible(true);
        });
    }
}
