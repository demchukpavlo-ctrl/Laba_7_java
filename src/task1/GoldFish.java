package task1;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

/**
 * Золота рибка: рухається вздовж осі X від одного краю області симуляції
 * до іншого; досягнувши краю, розвертається у зворотному напрямку.
 */
public class GoldFish extends Fish {

    public GoldFish(double x, double y, int dir) {
        super(x, y, dir, 46, new Color(255, 170, 0));
    }

    @Override
    public void move(double speed, int width, int height) {
        x += dir * speed;
        if (x <= 0) {
            x = 0;
            dir = 1;
        } else if (x + size >= width) {
            x = width - size;
            dir = -1;
        }
    }

    @Override
    public void draw(Graphics2D g) {
        int ix = (int) x;
        int iy = (int) y;
        int h = size / 2;
        int body = size * 3 / 4;
        int tail = size - body;
        // тулуб
        int bodyX = dir > 0 ? ix + tail : ix;
        g.setColor(color);
        g.fillOval(bodyX, iy, body, h);
        // хвіст (з протилежного до напрямку руху боку)
        Polygon p = new Polygon();
        if (dir > 0) {
            p.addPoint(ix + tail + 2, iy + h / 2);
            p.addPoint(ix, iy);
            p.addPoint(ix, iy + h);
        } else {
            p.addPoint(ix + body - 2, iy + h / 2);
            p.addPoint(ix + size, iy);
            p.addPoint(ix + size, iy + h);
        }
        g.setColor(color.darker());
        g.fillPolygon(p);
        // око
        int eyeX = dir > 0 ? bodyX + body - 10 : bodyX + 6;
        g.setColor(Color.BLACK);
        g.fillOval(eyeX, iy + h / 3, 4, 4);
    }

    @Override
    public String getKind() {
        return "Золота рибка";
    }
}
