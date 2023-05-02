package com.landbay.mortgageallocation.calc;

import com.landbay.mortgageallocation.data.mortgages.Mortgage;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Allocation {

    private final Map<String, Set<Mortgage>> fundersOfMortgage = new HashMap<>();

    public int getAllocatedFundingValueForFunder(final String funder) {
        return fundersOfMortgage.get(funder).stream()
                .mapToInt(Mortgage::getAmount)
                .sum();
    }

    public void allocate(Mortgage mortgage, String funder) {
        Set<Mortgage> mortgagesByFunder = fundersOfMortgage.containsKey(funder)
                ? fundersOfMortgage.get(funder)
                : new HashSet<>();

        if (mortgagesByFunder.stream().filter(mortgage1 -> mortgage1.sameMortgageWithoutAllocation(mortgage)).toList().size() != 0) {
            Mortgage m = mortgagesByFunder.stream().filter(mortgage1 -> mortgage1.sameMortgageWithoutAllocation(mortgage)).toList().get(0);
            mortgagesByFunder.remove(m);
            mortgagesByFunder.add(new Mortgage(m.getBorrower(), m.getProduct(), m.getAmount() + mortgage.getAmount()));
        } else {
            mortgagesByFunder.add(mortgage);
        }

        fundersOfMortgage.put(funder, mortgagesByFunder);
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Allocation:").append(System.lineSeparator());
        for (String funder : fundersOfMortgage.keySet()) {
            sb.append(" ").append(funder).append("   Total: £").append(NumberFormat.getNumberInstance(Locale.UK).format(getAllocatedFundingValueForFunder(funder))).append(System.lineSeparator());
            Set<Mortgage> mortgageSetForFunder = fundersOfMortgage.get(funder);
            for (Mortgage mortgage : mortgageSetForFunder) {
                sb.append("  - ").append(mortgage).append(System.lineSeparator());
            }
        }
        return sb.toString();
    }
}
