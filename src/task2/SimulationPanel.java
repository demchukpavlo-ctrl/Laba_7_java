package task2;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.Timer;

import task2.ai.SimulationArea;
import task2.model.Car;
import task2.model.Unit;

/**
 * Область симуляції. Візуалізація виконується виключно в потоці обробки
 * подій (EDT): Swing Timer кожні REPAINT_MS мс викликає repaint(), а
 * paintComponent() читає спільну колекцію під її монітором.
 */
public class SimulationPanel extends JPanel implements SimulationArea {

    public static final int REPAINT_MS = 30;

    private final List<Unit> units;
    private final Timer repaintTimer;
    private volatile int areaWidth;
    private volatile int areaHeight;

    public SimulationPanel(List<Unit> units) {
        this.units = units;
        setPreferredSize(new Dimension(720, 460));
        setBackground(new Color(70, 75, 80));
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                areaWidth = getWidth();
                areaHeight = getHeight();
            }
        });
        repaintTimer = new Timer(REPAINT_MS, e -> repaint());
        repaintTimer.start();
    }

    public void stopRepaint() {
        repaintTimer.stop();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawRoadMarks(g2);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        synchronized (units) {
            for (Unit u : units) {
                if (u.getVehicle() instanceof Car) {
                    drawCar(g2, u);
                } else {
                    drawMotorcycle(g2, u);
                }
            }
        }
        g2.dispose();
    }

    /** Розмітка: штрихові лінії по горизонталі та вертикалі. */
    private void drawRoadMarks(Graphics2D g) {
        g.setColor(new Color(110, 115, 120));
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] { 14, 14 }, 0));
        for (int y = 60; y < getHeight(); y += 90) {
            g.drawLine(0, y, getWidth(), y);
        }
        for (int x = 60; x < getWidth(); x += 120) {
            g.drawLine(x, 0, x, getHeight());
        }
        g.setStroke(new BasicStroke(1));
    }

    private void drawCar(Graphics2D g, Unit u) {
        int x = (int) u.getX();
        int y = (int) u.getY();
        int w = u.getWidth();
        int h = u.getHeight();
        Car car = (Car) u.getVehicle();
        g.setColor(colorFor(car.getBrand()));
        g.fillRoundRect(x, y + 4, w, h - 8, 10, 10);
        // вікна: «перед» автомобіля в напрямку руху
        g.setColor(new Color(190, 230, 255));
        int wx = u.getDir() > 0 ? x + w - 18 : x + 6;
        g.fillRect(wx, y + 7, 12, h - 14);
        // колеса
        g.setColor(Color.BLACK);
        g.fillRect(x + 6, y, 10, 5);
        g.fillRect(x + w - 16, y, 10, 5);
        g.fillRect(x + 6, y + h - 5, 10, 5);
        g.fillRect(x + w - 16, y + h - 5, 10, 5);
        g.setColor(Color.WHITE);
        g.drawString(car.getBrand(), x + 2, y - 2);
    }

    private void drawMotorcycle(Graphics2D g, Unit u) {
        int x = (int) u.getX();
        int y = (int) u.getY();
        int w = u.getWidth();
        int h = u.getHeight();
        // колеса спереду і ззаду (рух вертикальний)
        g.setColor(Color.BLACK);
        g.fillOval(x + w / 2 - 4, y, 8, 12);
        g.fillOval(x + w / 2 - 4, y + h - 12, 8, 12);
        g.setColor(new Color(220, 50, 40));
        g.fillRoundRect(x + w / 2 - 5, y + 9, 10, h - 18, 6, 6);
        // кермо з боку руху
        g.setColor(Color.LIGHT_GRAY);
        int hy = u.getDir() > 0 ? y + h - 15 : y + 13;
        g.fillRect(x, hy, w, 3);
        g.setColor(Color.WHITE);
        g.drawString(u.getVehicle().getName(), x + w + 2, y + h / 2);
    }

    private static Color colorFor(String brand) {
        Color[] palette = { new Color(30, 120, 220), new Color(250, 200, 40), new Color(40, 170, 90),
                new Color(240, 120, 30), new Color(150, 90, 210) };
        return palette[Math.floorMod(brand.hashCode(), palette.length)];
    }

    @Override
    public int getAreaWidth() {
        return areaWidth;
    }

    @Override
    public int getAreaHeight() {
        return areaHeight;
    }
}
