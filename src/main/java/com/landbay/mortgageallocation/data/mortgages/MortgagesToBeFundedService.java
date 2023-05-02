package com.landbay.mortgageallocation.data.mortgages;

import java.util.List;

/**
 * Interface class to provide services to Mortgages
 *
 * @author Will Lake
 */
public interface MortgagesToBeFundedService {

    /**
     * Get all the mortgages listed in the csv file of mortgages
     *
     * @return A List containing Mortgage objects that are in the mortgages csv file
     */
    List<Mortgage> getAllMortgage();


    /**
     * Get all the mortgages the use a specified product
     *
     * @param product A string representing a product
     * @return A list off all mortgages requesting from that product
     */
    List<Mortgage> getMortgagesForProduct(String product);

}
