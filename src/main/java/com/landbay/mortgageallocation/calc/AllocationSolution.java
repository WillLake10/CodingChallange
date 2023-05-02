package com.landbay.mortgageallocation.calc;

import com.landbay.mortgageallocation.data.mortgages.Mortgage;
import org.chocosolver.solver.Solution;
import org.chocosolver.solver.variables.IntVar;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AllocationSolution {

    List<FunderAllocation> funderAllocations;

    public AllocationSolution(Solution solution, List<Mortgage> allMortgage, List<String> uniqueFunders, IntVar[][] fundingForMortgage){

        this.funderAllocations = new ArrayList<>();
        for (int i = 0; i < uniqueFunders.size(); i++) {
            List<MortgageFunded> mortgageFunded = new ArrayList<>();
            for (int j = 0; j < allMortgage.size(); j++) {
                if (solution.getIntVal(fundingForMortgage[j][i]) != 0) {
                    mortgageFunded.add(new MortgageFunded(allMortgage.get(j), fundingForMortgage[j][i].getValue()));
                }
            }
            this.funderAllocations.add(new FunderAllocation(mortgageFunded, uniqueFunders.get(i)));
        }
    }

    @Override
    public String toString() {
        return "AllocationSolution{" +
                "funderAllocations=" + funderAllocations +
                '}';
    }

    public String toPPString() {
        StringBuilder sb = new StringBuilder();
        sb.append(System.lineSeparator()).append("Allocation:").append(System.lineSeparator());
        for (FunderAllocation funderAllocation : this.funderAllocations) {
            int sum = funderAllocation.getMortgages().stream()
                    .map(MortgageFunded::getAmountFunded)
                    .reduce(0, Integer::sum);

            sb.append(funderAllocation.getFunder()).append("    Total: ")
                    .append(NumberFormat.getNumberInstance(Locale.UK).format(sum))
                    .append(System.lineSeparator());

            for (int j = 0; j < funderAllocation.getMortgages().size(); j++) {
                MortgageFunded mf = funderAllocation.getMortgages().get(j);
                sb.append("  - Borrower: ")
                        .append(mf.getBorrower()).append(", Product: ")
                        .append(mf.getProduct()).append(", Amount Requested: ")
                        .append(mf.getAmount()).append(", Amount Provided: ")
                        .append(mf.getAmountFunded()).append(System.lineSeparator());

            }
        }
        return sb.toString();
    }
}
