package com.landbay.mortgageallocation.data.mortgages;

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
 * The MortgagesToBeFundedServiceTest class runs the following tests
 *
 * @author Will Lake
 * @test Mortgage data can be loaded into the list from a csv
 * @test The correct mortgage data is loaded from the csv
 */
@ExtendWith(MockitoExtension.class)
public class MortgagesToBeFundedServiceTest {

    @Mock
    CommandLineOptions commandLineOptions;

    @InjectMocks
    MortgagesToBeFundedServiceImpl mortgagesToBeFundedService;

    private List<Mortgage> mortgages;

    /**
     * Code run before each test to mock a response when requesting the arguments and populate the mortgages list
     */
    @BeforeEach
    void setUp(){
        when(commandLineOptions.getPathToMortgagesToBeFunded())
                .thenReturn("src/main/resources/mortgages_to_be_funded.csv");
        mortgagesToBeFundedService.init();
    }

    /**
     * Test to check that data has been laded from the csv, no data has been duplicated and that the correct number of
     * products have been loaded
     */
    @Test
    public void canLoadMortgagesCsv(){
        mortgages = mortgagesToBeFundedService.getAllMortgage();
        assertThat(mortgages)
                .isNotEmpty()
                .doesNotHaveDuplicates()
                .hasSize(13);
    }

    /**
     * Test to check that the product added contains the correct data
     */
    @Test
    public void canLoadCorrectDataFromProductsCsv() {
        mortgages = mortgagesToBeFundedService.getAllMortgage();
        assertThat(mortgages).contains(new Mortgage("Asterix", "P1", 42000));
    }

    /**
     * Test to check correct mortgages for a product are provided
     */
    @Test
    public void canGetMortgagesForProduct(){
        mortgages = mortgagesToBeFundedService.getMortgagesForProduct("P3");
        assertThat(mortgages).containsOnly(
                new Mortgage("Obelix", "P3", 50000),
                new Mortgage("Ielosubmarine", "P3", 50000),
                new Mortgage("Antivirus", "P3", 17412)
                );

    }
}
