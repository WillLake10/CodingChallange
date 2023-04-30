package com.landbay.mortgageallocation;

import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunderService;
import com.landbay.mortgageallocation.data.mortgages.MortgagesToBeFundedService;
import com.landbay.mortgageallocation.data.products.ProductService;
import org.kohsuke.args4j.CmdLineException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MortgageAllocationApplication implements CommandLineRunner {

    @Autowired
    private ProductService productsService;

    @Autowired
    private MortgagesToBeFundedService mortgagesToBeFundedService;

    @Autowired
    private FundedProductsByFunderService fundedProductsByFunderService;

    @Autowired
    private CommandLineOptions commandLineOptions;

    private static final Logger log = LoggerFactory.getLogger(MortgageAllocationApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(MortgageAllocationApplication.class, args);
    }

    @Override
    public void run(String... args) throws CmdLineException {
        log.info(productsService.getAllProducts().toString());
        log.info(mortgagesToBeFundedService.getAllMortgage().toString());
        log.info(fundedProductsByFunderService.getAlFundedProductsByFunder().toString());
    }
}
