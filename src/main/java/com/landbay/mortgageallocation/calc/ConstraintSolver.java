package com.landbay.mortgageallocation.calc;

/**
 * Interface class to the Constraint solver
 *
 * @author Will Lake
 */
public interface ConstraintSolver {

    /**
     * Find a solution to the mortgage allocation problem via a constraint solver when specifying a specific differenc between the amount funded by the largest and smallest funder
     *
     * @return An AllocationSolution containing data on how to assign the mortgages fairly
     */
    AllocationSolution findSolutionForDifSize(int differenceBetweenHighAndLow);

    /**
     * Find a solution to the mortgage allocation problem via a constraint solver when to diffrence between the larges funder and smallest is unknown
     *
     * @return An AllocationSolution containing data on how to assign the mortgages fairly
     */
    AllocationSolution findSolutionForAnyDif();
}
