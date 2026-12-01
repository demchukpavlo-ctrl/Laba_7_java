package task1;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

/**
 * Гупі (невибаглива живородна акваріумна рибка): рухається вздовж осі Y
 * з одного краю області симуляції до іншого; досягнувши краю,
 * розвертається у зворотному напрямку.
 */
public class Guppy extends Fish {

    private static final Color[] TAIL_COLORS = {
            new Color(0, 150, 255), new Color(230, 40, 120), new Color(120, 200, 40), new Color(160, 80, 220)
    };

    private final Color tailColor;

    public Guppy(double x, double y, int dir, int colorIndex) {
        super(x, y, dir, 30, new Color(170, 180, 190));
        this.tailColor = TAIL_COLORS[Math.floorMod(colorIndex, TAIL_COLORS.length)];
    }

    @Override
    public void move(double speed, int width, int height) {
        y += dir * speed;
        if (y <= 0) {
            y = 0;
            dir = 1;
        } else if (y + size >= height) {
            y = height - size;
            dir = -1;
        }
    }

    @Override
    public void draw(Graphics2D g) {
        // рибка пливе вертикально: голова в напрямку руху
        int ix = (int) x;
        int iy = (int) y;
        int w = size / 2;
        int body = size * 3 / 5;
        int tail = size - body;
        int bodyY = dir > 0 ? iy + tail : iy;
        g.setColor(color);
        g.fillOval(ix + w / 6, bodyY, w * 2 / 3, body);
        Polygon p = new Polygon();
        if (dir > 0) {
            p.addPoint(ix + w / 2, iy + tail + 2);
            p.addPoint(ix, iy);
            p.addPoint(ix + w, iy);
        } else {
            p.addPoint(ix + w / 2, iy + body - 2);
            p.addPoint(ix, iy + size);
            p.addPoint(ix + w, iy + size);
        }
        g.setColor(tailColor);
        g.fillPolygon(p);
        int eyeY = dir > 0 ? bodyY + body - 7 : bodyY + 3;
        g.setColor(Color.BLACK);
        g.fillOval(ix + w / 2 - 2, eyeY, 3, 3);
    }

    @Override
    public String getKind() {
        return "Гупі";
    }
}
