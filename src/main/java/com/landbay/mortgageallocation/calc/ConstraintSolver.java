package com.landbay.mortgageallocation.calc;

/**
 * Interface class to the Constraint solver
 * @author William Lake
 */
public interface ConstraintSolver {

    /**
     * Find a solution to the mortgage allocation problem via a constraint solver
     * @return An AllocationSolution containing data on how to assign the mortgages fairly
     */
    AllocationSolution findSolutionForDifSize(int differenceBetweenHighAndLow);

    AllocationSolution findSolutionForAnyDif();
}
