package com.landbay.mortgageallocation.calc;

import com.landbay.mortgageallocation.data.mortgages.Mortgage;

import java.text.NumberFormat;
import java.util.Locale;

public class MortgageFunded extends Mortgage {
    private final int amountFunded;

    public MortgageFunded(Mortgage mortgage, int amountFunded) {
        super(mortgage.getBorrower(), mortgage.getProduct(), mortgage.getAmount());
        this.amountFunded = amountFunded;
    }

    public int getAmountFunded() {
        return amountFunded;
    }

    @Override
    public String toString() {
        return "MortgageFunded{" +
                "borrower='" + getBorrower() + '\'' +
                ", product='" + getProduct() + '\'' +
                ", amount='£" + NumberFormat.getNumberInstance(Locale.UK).format(getAmount()) + '\'' +
                ", amountFunded=" + amountFunded +
                '}';
    }
}
