package task2.ai;

/**
 * Область симуляції, в межах якої рухаються об'єкти.
 * Реалізація має повертати розміри потокобезпечно (наприклад, з volatile-полів).
 */
public interface SimulationArea {

    int getAreaWidth();

    int getAreaHeight();
}
