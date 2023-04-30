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
        return products;
    }
}
