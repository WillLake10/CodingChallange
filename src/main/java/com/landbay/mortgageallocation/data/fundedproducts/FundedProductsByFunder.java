package com.landbay.mortgageallocation.data.fundedproducts;

import com.opencsv.bean.CsvBindByName;

import java.util.Objects;

/**
 * Represents what products a funder is happy to fund
 *
 * @author William Lake
 */
public class FundedProductsByFunder {

    @CsvBindByName(column = "Funder code name", required = true)
    private String funder;

    @CsvBindByName
    private String product;

    public FundedProductsByFunder(String funder, String product) {
        this.funder = funder;
        this.product = product;
    }

    public FundedProductsByFunder() {
    }

    public String getFunder() {
        return funder;
    }

    public String getProduct() {
        return product;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FundedProductsByFunder that = (FundedProductsByFunder) o;
        return Objects.equals(funder, that.funder) && Objects.equals(product, that.product);
    }

    @Override
    public int hashCode() {
        return Objects.hash(funder, product);
    }

    @Override
    public String toString() {
        return "FundedProductsByFunder{" +
                "funder='" + funder + '\'' +
                ", product='" + product + '\'' +
                '}';
    }
}
