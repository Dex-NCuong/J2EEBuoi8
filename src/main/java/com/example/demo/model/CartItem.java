package com.example.demo.model;

import java.io.Serializable;

public class CartItem implements Serializable {

    private Long productId;
    private String productName;
    private Long price;
    private String image;
    private int quantity;

    public CartItem() {}

    public CartItem(Long productId, String productName, Long price, String image, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.image = image;
        this.quantity = quantity;
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Long getPrice() { return price; }
    public void setPrice(Long price) { this.price = price; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public Long getSubtotal() {
        return price * quantity;
    }
}
