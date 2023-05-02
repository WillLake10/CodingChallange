package com.landbay.mortgageallocation.calc;

import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunder;
import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunderService;
import com.landbay.mortgageallocation.data.mortgages.Mortgage;
import com.landbay.mortgageallocation.data.mortgages.MortgagesToBeFundedService;
import com.landbay.mortgageallocation.data.products.ProductService;
import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solution;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.variables.IntVar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.NumberFormat;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Component
public class ConstraintSolver {

    private static final Logger log = LoggerFactory.getLogger(ConstraintSolver.class);

    @Autowired
    private MortgagesToBeFundedService mortgagesToBeFundedService;

    @Autowired
    private FundedProductsByFunderService fundedProductsByFunderService;

    public AllocationSolution solve() {
        List<Mortgage> allMortgage = mortgagesToBeFundedService.getAllMortgage();
        List<String> uniqueFunders = fundedProductsByFunderService.getUnequeFunders();
        Model model = new Model("Mortgage allocation problem");
        IntVar[][] fundingForMortgage = model.intVarMatrix(
                "vars",
                allMortgage.size(),
                uniqueFunders.size(),
                0,
                Collections.max(allMortgage.stream().map(Mortgage::getAmount).toList())
        );


        for (int i = 0; i < allMortgage.size(); i++) {
            model.sum(fundingForMortgage[i], "=", allMortgage.get(i).getAmount()).post();
            for (int j = 0; j < uniqueFunders.size(); j++) {
                if (!fundedProductsByFunderService
                        .getFundersForProduct(allMortgage.get(i).getProduct())
                        .stream()
                        .map(FundedProductsByFunder::getFunder)
                        .toList()
                        .contains(uniqueFunders.get(j))
                ) {
                    model.arithm(fundingForMortgage[i][j], "=", 0).post();
                }
            }
        }

        // Sets the constraint for the totals variable to be equal to the sum of all mortgages funded by a funder
        IntVar[] totals = model.intVarArray("totals", uniqueFunders.size(), 0, allMortgage.stream().map(Mortgage::getAmount).reduce(0, Integer::sum));
        for (int j = 0; j < uniqueFunders.size(); j++) {
            IntVar[] temp = model.intVarArray(allMortgage.size(), 0, Collections.max(allMortgage.stream().map(Mortgage::getAmount).toList()));
            for (int i = 0; i < allMortgage.size(); i++) model.arithm(temp[i], "=", fundingForMortgage[i][j]).post();
            model.sum(temp, "=", totals[j]).post();
        }

        model.arithm(totals[0], ">", totals[2]).post();
        model.arithm(totals[1], "=", totals[3]).post();

        IntVar min = model.intVar("min", 0, allMortgage.stream().map(Mortgage::getAmount).reduce(0, Integer::sum));
        IntVar max = model.intVar("max", 0, allMortgage.stream().map(Mortgage::getAmount).reduce(0, Integer::sum));
        IntVar dif = model.intVar("dif", 0, allMortgage.stream().map(Mortgage::getAmount).reduce(0, Integer::sum));

        model.min(min, totals).post();
        model.max(max, totals).post();

        model.arithm(dif, "=", max, "-", min).post();
        model.arithm(dif, "=", 1).post();

        Solver solver = model.getSolver();
//        solver.showStatistics();
        Solution solution= solver.findSolution();
        if (solution != null) {
            StringBuilder sb = new StringBuilder();
            sb.append("Allocation:").append(System.lineSeparator());
            for (int i = 0; i < uniqueFunders.size(); i++) {
                int sum = 0;
                for (int j = 0; j < allMortgage.size(); j++) {
                    sum += fundingForMortgage[j][i].getValue();
                }
                sb.append(uniqueFunders.get(i)).append("    Total: ").append(NumberFormat.getNumberInstance(Locale.UK).format(sum)).append(" - ").append(totals[i].getValue()).append(System.lineSeparator());
                for (int j = 0; j < allMortgage.size(); j++) {
                    if (solution.getIntVal(fundingForMortgage[j][i]) != 0) {
                        sb.append("  - Borrower: ")
                                .append(allMortgage.get(j).getBorrower()).append(", Product: ")
                                .append(allMortgage.get(j).getProduct()).append(", Amount Requested: ")
                                .append(allMortgage.get(j).getAmount()).append(", Amount Provided: ")
                                .append(fundingForMortgage[j][i].getValue())
                                .append(System.lineSeparator());
                    }
                }
            }
            log.info(solution.toString());
            log.info(sb.toString());
            return new AllocationSolution(solution, allMortgage, uniqueFunders, fundingForMortgage);
        }
        return null;
    }
}
