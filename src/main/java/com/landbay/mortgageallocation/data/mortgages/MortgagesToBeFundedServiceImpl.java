package com.landbay.mortgageallocation.data.mortgages;

import com.landbay.mortgageallocation.CommandLineOptions;
import com.landbay.mortgageallocation.data.utils.CommaSafeCSVReader;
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
 * Implementation of MortgagesToBeFundedService to provided methods usable when dealing with mortgages
 *
 * @author Will Lake
 */
@Component
public class MortgagesToBeFundedServiceImpl implements MortgagesToBeFundedService {

    private static final Logger log = LoggerFactory.getLogger(MortgagesToBeFundedServiceImpl.class);

    @Autowired
    private CommandLineOptions commandLineOptions;
    private List<Mortgage> mortgagesToBeFunded;

    @Override
    public List<Mortgage> getAllMortgage() {
        return mortgagesToBeFunded;
    }

    @Override
    public List<Mortgage> getMortgagesForProduct(String product) {
        return mortgagesToBeFunded.stream()
                .filter(mortgage -> mortgage.getProduct().equals(product))
                .collect(Collectors.toList());
    }

    @PostConstruct
    protected void init() {
        String pathToMortgagesToBeFunded = commandLineOptions.getPathToMortgagesToBeFunded();
        log.info("Loading MortgagesToBeFunded from [{}]", pathToMortgagesToBeFunded);

        try (InputStreamReader reader = new FileReader(pathToMortgagesToBeFunded)) {

            mortgagesToBeFunded = new CsvToBeanBuilder<Mortgage>(new CommaSafeCSVReader(reader))
                    .withType(Mortgage.class)
                    .build()
                    .parse();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
