package amusementpark.model;

import java.time.LocalDateTime;

// Продажа билетов на аттракцион
public class Sale {

    private final int id;
    private final Attraction attraction;
    private final int quantity;
    private final int unitPrice;
    private final int totalPrice;
    private final String paymentType;
    private final LocalDateTime saleDate;

    public Sale(
        int id,
        Attraction attraction,
        int quantity,
        int unitPrice,
        int totalPrice,
        String paymentType,
        LocalDateTime saleDate
    ) {
        this.id = id;
        this.attraction = attraction;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
        this.paymentType = paymentType;
        this.saleDate = saleDate;
    }

    public int getId() {
        return id;
    }

    public Attraction getAttraction() {
        return attraction;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getUnitPrice() {
        return unitPrice;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public LocalDateTime getSaleDate() {
        return saleDate;
    }
}