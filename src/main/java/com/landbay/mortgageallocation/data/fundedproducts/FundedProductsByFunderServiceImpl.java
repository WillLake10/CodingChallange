package com.landbay.mortgageallocation.data.fundedproducts;

import com.landbay.mortgageallocation.CommandLineOptions;
import com.opencsv.bean.CsvToBeanBuilder;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of FundedProductsByFunderService to provided methods usable when dealing with funders
 *
 * @author Will Lake
 */
@Component
public class FundedProductsByFunderServiceImpl implements FundedProductsByFunderService{

    private static final Logger log = LoggerFactory.getLogger(FundedProductsByFunderServiceImpl.class);

    @Autowired
    private CommandLineOptions commandLineOptions;

    private List<FundedProductsByFunder> fundedProductsByFunders;

    @Override
    public List<FundedProductsByFunder> getAlFundedProductsByFunder() {
        return fundedProductsByFunders;
    }

    @Override
    public List<FundedProductsByFunder> getFundersForProduct(String productId) {
        return fundedProductsByFunders.stream()
                .filter(fundedProductsByFunder -> fundedProductsByFunder.getProduct().equals(productId))
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getAllFunders() {
        return fundedProductsByFunders.stream()
                .map(FundedProductsByFunder::getFunder)
                .distinct()
                .collect(Collectors.toList());
    }

    @PostConstruct
    protected void init() {
        String pathToFundedProductByFunder = commandLineOptions.getPathToFundedProductByFunder();
        log.info("Loading FundedProductsByFunder from [{}]", pathToFundedProductByFunder);

        try (InputStreamReader reader = new FileReader(pathToFundedProductByFunder)) {
            fundedProductsByFunders = new CsvToBeanBuilder<FundedProductsByFunder>(reader)
                    .withType(FundedProductsByFunder.class)
                    .build().parse();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
