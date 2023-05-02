package com.landbay.mortgageallocation.data.mortgages;

import com.opencsv.bean.CsvBindByName;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

/**
 * Represents a mortgage that has requested funding from Landbay
 *
 * @author Will Lake
 */
public class Mortgage {

    @CsvBindByName(column = "Borrower Name", required = true)
    private String borrower;

    @CsvBindByName
    private String product;

    @CsvBindByName
    private int amount;

    /**
     * Create a specific mortgage
     *
     * @param borrower The name of the borrower
     * @param product  The product they wish to borrow with
     * @param amount   The ammount they want to borrow
     */
    public Mortgage(String borrower, String product, int amount) {
        this.borrower = borrower;
        this.product = product;
        this.amount = amount;
    }

    /**
     * Create a mortgage without specific values
     */
    public Mortgage() {
    }

    public String getBorrower() {
        return borrower;
    }

    public String getProduct() {
        return product;
    }

    public int getAmount() {
        return amount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Mortgage mortgage = (Mortgage) o;
        return Objects.equals(borrower, mortgage.borrower)
                && Objects.equals(product, mortgage.product)
                && Objects.equals(amount, mortgage.amount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(borrower, product, amount);
    }

    @Override
    public String toString() {
        return "Mortgage{" +
                "borrower='" + borrower + '\'' +
                ", product='" + product + '\'' +
                ", amount='£" + NumberFormat.getNumberInstance(Locale.UK).format(amount) + '\'' +
                '}';
    }
}
