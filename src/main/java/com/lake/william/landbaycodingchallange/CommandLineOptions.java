package com.lake.william.landbaycodingchallange;

import org.kohsuke.args4j.CmdLineException;
import org.kohsuke.args4j.CmdLineParser;
import org.kohsuke.args4j.Option;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class CommandLineOptions {
    private static final Logger log = LoggerFactory.getLogger(CommandLineOptions.class);

    @Option(name = "-p", usage = "Path to 'products.csv'")
    public String pathToProducts;

    @Option(name = "-mf", usage = "Path to 'mortgages_to_be_funded.csv'")
    public String pathToMortgagesToBeFunded;

    @Option(name = "-fp", usage = "Path to 'funded_product_by_funder.csv'")
    public String pathToFundedProductByFunder;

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

    public void setArgs(final String[] args) throws CmdLineException {
        var parser = new CmdLineParser(this);
        parser.parseArgument(args);
        log.info(toString());
    }
}
