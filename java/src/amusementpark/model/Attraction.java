package amusementpark.model;

// Аттракцион парка развлечений
public class Attraction extends ParkObject {

    private Category category;
    private int price;
    private int minAge;
    private int minHeight;
    private boolean available;

    public Attraction(
        int id,
        String name,
        Category category,
        int price,
        int minAge,
        int minHeight,
        boolean available
    ) {
        super(id, name);

        this.category = category;
        this.price = price;
        this.minAge = minAge;
        this.minHeight = minHeight;
        this.available = available;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getMinAge() {
        return minAge;
    }

    public void setMinAge(int minAge) {
        this.minAge = minAge;
    }

    public int getMinHeight() {
        return minHeight;
    }

    public void setMinHeight(int minHeight) {
        this.minHeight = minHeight;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}