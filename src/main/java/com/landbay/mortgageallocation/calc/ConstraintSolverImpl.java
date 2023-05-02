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

/**
 * A constraint solver to provide a solution to the mortgage allocation problem
 * @author William Lake
 */
@Component
public class ConstraintSolverImpl implements ConstraintSolver {

    private static final Logger log = LoggerFactory.getLogger(ConstraintSolverImpl.class);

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

    /**
     * A method that runs the constraint solver to provide a solution to the mortgage allocation problem
     * @return An AllocationSolution containing data on how to assign the mortgages fairly
     */
    public AllocationSolution findSolution() {
        log.info("Mortgages to Allocate: {}", allMortgage);
        log.info("Funders available: {}", uniqueFunders);
        Model model = new Model("Mortgage allocation problem");
        int maxMortgage = Collections.max(allMortgage.stream().map(Mortgage::getAmount).toList());
        IntVar[][] fundingForMortgage = model.intVarMatrix("fundingForMortgage", allMortgage.size(), uniqueFunders.size(), 0, maxMortgage);
        IntVar[] totals = model.intVarArray("totals", uniqueFunders.size(), 0, allMortgage.stream().map(Mortgage::getAmount).reduce(0, Integer::sum));

        addConstraints(model, fundingForMortgage, totals);
        log.info("All constraints: {}", model.getCachedConstants());
        return solver(model, fundingForMortgage);
    }

    /**
     * Apply the constraints of the problem to the Choco Solver model
     * @param model A Choco Solver model of a constraint problem
     * @param fundingForMortgage A 2d array of variables for who is providing funds for a mortgage
     * @param totals A 1d array of how much each funder has funded
     */
    private void addConstraints(Model model, IntVar[][] fundingForMortgage, IntVar[] totals) {
        addMortgageMustBeFullyFundedConstraint(model, fundingForMortgage);
//        addTotalCalculationConstraint(model, fundingForMortgage, totals);
//        addMinMaxConstraint(model, totals);
    }

    /**
     * Constraints to check that all mortgages are fully funded are added to the provided model
     * @param model A Choco Solver model of a constraint problem
     * @param fundingForMortgage A 2d array of variables for who is providing funds for a mortgage
     */
    private void addMortgageMustBeFullyFundedConstraint(Model model, IntVar[][] fundingForMortgage) {
        log.info("Adding constraints to verify all mortgages are fully funded");
        for (int i = 0; i < allMortgage.size(); i++) {
            log.info("Constraint Added: sum of {} = {}", fundingForMortgage[i], allMortgage.get(i).getAmount());
            model.sum(fundingForMortgage[i], "=", allMortgage.get(i).getAmount()).post();
            for (int j = 0; j < uniqueFunders.size(); j++) {
                if (!fundedProductsByFunderService
                        .getFundersForProduct(allMortgage.get(i).getProduct())
                        .stream()
                        .map(FundedProductsByFunder::getFunder)
                        .toList()
                        .contains(uniqueFunders.get(j))
                ) {
                    log.info("Constraint Added: {} = {}", fundingForMortgage[i][j], 0);

                    model.arithm(fundingForMortgage[i][j], "=", 0).post();
                }
            }
        }
    }

    /**
     * Constraints that calculate the total ammount each funder has funded are added to the provided model
     * @param model A Choco Solver model of a constraint problem
     * @param fundingForMortgage A 2d array of variables for who is providing funds for a mortgage
     * @param totals A 1d array of how much each funder has funded
     */
    private void addTotalCalculationConstraint(Model model, IntVar[][] fundingForMortgage, IntVar[] totals){
        log.info("Adding constraints to get the total funds allocated from funders");
        for (int j = 0; j < uniqueFunders.size(); j++) {
            IntVar[] temp = model.intVarArray(allMortgage.size(), 0, Collections.max(allMortgage.stream().map(Mortgage::getAmount).toList()));
            for (int i = 0; i < allMortgage.size(); i++) model.arithm(temp[i], "=", fundingForMortgage[i][j]).post();
            model.sum(temp, "=", totals[j]).post();
        }
    }

    /**
     * Constraints to make sure the total funded by different funders have a difference of no more than 1 to ensure fairness
     * @param model A Choco Solver model of a constraint problem
     * @param totals A 1d array of how much each funder has funded
     */
    private void addMinMaxConstraint(Model model, IntVar[] totals){
        log.info("Adding constraints to fund mortgages fairly from different funders");
        IntVar min = model.intVar("min", 0, allMortgage.stream().map(Mortgage::getAmount).reduce(0, Integer::sum));
        IntVar max = model.intVar("max", 0, allMortgage.stream().map(Mortgage::getAmount).reduce(0, Integer::sum));
        IntVar dif = model.intVar("dif", 0, allMortgage.stream().map(Mortgage::getAmount).reduce(0, Integer::sum));
        model.min(min, totals).post();
        model.max(max, totals).post();
        model.arithm(dif, "=", max, "-", min).post();
        model.arithm(dif, "=", 1).post();
    }

    /**
     * Runs the choco solver on the provided model and stores the results in an object
     * @param model A Choco Solver model of a constraint problem
     * @param fundingForMortgage A 2d array of variables for who is providing funds for a mortgage
     * @return An AllocationSolution containing data on how to assign the mortgages fairly
     */
    private AllocationSolution solver(Model model, IntVar[][] fundingForMortgage) {
        Solver solver = model.getSolver();
        Solution solution = solver.findSolution();

        if (solution != null) {
            log.info("Solution Found");
            return new AllocationSolution(solution, allMortgage, uniqueFunders, fundingForMortgage);
        }
        log.info("No Solution Found");
        return null;
    }
}
