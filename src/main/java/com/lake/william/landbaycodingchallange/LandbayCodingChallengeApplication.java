package com.lake.william.landbaycodingchallange;

import com.lake.william.landbaycodingchallange.data.fundedproducts.FundedProductsByFunderService;
import com.lake.william.landbaycodingchallange.data.mortgages.MortgagesToBeFundedService;
import com.lake.william.landbaycodingchallange.data.products.ProductService;
import org.kohsuke.args4j.CmdLineException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LandbayCodingChallengeApplication implements CommandLineRunner {

    @Autowired
    private ProductService productsService;

    @Autowired
    private MortgagesToBeFundedService mortgagesToBeFundedService;

    @Autowired
    private FundedProductsByFunderService fundedProductsByFunderService;

    @Autowired
    private CommandLineOptions commandLineOptions;

    private static final Logger log = LoggerFactory.getLogger(LandbayCodingChallengeApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(LandbayCodingChallengeApplication.class, args);
    }

    @Override
    public void run(String... args) throws CmdLineException {
        commandLineOptions.setArgs(args);
        log.info(productsService.getAllProducts().toString());
        log.info(mortgagesToBeFundedService.getAllMortgage().toString());
        log.info(fundedProductsByFunderService.getAlFundedProductsByFunder().toString());
    }
}
