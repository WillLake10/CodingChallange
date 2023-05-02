package com.landbay.mortgageallocation.calc;

import com.landbay.mortgageallocation.data.mortgages.Mortgage;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * A record of how much of a mortgage has been funded
 *
 * @param mortgage     The mortgage that is being funded
 * @param amountFunded The amount of funds allocated to this mortgage
 */
public record PartialFundingOfMortgage(Mortgage mortgage, int amountFunded) {

    @Override
    public String toString() {
        return "PartialFundingOfMortgage{" +
                "borrower='" + mortgage.getBorrower() + '\'' +
                ", product='" + mortgage.getProduct() + '\'' +
                ", amount='" + NumberFormat.getNumberInstance(Locale.UK).format(mortgage.getAmount()) + '\'' +
                ", amountFunded=" + amountFunded +
                '}';
    }
}
