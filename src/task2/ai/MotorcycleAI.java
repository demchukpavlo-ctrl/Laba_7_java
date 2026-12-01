package task2.ai;

import java.util.List;

import task2.model.Motorcycle;
import task2.model.Unit;

/**
 * Поведінка мотоциклів (варіант 8): рух вздовж осі Y від одного краю
 * області симуляції до іншого зі швидкістю V, з розворотом біля меж.
 */
public class MotorcycleAI extends BaseAI {

    public MotorcycleAI(List<Unit> units, SimulationArea area) {
        super("Потік-Мотоцикли", units, area);
    }

    @Override
    protected boolean controls(Unit unit) {
        return unit.getVehicle() instanceof Motorcycle;
    }

    @Override
    protected void move(Unit unit, double speed, int width, int height) {
        double y = unit.getY() + unit.getDir() * speed;
        if (y <= 0) {
            y = 0;
            unit.setDir(1);
        } else if (y + unit.getHeight() >= height) {
            y = height - unit.getHeight();
            unit.setDir(-1);
        }
        unit.setY(y);
    }

    @Override
    public String getKindName() {
        return "Мотоцикли";
    }
}
