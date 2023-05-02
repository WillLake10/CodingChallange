package com.landbay.mortgageallocation;

import com.landbay.mortgageallocation.calc.AllocationSolution;
import com.landbay.mortgageallocation.calc.ConstraintSolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * An application that runs on the command line to allocate mortgages to different funders fairly
 *
 * @author Will Lake
 */
@SpringBootApplication
public class MortgageAllocationApplication implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(MortgageAllocationApplication.class);

    @Autowired
    private ConstraintSolver constraintSolver;

    public static void main(String[] args) {
        SpringApplication.run(MortgageAllocationApplication.class, args);
    }

    @Override
    public void run(String... args) {
        AllocationSolution allocationSolution = constraintSolver.findSolutionForAnyDif();
        log.info(allocationSolution.toString());
        log.info(allocationSolution.toPPString());
    }
}
