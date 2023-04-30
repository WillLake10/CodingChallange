package com.lake.william.landbaycodingchallange.data.products;

import com.opencsv.bean.CsvBindByName;

import java.util.Objects;

/**
 * Represents a Product that can be on sale by Landbay
 *
 * @author Will Lake
 */
public class Product {

    @CsvBindByName(column = "Product id", required = true)
    private String productId;

    @CsvBindByName
    private String rate;

    @CsvBindByName
    private String name;

    /**
     * Create a specific product
     *
     * @param productId The unique ID of a product
     * @param rate      The rate at which the mortgage is provided
     * @param name      The name of this specific product
     */
    public Product(String productId, String rate, String name) {
        this.productId = productId;
        this.rate = rate;
        this.name = name;
    }

    /**
     * Create a product without specified values
     */
    public Product() {
    }

    /**
     * Gets the product's id
     *
     * @return A String containing the product's id
     */
    public String getProductId() {
        return productId;
    }

    /**
     * Gets the product's rate
     *
     * @return A String containing the product's rate
     */
    public String getRate() {
        return rate;
    }

    /**
     * Gets the product's name
     *
     * @return A String containing the product's name
     */
    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(productId, product.productId)
                && Objects.equals(rate, product.rate)
                && Objects.equals(name, product.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, rate, name);
    }

    @Override
    public String toString() {
        return "Product{" +
                "productId='" + productId + '\'' +
                ", rate='" + rate + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}
