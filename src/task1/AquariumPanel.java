package task1;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.JPanel;

/**
 * Область симуляції — акваріум. Малює рибок обох видів.
 * Розміри області зберігаються у volatile-полях, щоб потоки руху
 * могли їх безпечно читати поза EDT.
 */
public class AquariumPanel extends JPanel {

    private final List<GoldFish> goldFishes;
    private final List<Guppy> guppies;
    private volatile int areaWidth;
    private volatile int areaHeight;

    public AquariumPanel(List<GoldFish> goldFishes, List<Guppy> guppies) {
        this.goldFishes = goldFishes;
        this.guppies = guppies;
        setPreferredSize(new Dimension(720, 440));
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                areaWidth = getWidth();
                areaHeight = getHeight();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, new Color(170, 225, 250), 0, getHeight(), new Color(30, 110, 170)));
        g2.fillRect(0, 0, getWidth(), getHeight());

        // малюємо під блокуванням колекції, щоб потік руху не змінював координати
        // посеред малювання
        synchronized (goldFishes) {
            for (Fish f : goldFishes) {
                f.draw(g2);
            }
        }
        synchronized (guppies) {
            for (Fish f : guppies) {
                f.draw(g2);
            }
        }
        g2.dispose();
    }

    public int getAreaWidth() {
        return areaWidth;
    }

    public int getAreaHeight() {
        return areaHeight;
    }
}
