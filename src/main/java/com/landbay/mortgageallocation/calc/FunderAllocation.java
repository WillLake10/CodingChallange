package com.landbay.mortgageallocation.calc;

import java.util.List;

public class FunderAllocation {

    private final List<MortgageFunded> mortgages;
    private final String funder;

    public FunderAllocation(List<MortgageFunded> mortgages, String funder) {
        this.mortgages = mortgages;
        this.funder = funder;
    }

    public List<MortgageFunded> getMortgages() {
        return mortgages;
    }

    public String getFunder() {
        return funder;
    }

    @Override
    public String toString() {
        return "FunderAllocation{" +
                "funder='" + funder + '\'' +
                ", mortgages=" + mortgages +
                '}';
    }
}
