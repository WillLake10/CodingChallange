package com.lake.william.landbaycodingchallange.data.fundedproducts;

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

@Component
public class FundedProductsByFunderServiceImpl implements FundedProductsByFunderService{

    private static final Logger log = LoggerFactory.getLogger(FundedProductsByFunderServiceImpl.class);

    @Autowired
    private CommandLineOptions commandLineOptions;

    private List<FundedProductsByFunder> fundedProductsByFunders;

    @Override
    public List<FundedProductsByFunder> getAlFundedProductsByFunder() {
        load();
        return fundedProductsByFunders;
    }

    private void load() {
        if (fundedProductsByFunders != null) {
            return;
        }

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
