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

@ExtendWith(MockitoExtension.class)
public class ConstraintSolverTest {

    @Mock
    MortgagesToBeFundedService mortgagesToBeFundedService;

    @Mock
    FundedProductsByFunderService fundedProductsByFunderService;

    @InjectMocks
    ConstraintSolverImpl constraintSolver;

    public void mockMortgage(List<Mortgage> mortgages) {
        when(mortgagesToBeFundedService.getAllMortgage()).thenReturn(mortgages);
    }

    public void mockUniqueFunder(List<String> uniqueFunder) {
        when(fundedProductsByFunderService.getUniqueFunders()).thenReturn(uniqueFunder);
    }

    public void mockFunderForProduct(String product, List<FundedProductsByFunder> fundedProductsByFunders) {
        when(fundedProductsByFunderService.getFundersForProduct(product)).thenReturn(fundedProductsByFunders);
    }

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

        MortgageFunded mortgageFunded = funderAllocation.mortgages().get(0);
        assertThat(mortgageFunded.getAmountFunded()).isEqualTo(500);
    }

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

        MortgageFunded mortgageFunded1 = funderAllocation.mortgages().stream()
                .filter(mf -> mf.getBorrower().equals("Borrow1"))
                .toList().get(0);
        assertThat(mortgageFunded1.getAmountFunded()).isEqualTo(500);

        MortgageFunded mortgageFunded2 = funderAllocation.mortgages().stream()
                .filter(mf -> mf.getBorrower().equals("Borrow2"))
                .toList().get(0);
        assertThat(mortgageFunded2.getAmountFunded()).isEqualTo(1000);
    }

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

        MortgageFunded mortgageFunded = funderAllocation.mortgages().get(0);
        assertThat(mortgageFunded.getAmountFunded()).isEqualTo(250);

        FunderAllocation funderAllocation2 = allocationSolution.getFunderAllocations().stream().filter(fa -> fa.funder().equals("Funder2")).toList().get(0);
        assertThat(funderAllocation2.mortgages()).isNotEmpty().hasSize(1);

        MortgageFunded mortgageFunded2 = funderAllocation2.mortgages().get(0);
        assertThat(mortgageFunded2.getAmountFunded()).isEqualTo(250);
    }

    @Test
    public void mortgageNotAssignedToInvalidFunder(){
        mockMortgage(List.of(new Mortgage("Borrow1", "P1", 500)));
        mockUniqueFunder(List.of("Funder1", "Funder2"));
        mockFunderForProduct("P1", List.of(
                new FundedProductsByFunder("Funder1", "P1")
        ));

        AllocationSolution allocationSolution = constraintSolver.findSolutionForDifSize(500);
        assertThat(allocationSolution.getFunderAllocations()).isNotEmpty().hasSize(2);

        FunderAllocation funderAllocation = allocationSolution.getFunderAllocations().stream().filter(fa -> fa.funder().equals("Funder1")).toList().get(0);
        assertThat(funderAllocation.mortgages()).isNotEmpty().hasSize(1);

        MortgageFunded mortgageFunded = funderAllocation.mortgages().get(0);
        assertThat(mortgageFunded.getAmountFunded()).isEqualTo(500);

        FunderAllocation funderAllocation2 = allocationSolution.getFunderAllocations().stream().filter(fa -> fa.funder().equals("Funder2")).toList().get(0);
        assertThat(funderAllocation2.mortgages()).isEmpty();


    }
}
