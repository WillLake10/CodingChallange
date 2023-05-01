package com.landbay.mortgageallocation.data.mortgages;

import java.util.List;

/**
 * Interface class to provide services to Mortgages
 * @author Will Lake
 */
public interface MortgagesToBeFundedService {

    /**
     * Get all the mortgages listed in the csv file of mortgages
     * @return A List containing Mortgage objects that are in the mortgages csv file
     */
    List<Mortgage> getAllMortgage();

    List<Mortgage> getMortgagesForProduct(String product);

}
