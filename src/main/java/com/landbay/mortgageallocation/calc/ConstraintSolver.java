package com.landbay.mortgageallocation.calc;

import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunder;
import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunderService;
import com.landbay.mortgageallocation.data.mortgages.Mortgage;
import com.landbay.mortgageallocation.data.mortgages.MortgagesToBeFundedService;
import jakarta.annotation.PostConstruct;
import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solution;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.variables.IntVar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class ConstraintSolver {

    private static final Logger log = LoggerFactory.getLogger(ConstraintSolver.class);

    @Autowired
    private MortgagesToBeFundedService mortgagesToBeFundedService;

    @Autowired
    private FundedProductsByFunderService fundedProductsByFunderService;

    private List<Mortgage> allMortgage;
    private List<String> uniqueFunders;

    @PostConstruct
    public void init() {
        this.allMortgage = mortgagesToBeFundedService.getAllMortgage();
        this.uniqueFunders = fundedProductsByFunderService.getUnequeFunders();
    }

    public AllocationSolution findSolution() {
        Model model = new Model("Mortgage allocation problem");
        int maxMortgage = Collections.max(allMortgage.stream().map(Mortgage::getAmount).toList());
        IntVar[][] fundingForMortgage = model.intVarMatrix("vars", allMortgage.size(), uniqueFunders.size(), 0, maxMortgage);
        IntVar[] totals = model.intVarArray("totals", uniqueFunders.size(), 0, allMortgage.stream().map(Mortgage::getAmount).reduce(0, Integer::sum));

        addConstraints(model, fundingForMortgage, totals);

        return solver(model, fundingForMortgage);
    }

    private void addConstraints(Model model, IntVar[][] fundingForMortgage, IntVar[] totals) {
        log.info("Adding constraints to verify all mortgages are fully funded");
        addMortgageMustBeFullyFundedConstraint(model, fundingForMortgage);
        addTotalCalculationConstraint(model, fundingForMortgage, totals);
        addMinMaxConstraint(model, totals);
    }

    private void addMortgageMustBeFullyFundedConstraint(Model model, IntVar[][] fundingForMortgage) {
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
    }

    private void addTotalCalculationConstraint(Model model, IntVar[][] fundingForMortgage, IntVar[] totals){
        for (int j = 0; j < uniqueFunders.size(); j++) {
            IntVar[] temp = model.intVarArray(allMortgage.size(), 0, Collections.max(allMortgage.stream().map(Mortgage::getAmount).toList()));
            for (int i = 0; i < allMortgage.size(); i++) model.arithm(temp[i], "=", fundingForMortgage[i][j]).post();
            model.sum(temp, "=", totals[j]).post();
        }
    }

    private void addMinMaxConstraint(Model model, IntVar[] totals){
        IntVar min = model.intVar("min", 0, allMortgage.stream().map(Mortgage::getAmount).reduce(0, Integer::sum));
        IntVar max = model.intVar("max", 0, allMortgage.stream().map(Mortgage::getAmount).reduce(0, Integer::sum));
        IntVar dif = model.intVar("dif", 0, allMortgage.stream().map(Mortgage::getAmount).reduce(0, Integer::sum));
        model.min(min, totals).post();
        model.max(max, totals).post();
        model.arithm(dif, "=", max, "-", min).post();
        model.arithm(dif, "=", 1).post();
    }

    private AllocationSolution solver(Model model, IntVar[][] fundingForMortgage) {
        Solver solver = model.getSolver();
        Solution solution = solver.findSolution();

        if (solution != null) {
            return new AllocationSolution(solution, allMortgage, uniqueFunders, fundingForMortgage);
        }
        return null;
    }
}
