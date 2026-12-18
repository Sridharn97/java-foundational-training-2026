package com.model;

//2. Creating Model Class For Product Review
public class ProductReview {
    private Product product;
    private int id;
    private String review;

    public ProductReview() {
    }

    public ProductReview(Product product, int id, String review) {
        this.product = product;
        this.id = id;
        this.review = review;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    @Override
    public String toString() {
        return "ProductReview{" +
                "id=" + id +
                ", product=" + product +
                ", review='" + review + '\'' +
                '}';
    }
}
