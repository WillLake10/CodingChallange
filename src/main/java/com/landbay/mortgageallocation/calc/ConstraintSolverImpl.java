package com.landbay.mortgageallocation.calc;

import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunder;
import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunderService;
import com.landbay.mortgageallocation.data.mortgages.Mortgage;
import com.landbay.mortgageallocation.data.mortgages.MortgagesToBeFundedService;
import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solution;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.variables.IntVar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * A constraint solver to provide a solution to the mortgage allocation problem
 *
 * @author William Lake
 */
@Component
public class ConstraintSolverImpl implements ConstraintSolver {

    private static final Logger log = LoggerFactory.getLogger(ConstraintSolverImpl.class);

    @Autowired
    private MortgagesToBeFundedService mortgagesService;

    @Autowired
    private FundedProductsByFunderService funderService;

    /**
     * A method that runs the constraint solver to provide a solution to the mortgage allocation problem with an unknown difference size
     *
     * @return An AllocationSolution containing data on how to assign the mortgages fairly
     */
    @Override
    public AllocationSolution findSolutionForAnyDif() {
        AllocationSolution allocationSolution;
        for (int i = 0; i <= mortgagesService.getAllMortgage().stream().mapToInt(Mortgage::getAmount).sum(); i++) {
            allocationSolution = findSolutionForDifSize(i);
            if (allocationSolution != null) {
                return allocationSolution;
            }
        }
        return null;
    }

    /**
     * A method that runs the constraint solver to provide a solution to the mortgage allocation problem with a known difference size
     *
     * @return An AllocationSolution containing data on how to assign the mortgages fairly
     */
    public AllocationSolution findSolutionForDifSize(int differenceBetweenHighAndLow) {
        log.info("*************");
        log.info("Finding solution for a difrence of {} between max funder and min funder", differenceBetweenHighAndLow);
        log.info("Mortgages to Allocate: {}", mortgagesService.getAllMortgage());
        log.info("Funders available: {}", funderService.getUniqueFunders());
        Model model = new Model("Mortgage allocation problem");
        int maxMortgage = Collections.max(mortgagesService.getAllMortgage().stream().map(Mortgage::getAmount).toList());
        IntVar[][] fundingForMortgage = model.intVarMatrix("fundingForMortgage", mortgagesService.getAllMortgage().size(), funderService.getUniqueFunders().size(), 0, maxMortgage);
        IntVar[] totals = model.intVarArray("totals", funderService.getUniqueFunders().size(), 0, mortgagesService.getAllMortgage().stream().map(Mortgage::getAmount).reduce(0, Integer::sum));

        addConstraints(model, fundingForMortgage, totals, differenceBetweenHighAndLow);
        log.info("All constraints: {}", model.getCachedConstants());
        return solve(model, fundingForMortgage);
    }

    /**
     * Apply the constraints of the problem to the Choco Solver model
     *
     * @param model              A Choco Solver model of a constraint problem
     * @param fundingForMortgage A 2d array of variables for who is providing funds for a mortgage
     * @param totals             A 1d array of how much each funder has funded
     */
    private void addConstraints(Model model, IntVar[][] fundingForMortgage, IntVar[] totals, int differenceBetweenHighAndLow) {
        addMortgageMustBeFullyFundedConstraint(model, fundingForMortgage);
        addTotalCalculationConstraint(model, fundingForMortgage, totals);
        addMinMaxConstraint(model, totals, differenceBetweenHighAndLow);
    }

    /**
     * Constraints to check that all mortgages are fully funded are added to the provided model
     *
     * @param model              A Choco Solver model of a constraint problem
     * @param fundingForMortgage A 2d array of variables for who is providing funds for a mortgage
     */
    private void addMortgageMustBeFullyFundedConstraint(Model model, IntVar[][] fundingForMortgage) {
        log.info("Adding constraints to verify all mortgages are fully funded");
        for (int i = 0; i < mortgagesService.getAllMortgage().size(); i++) {
            log.info("Constraint Added: sum of {} = {}", fundingForMortgage[i], mortgagesService.getAllMortgage().get(i).getAmount());
            model.sum(fundingForMortgage[i], "=", mortgagesService.getAllMortgage().get(i).getAmount()).post();
            for (int j = 0; j < funderService.getUniqueFunders().size(); j++) {
                if (!funderService.getFundersForProduct(mortgagesService.getAllMortgage().get(i).getProduct()).stream()
                        .map(FundedProductsByFunder::getFunder).toList().contains(funderService.getUniqueFunders().get(j))
                ) {
                    log.info("Constraint Added: {} = {}", fundingForMortgage[i][j], 0);
                    model.arithm(fundingForMortgage[i][j], "=", 0).post();
                }
            }
        }
    }

    /**
     * Constraints that calculate the total ammount each funder has funded are added to the provided model
     *
     * @param model              A Choco Solver model of a constraint problem
     * @param fundingForMortgage A 2d array of variables for who is providing funds for a mortgage
     * @param totals             A 1d array of how much each funder has funded
     */
    private void addTotalCalculationConstraint(Model model, IntVar[][] fundingForMortgage, IntVar[] totals) {
        log.info("Adding constraints to get the total funds allocated from funders");
        for (int j = 0; j < funderService.getUniqueFunders().size(); j++) {
            IntVar[] temp = model.intVarArray(
                    mortgagesService.getAllMortgage().size(),
                    0,
                    Collections.max(mortgagesService.getAllMortgage().stream().map(Mortgage::getAmount).toList())
            );

            for (int i = 0; i < mortgagesService.getAllMortgage().size(); i++)
                model.arithm(temp[i], "=", fundingForMortgage[i][j]).post();
            model.sum(temp, "=", totals[j]).post();
            log.info("Constraint Added: sum of ({}) = ({})", temp, totals[j]);
        }
    }

    /**
     * Constraints to make sure the total funded by different funders have a difference of no more than 1 to ensure fairness
     *
     * @param model  A Choco Solver model of a constraint problem
     * @param totals A 1d array of how much each funder has funded
     */
    private void addMinMaxConstraint(Model model, IntVar[] totals, int differenceBetweenHighAndLow) {
        log.info("Adding constraints to fund mortgages fairly from different funders");
        int maximumAmount = mortgagesService.getAllMortgage().stream().mapToInt(Mortgage::getAmount).sum();
        IntVar min = model.intVar("min", 0, maximumAmount);
        IntVar max = model.intVar("max", 0, maximumAmount);
        IntVar dif = model.intVar("dif", 0, maximumAmount);
        model.min(min, totals).post();
        model.max(max, totals).post();
        model.arithm(dif, "=", max, "-", min).post();
        model.arithm(dif, "=", differenceBetweenHighAndLow).post();
//        model.setObjective(Model.MINIMIZE, dif);
    }

    /**
     * Runs the choco solver on the provided model and stores the results in an object
     *
     * @param model              A Choco Solver model of a constraint problem
     * @param fundingForMortgage A 2d array of variables for who is providing funds for a mortgage
     * @return An AllocationSolution containing data on how to assign the mortgages fairly
     */
    private AllocationSolution solve(Model model, IntVar[][] fundingForMortgage) {
        Solver solver = model.getSolver();
        solver.limitSolution(100);
        solver.limitTime("2s");
        Solution solution = solver.findSolution();

        if (solution != null) {
            log.info("Solution Found");
            return new AllocationSolution(solution, mortgagesService.getAllMortgage(), funderService.getUniqueFunders(), fundingForMortgage);
        }
        log.info("No Solution Found");
        return null;
    }
}
