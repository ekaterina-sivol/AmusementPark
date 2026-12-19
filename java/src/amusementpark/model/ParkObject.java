package amusementpark.model;

// Базовый класс именованных объектов парка
public abstract class ParkObject {

    private int id;
    private String name;

    public ParkObject(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}