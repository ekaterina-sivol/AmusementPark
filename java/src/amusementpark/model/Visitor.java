package amusementpark.model;

// Посетитель парка развлечений
public class Visitor {

    private final int age;
    private final int height;

    public Visitor(int age, int height) {
        this.age = age;
        this.height = height;
    }

    public int getAge() {
        return age;
    }

    public int getHeight() {
        return height;
    }
}