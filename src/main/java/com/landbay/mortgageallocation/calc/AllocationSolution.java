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

    /**
     * A constructor that converts a provided Choco Solver solution into an AllocationSolution
     * @param solution A Choco Solver solution
     * @param allMortgage List of the mortgages that have been assigned funding
     * @param uniqueFunders List of the individual funders
     * @param fundingForMortgage A 2d array of how much is funded by which funder
     */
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

    public List<FunderAllocation> getFunderAllocations() {
        return funderAllocations;
    }

    @Override
    public String toString() {
        return "AllocationSolution{" +
                "funderAllocations=" + funderAllocations +
                '}';
    }

    /**
     * A pretty print version of the toString function to display the AllocationSolution in an easy-to-read format
     * @return String of the AllocationSolution
     */
    public String toPPString() {
        StringBuilder sb = new StringBuilder();
        sb.append(System.lineSeparator()).append("Allocation:").append(System.lineSeparator());
        for (FunderAllocation funderAllocation : this.funderAllocations) {
            int sum = funderAllocation.mortgages().stream()
                    .map(MortgageFunded::getAmountFunded)
                    .reduce(0, Integer::sum);

            sb.append(funderAllocation.funder()).append("    Total: ")
                    .append(NumberFormat.getNumberInstance(Locale.UK).format(sum))
                    .append(System.lineSeparator());

            for (int j = 0; j < funderAllocation.mortgages().size(); j++) {
                MortgageFunded mf = funderAllocation.mortgages().get(j);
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
