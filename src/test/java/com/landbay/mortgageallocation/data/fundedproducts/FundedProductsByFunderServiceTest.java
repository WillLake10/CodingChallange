package com.landbay.mortgageallocation.data.fundedproducts;

import com.landbay.mortgageallocation.CommandLineOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * The FundedProductsByFunderServiceTest class runs the following tests
 *
 * @author Will Lake
 * @test Funded products data can be loaded into the list from a csv
 * @test The correct funded products data is loaded from the csv
 * @test The correct funders are provided for a product that all fund
 * @test The correct funders are provided for a product that few fund
 */
@ExtendWith(MockitoExtension.class)
public class FundedProductsByFunderServiceTest {

    @Mock
    CommandLineOptions commandLineOptions;

    @InjectMocks
    FundedProductsByFunderServiceImpl fundedProductsByFunderService;

    private List<FundedProductsByFunder> fundedProductsByFunders;

    /**
     * Code run before each test to mock a response when requesting the arguments and populate the mortgages list
     */
    @BeforeEach
    public void setUp() {
        when(commandLineOptions.getPathToFundedProductByFunder())
                .thenReturn("src/main/resources/funded_products_by_funder.csv");
        fundedProductsByFunderService.init();
    }

    /**
     * Test to check that data has been laded from the csv, no data has been duplicated and that the correct number of
     * products have been loaded
     */
    @Test
    public void canLoadMortgagesCsv() {
        List<FundedProductsByFunder> fundedProductsByFunders = fundedProductsByFunderService.getAlFundedProductsByFunder();
        assertThat(fundedProductsByFunders)
                .isNotEmpty()
                .doesNotHaveDuplicates()
                .hasSize(14);
    }

    /**
     * Test to check that the product added contains the correct data
     */
    @Test
    public void canLoadCorrectDataFromProductsCsv() {
        List<FundedProductsByFunder> fundedProductsByFunders = fundedProductsByFunderService.getAlFundedProductsByFunder();
        assertThat(fundedProductsByFunders).contains(new FundedProductsByFunder("Eagle", "P1"));
    }

    /**
     * Test to make sure that all the funders for a product are returned
     */
    @Test
    public void canGetFundersForAProductAllFundersFund() {
        List<FundedProductsByFunder> funders = fundedProductsByFunderService.getFundersForProduct("P1");
        assertThat(funders).containsOnly(
                new FundedProductsByFunder("Eagle", "P1"),
                new FundedProductsByFunder("Vulture", "P1"),
                new FundedProductsByFunder("Seagull", "P1"),
                new FundedProductsByFunder("Finch", "P1")
        );
    }

    /**
     * Test to make sure that all the funders for a product are returned
     */
    @Test
    public void canGetFundersForAProductFewFundersFund() {
        List<FundedProductsByFunder> funders = fundedProductsByFunderService.getFundersForProduct("P5");
        assertThat(funders).containsOnly(
                new FundedProductsByFunder("Eagle", "P5"),
                new FundedProductsByFunder("Finch", "P5")
        );
    }

    /**
     * Test to get a list of funders available
     */
    @Test
    public void canGetFundersAvailable() {
        List<String> funders = fundedProductsByFunderService.getAllFunders();
        assertThat(funders).containsOnly("Eagle", "Finch", "Vulture", "Seagull");
    }

}
