package task2.model;

/**
 * Підклас "Мотоцикл" — новий клас ієрархії транспортних засобів
 * з лабораторної роботи №3, доданий для варіанта 8.
 */
public class Motorcycle extends Vehicle {
    private int engineVolume;   // об'єм двигуна, см³
    private boolean sidecar;    // наявність коляски

    public Motorcycle() {
        super();
        engineVolume = 125;
        sidecar = false;
    }

    public Motorcycle(String name, int maxSpeed, int capacity, int year,
                      int engineVolume, boolean sidecar) {
        super(name, maxSpeed, capacity, year);
        this.engineVolume = engineVolume;
        this.sidecar = sidecar;
    }

    public int getEngineVolume() { return engineVolume; }
    public boolean hasSidecar() { return sidecar; }

    @Override
    public String getType() {
        return "Мотоцикл";
    }

    @Override
    public void Show() {
        super.Show();
        System.out.println("  Об'єм двигуна: " + engineVolume + " см³");
        System.out.println("  Коляска: " + (sidecar ? "так" : "ні"));
    }

    @Override
    public String toString() {
        return super.toString() + " Motorcycle{engineVolume=" + engineVolume
                + ", sidecar=" + sidecar + "}";
    }
}
