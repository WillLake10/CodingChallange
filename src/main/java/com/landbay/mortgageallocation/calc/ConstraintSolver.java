package com.landbay.mortgageallocation.calc;

import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunder;
import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunderService;
import com.landbay.mortgageallocation.data.mortgages.Mortgage;
import com.landbay.mortgageallocation.data.mortgages.MortgagesToBeFundedService;
import com.landbay.mortgageallocation.data.products.ProductService;
import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solution;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.search.strategy.Search;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.IntVar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ConstraintSolver {

    private static final Logger log = LoggerFactory.getLogger(ConstraintSolver.class);

    @Autowired
    private ProductService productsService;

    @Autowired
    private MortgagesToBeFundedService mortgagesToBeFundedService;

    @Autowired
    private FundedProductsByFunderService fundedProductsByFunderService;

    public void solve() {
        List<Mortgage> allMortgage = mortgagesToBeFundedService.getAllMortgage();
        List<String> uniqueFunders = fundedProductsByFunderService.getUnequeFunders();
        Model model = new Model("Mortgage allocation problem");
        IntVar[][] vars = model.intVarMatrix(
                "vars",
                allMortgage.size(),
                uniqueFunders.size(),
                0,
                Collections.max(allMortgage.stream().map(Mortgage::getAmount).toList())
        );
        for (int i = 0; i < allMortgage.size(); i++) {
            model.sum(vars[i], "=", allMortgage.get(i).getAmount()).post();
            for (int j = 0; j < uniqueFunders.size(); j++) {
                if (!fundedProductsByFunderService
                        .getFundersForProduct(allMortgage.get(i).getProduct())
                        .stream()
                        .map(FundedProductsByFunder::getFunder)
                        .toList()
                        .contains(uniqueFunders.get(j))
                ) {
                    model.arithm(vars[i][j], "=", 0).post();
                }
            }
        }

//        for (int i = 0; i < uniqueFunders.size(); i++) {
//            model.setObjective(Model.MAXIMIZE, vars[][i]);
//        }

        Solver solver = model.getSolver();
        solver.showStatistics();
        Solution solution = solver.findSolution();
        if (solution != null) {
            StringBuilder sb = new StringBuilder();
            sb.append("Allocation:").append(System.lineSeparator());
            for (int i = 0; i < uniqueFunders.size(); i++) {
                sb.append(uniqueFunders.get(i)).append(System.lineSeparator());
                for (int j = 0; j < allMortgage.size(); j++) {
                    if(solution.getIntVal(vars[j][i]) != 0){
                        sb.append("  - Borrower: ")
                                .append(allMortgage.get(j).getBorrower()).append(", Product: ")
                                .append(allMortgage.get(j).getProduct()).append(", Amount Requested: ")
                                .append(allMortgage.get(j).getAmount()).append(", Amount Provided: ")
                                .append(vars[j][i].getValue())
                                .append(System.lineSeparator());
                    }
                }
            }
            log.info(solution.toString());
            log.info(sb.toString());
        }
    }
}
