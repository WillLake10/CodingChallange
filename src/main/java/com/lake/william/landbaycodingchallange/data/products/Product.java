package com.lake.william.landbaycodingchallange.data.products;

import com.opencsv.bean.CsvBindByName;

public class Product {

    @CsvBindByName(column = "Product id", required = true)
    private String productId;

    @CsvBindByName
    private String rate;

    @CsvBindByName
    private String name;

    public Product() {
    }

    public String getProductId() {
        return productId;
    }

    public String getRate() {
        return rate;
    }

    public String getName() {
        return name;
    }
}
