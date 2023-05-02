package com.landbay.mortgageallocation.data.products;

import com.landbay.mortgageallocation.CommandLineOptions;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.when;

/**
 * The ProductServiceTest class runs the following tests
 *
 * @author Will Lake
 * @test Product data can be loaded into the list from a csv
 * @test The correct product data is loaded from the csv
 */
@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    CommandLineOptions commandLineOptions;

    @InjectMocks
    ProductServiceImpl productService;

    private List<Product> products;

    /**
     * Code run before each test to mock a response when requesting the arguments and populate the products list
     */
    @BeforeEach
    void setUp() {
        when(commandLineOptions.getPathToProducts()).thenReturn("src/main/resources/products.csv");
        productService.init();
        products = productService.getAllProducts();
    }

    /**
     * Test to check that data has been laded from the csv, no data has been duplicated and that the correct number of
     * products have been loaded
     */
    @Test
    public void canLoadProductsCsv() {
        Assertions.assertThat(products)
                .isNotEmpty()
                .doesNotHaveDuplicates()
                .hasSize(6);
    }

    /**
     * Test to check that the product added contains the correct data
     */
    @Test
    public void canLoadCorrectDataFromProductsCsv() {
        Assertions.assertThat(products).contains(new Product("P1", "2.50%", "Fixed rate 5 years"));
    }
}
