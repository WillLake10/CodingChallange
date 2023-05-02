package com.landbay.mortgageallocation.calc;

import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunder;
import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunderService;
import com.landbay.mortgageallocation.data.mortgages.Mortgage;
import com.landbay.mortgageallocation.data.mortgages.MortgagesToBeFundedService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * The ConstraintSolverTest class runs the following tests
 *
 * @author William Lake
 * @test A Mortgage can be allocated to a funder
 * @test 2 different mortgages can be allocated to a single funder
 * @test A mortgages can be allocated fairly to 2 different funders
 * @test A funder will not be allocated a mortgage product they don't fund
 * @test Returns null if no solution
 */
@ExtendWith(MockitoExtension.class)
public class ConstraintSolverTest {

    @Mock
    MortgagesToBeFundedService mortgagesToBeFundedService;

    @Mock
    FundedProductsByFunderService fundedProductsByFunderService;

    @InjectMocks
    ChocoConstraintSolver constraintSolver;

    /**
     * Mock of the getAllMortgage method in mortgagesToBeFundedService
     *
     * @param mortgages a List of Mortgages to be mocked
     */
    public void mockMortgage(List<Mortgage> mortgages) {
        when(mortgagesToBeFundedService.getAllMortgage()).thenReturn(mortgages);
    }


    /**
     * Mock of the getAllFunders method in fundedProductsByFunderService
     *
     * @param uniqueFunder A List of unique funders
     */
    public void mockUniqueFunder(List<String> uniqueFunder) {
        when(fundedProductsByFunderService.getAllFunders()).thenReturn(uniqueFunder);
    }


    /**
     * Mock of the getFundersForProduct method in fundedProductsByFunderService
     *
     * @param product                 The product that mortgages are wanted for
     * @param fundedProductsByFunders A List of funders
     */
    public void mockFunderForProduct(String product, List<FundedProductsByFunder> fundedProductsByFunders) {
        when(fundedProductsByFunderService.getFundersForProduct(product)).thenReturn(fundedProductsByFunders);
    }

    /**
     * Test to make sure that a mortgage is correctly assigned to a funder
     */
    @Test
    public void canAssignFundingFromOneFunderToOneMortgage() {
        mockMortgage(List.of(new Mortgage("Borrow1", "P1", 500)));
        mockUniqueFunder(List.of("Funder1"));
        mockFunderForProduct("P1", List.of(new FundedProductsByFunder("Funder1", "P1")));
        AllocationSolution allocationSolution = constraintSolver.findSolutionForDifSize(0);
        assertThat(allocationSolution.getFunderAllocations()).isNotEmpty().hasSize(1);

        FunderAllocation funderAllocation = allocationSolution.getFunderAllocations().get(0);
        assertThat(funderAllocation.funder()).isEqualTo("Funder1");
        assertThat(funderAllocation.mortgages()).isNotEmpty().hasSize(1);

        PartialFundingOfMortgage partialFundingOfMortgage = funderAllocation.mortgages().get(0);
        assertThat(partialFundingOfMortgage.amountFunded()).isEqualTo(500);
    }

    /**
     * Test to make sure that 2 mortgages are correctly assigned to a single funder
     */
    @Test
    public void canAssignFundingFromOneFunderForTwoMortgages() {
        mockMortgage(List.of(
                new Mortgage("Borrow1", "P1", 500),
                new Mortgage("Borrow2", "P1", 1000)
        ));
        mockUniqueFunder(List.of("Funder1"));
        mockFunderForProduct("P1", List.of(new FundedProductsByFunder("Funder1", "P1")));

        AllocationSolution allocationSolution = constraintSolver.findSolutionForDifSize(0);
        assertThat(allocationSolution.getFunderAllocations()).isNotEmpty().hasSize(1);

        FunderAllocation funderAllocation = allocationSolution.getFunderAllocations().get(0);
        assertThat(funderAllocation.funder()).isEqualTo("Funder1");
        assertThat(funderAllocation.mortgages()).isNotEmpty().hasSize(2);

        PartialFundingOfMortgage partialFundingOfMortgage1 = funderAllocation.mortgages().stream()
                .filter(mf -> mf.mortgage().getBorrower().equals("Borrow1"))
                .toList().get(0);
        assertThat(partialFundingOfMortgage1.amountFunded()).isEqualTo(500);

        PartialFundingOfMortgage partialFundingOfMortgage2 = funderAllocation.mortgages().stream()
                .filter(mf -> mf.mortgage().getBorrower().equals("Borrow2"))
                .toList().get(0);
        assertThat(partialFundingOfMortgage2.amountFunded()).isEqualTo(1000);
    }

    /**
     * Test to make sure that a mortgages is fairly assigned to 2 different funders
     */
    @Test
    public void canAssignFundingFromTwoFundersForOneMortgage() {
        mockMortgage(List.of(new Mortgage("Borrow1", "P1", 500)));
        mockUniqueFunder(List.of("Funder1", "Funder2"));
        mockFunderForProduct("P1", List.of(
                new FundedProductsByFunder("Funder1", "P1"),
                new FundedProductsByFunder("Funder2", "P1")
        ));

        AllocationSolution allocationSolution = constraintSolver.findSolutionForDifSize(0);
        assertThat(allocationSolution.getFunderAllocations()).isNotEmpty().hasSize(2);

        FunderAllocation funderAllocation = allocationSolution.getFunderAllocations().stream().filter(fa -> fa.funder().equals("Funder1")).toList().get(0);
        assertThat(funderAllocation.mortgages()).isNotEmpty().hasSize(1);

        PartialFundingOfMortgage partialFundingOfMortgage = funderAllocation.mortgages().get(0);
        assertThat(partialFundingOfMortgage.amountFunded()).isEqualTo(250);

        FunderAllocation funderAllocation2 = allocationSolution.getFunderAllocations().stream().filter(fa -> fa.funder().equals("Funder2")).toList().get(0);
        assertThat(funderAllocation2.mortgages()).isNotEmpty().hasSize(1);

        PartialFundingOfMortgage partialFundingOfMortgage2 = funderAllocation2.mortgages().get(0);
        assertThat(partialFundingOfMortgage2.amountFunded()).isEqualTo(250);
    }

    /**
     * Test to make sure that a mortgages is not assigned to an invalid funder
     */
    @Test
    public void mortgageNotAssignedToInvalidFunder() {
        mockMortgage(List.of(new Mortgage("Borrow1", "P1", 500)));
        mockUniqueFunder(List.of("Funder1", "Funder2"));
        mockFunderForProduct("P1", List.of(
                new FundedProductsByFunder("Funder1", "P1")
        ));

        AllocationSolution allocationSolution = constraintSolver.findSolutionForDifSize(500);
        assertThat(allocationSolution.getFunderAllocations()).isNotEmpty().hasSize(2);

        FunderAllocation funderAllocation = allocationSolution.getFunderAllocations().stream().filter(fa -> fa.funder().equals("Funder1")).toList().get(0);
        assertThat(funderAllocation.mortgages()).isNotEmpty().hasSize(1);

        PartialFundingOfMortgage partialFundingOfMortgage = funderAllocation.mortgages().get(0);
        assertThat(partialFundingOfMortgage.amountFunded()).isEqualTo(500);

        FunderAllocation funderAllocation2 = allocationSolution.getFunderAllocations().stream().filter(fa -> fa.funder().equals("Funder2")).toList().get(0);
        assertThat(funderAllocation2.mortgages()).isEmpty();
    }

    /**
     * Test to make sure if no solution code returns null
     */
    @Test
    public void returnsNullOnNoSolution() {
        mockMortgage(List.of(new Mortgage("Borrow1", "P1", 500)));
        mockUniqueFunder(List.of("Funder2"));
        mockFunderForProduct("P1",List.of());

        AllocationSolution allocationSolution = constraintSolver.findSolutionForDifSize(0);
        assertThat(allocationSolution).isNull();
    }
}
