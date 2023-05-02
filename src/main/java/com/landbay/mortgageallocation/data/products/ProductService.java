package com.landbay.mortgageallocation.data.products;

import java.util.List;

/**
 * Interface class to provide services to Products
 *
 * @author Will Lake
 */
public interface ProductService {

    /**
     * Get all the products listed in the csv file of products
     *
     * @return A List containing Product objects that are in the products csv file
     */
    List<Product> getAllProducts();


}
