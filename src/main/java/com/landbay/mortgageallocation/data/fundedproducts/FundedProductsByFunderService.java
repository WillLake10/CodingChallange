package com.landbay.mortgageallocation.data.fundedproducts;

import java.util.List;

/**
 * Interface class to provide services to Funded Products
 * @author Will Lake
 */
public interface FundedProductsByFunderService {

    /**
     * All the funders and what they fund loaded from csv file
     * @return A list of all FundedProductsByFunder
     */
    List<FundedProductsByFunder> getAlFundedProductsByFunder();

    /**
     * Filter all the funders to just those funding a specified product
     * @param productId String denoting the id of the product
     * @return A list of all FundedProductsByFunder that fund the specified product
     */
    List<FundedProductsByFunder> getFundersForProduct(String productId);

    List<String> getUnequeFunders();
}
