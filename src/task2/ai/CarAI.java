package task2.ai;

import java.util.List;

import task2.model.Car;
import task2.model.Unit;

/**
 * Поведінка автомобілів (варіант 8): рух вздовж осі X від одного краю
 * області симуляції до іншого зі швидкістю V, з розворотом біля меж.
 */
public class CarAI extends BaseAI {

    public CarAI(List<Unit> units, SimulationArea area) {
        super("Потік-Автомобілі", units, area);
    }

    @Override
    protected boolean controls(Unit unit) {
        return unit.getVehicle() instanceof Car;
    }

    @Override
    protected void move(Unit unit, double speed, int width, int height) {
        double x = unit.getX() + unit.getDir() * speed;
        if (x <= 0) {
            x = 0;
            unit.setDir(1);
        } else if (x + unit.getWidth() >= width) {
            x = width - unit.getWidth();
            unit.setDir(-1);
        }
        unit.setX(x);
    }

    @Override
    public String getKindName() {
        return "Автомобілі";
    }
}
