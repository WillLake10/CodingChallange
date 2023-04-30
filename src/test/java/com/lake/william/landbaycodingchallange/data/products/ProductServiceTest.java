package com.lake.william.landbaycodingchallange.data.products;

import com.lake.william.landbaycodingchallange.CommandLineOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * The ProductServiceTest class runs the following tests
 *
 * @author Will Lake
 * @test Data can be loaded into the list from a csv
 * @test The correct data is loaded from the csv
 */
@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    CommandLineOptions commandLineOptions;

    @InjectMocks
    ProductServiceImpl productService;

    private List<Product> products;

    @BeforeEach
    void setUp() {
        when(commandLineOptions.getPathToProducts()).thenReturn("src/main/resources/products.csv");
        products = productService.getAllProducts();
    }

    /**
     * Test to check that data has been laded from the csv, no data has been duplicated and that the correct number of
     * products have been loaded
     */
    @Test
    public void canLoadProductsCsv() {
        assertThat(products)
                .isNotEmpty()
                .doesNotHaveDuplicates()
                .hasSize(6);
    }

    /**
     * Test to chack that the product added contains the correct data
     */
    @Test
    public void canLoadCorrectDataFromProductsCsv() {
        Product product = products.stream()
                .filter(p -> Objects.equals(p.getProductId(), "P1"))
                .findAny().orElse(new Product());
        assertThat(product.getRate()).isEqualTo("2.50%");
        assertThat(product.getName()).isEqualTo("Fixed rate 5 years");
    }

}
