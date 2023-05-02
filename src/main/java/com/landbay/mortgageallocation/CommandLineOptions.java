package com.landbay.mortgageallocation;

import jakarta.annotation.PostConstruct;
import org.kohsuke.args4j.CmdLineException;
import org.kohsuke.args4j.CmdLineParser;
import org.kohsuke.args4j.Option;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;

import static org.kohsuke.args4j.OptionHandlerFilter.ALL;

/**
 * Class to deal with the command line arguments
 *
 * @author Will Lake
 */
@Component
public class CommandLineOptions {

    @Autowired
    ApplicationArguments applicationArguments;

    @Option(name = "-p", usage = "Path to 'products.csv'")
    public String pathToProducts;

    @Option(name = "-mf", usage = "Path to 'mortgages_to_be_funded.csv'")
    public String pathToMortgagesToBeFunded;

    @Option(name = "-fp", usage = "Path to 'funded_product_by_funder.csv'")
    public String pathToFundedProductByFunder;

    @PostConstruct
    public void init() throws CmdLineException {
        var parser = new CmdLineParser(this);
        try {
            parser.parseArgument(applicationArguments.getSourceArgs());
        } catch (CmdLineException e) {
            System.err.println(e.getMessage());
            parser.printUsage(System.err);
            System.err.println();
            System.err.println("  Example: java MortgageAllocationApplication " + parser.printExample(ALL));
            throw e;
        }
    }

    public String getPathToProducts() {
        return pathToProducts;
    }

    public String getPathToMortgagesToBeFunded() {
        return pathToMortgagesToBeFunded;
    }

    public String getPathToFundedProductByFunder() {
        return pathToFundedProductByFunder;
    }

    @Override
    public String toString() {
        return "CommandLineOptions{" +
                "pathToProducts='" + pathToProducts + '\'' +
                ", pathToMortgagesToBeFunded='" + pathToMortgagesToBeFunded + '\'' +
                ", pathToFundedProductByFunder='" + pathToFundedProductByFunder + '\'' +
                '}';
    }
}
