package com.landbay.mortgageallocation.calc;

import com.landbay.mortgageallocation.data.mortgages.Mortgage;
import org.chocosolver.solver.Solution;
import org.chocosolver.solver.variables.IntVar;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Represents a possible solution to the allocation of mortgages from diffrent funders
 *
 * @author Will Lake
 */
public class AllocationSolution {

    private final List<FunderAllocation> funderAllocations;

    /**
     * A constructor that converts a provided Choco Solver solution into an AllocationSolution
     *
     * @param solution           A Choco Solver solution
     * @param allMortgage        List of the mortgages that have been assigned funding
     * @param uniqueFunders      List of the individual funders
     * @param fundingForMortgage A 2d array of how much is funded by which funder
     */
    public AllocationSolution(Solution solution, List<Mortgage> allMortgage, List<String> uniqueFunders, IntVar[][] fundingForMortgage) {

        this.funderAllocations = new ArrayList<>();
        for (int i = 0; i < uniqueFunders.size(); i++) {
            List<PartialFundingOfMortgage> partialFundingOfMortgage = new ArrayList<>();
            for (int j = 0; j < allMortgage.size(); j++) {
                if (solution.getIntVal(fundingForMortgage[j][i]) != 0) {
                    partialFundingOfMortgage.add(new PartialFundingOfMortgage(allMortgage.get(j), fundingForMortgage[j][i].getValue()));
                }
            }
            this.funderAllocations.add(new FunderAllocation(partialFundingOfMortgage, uniqueFunders.get(i)));
        }
    }

    /**
     * Get all the funders and what they have been allocated
     *
     * @return An immutable list of funder allocations
     */
    public List<FunderAllocation> getFunderAllocations() {
        return Collections.unmodifiableList(funderAllocations);
    }

    @Override
    public String toString() {
        return "AllocationSolution{" +
                "funderAllocations=" + funderAllocations +
                '}';
    }

    /**
     * A pretty print version of the toString method to display the AllocationSolution in an easy-to-read format
     *
     * @return String of the AllocationSolution
     */
    public String toPPString() {
        StringBuilder sb = new StringBuilder();
        sb.append(System.lineSeparator()).append("Allocation:").append(System.lineSeparator());
        for (FunderAllocation funderAllocation : this.funderAllocations) {
            int sum = funderAllocation.mortgages().stream()
                    .map(PartialFundingOfMortgage::amountFunded)
                    .reduce(0, Integer::sum);

            sb.append(funderAllocation.funder()).append("    Total: ")
                    .append(NumberFormat.getNumberInstance(Locale.UK).format(sum))
                    .append(System.lineSeparator());

            for (int j = 0; j < funderAllocation.mortgages().size(); j++) {
                PartialFundingOfMortgage mf = funderAllocation.mortgages().get(j);
                sb.append("  - Borrower: ")
                        .append(mf.mortgage().getBorrower()).append(", Product: ")
                        .append(mf.mortgage().getProduct()).append(", Amount Requested: ")
                        .append(mf.mortgage().getAmount()).append(", Amount Provided: ")
                        .append(mf.amountFunded()).append(System.lineSeparator());

            }
        }
        return sb.toString();
    }
}
