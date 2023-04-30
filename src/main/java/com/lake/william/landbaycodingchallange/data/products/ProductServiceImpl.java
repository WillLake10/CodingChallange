package com.lake.william.landbaycodingchallange.data.products;

import com.lake.william.landbaycodingchallange.CommandLineOptions;
import com.opencsv.bean.CsvToBeanBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

/**
 * Implementation of ProductService.java
 * @author Will Lake
 */
@Component
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    @Autowired
    private CommandLineOptions commandLineOptions;

    private List<Product> products;

    @Override
    public List<Product> getAllProducts() {
        load();
        return products;
    }

    private void load() {
        if (products != null) {
            return;
        }

        String pathToProducts = commandLineOptions.getPathToProducts();
        log.info("Loading Products from [{}]", pathToProducts);

        try (InputStreamReader reader = new FileReader(pathToProducts)) {
            products = new CsvToBeanBuilder<Product>(reader)
                    .withType(Product.class)
                    .build().parse();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
