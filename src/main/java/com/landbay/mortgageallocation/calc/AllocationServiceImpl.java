package com.landbay.mortgageallocation.calc;

import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunder;
import com.landbay.mortgageallocation.data.fundedproducts.FundedProductsByFunderService;
import com.landbay.mortgageallocation.data.mortgages.Mortgage;
import com.landbay.mortgageallocation.data.mortgages.MortgagesToBeFundedService;
import com.landbay.mortgageallocation.data.products.Product;
import com.landbay.mortgageallocation.data.products.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class AllocationServiceImpl implements AllocationService {

    private static final Logger log = LoggerFactory.getLogger(AllocationServiceImpl.class);

    @Autowired
    private ProductService productsService;

    @Autowired
    private MortgagesToBeFundedService mortgagesToBeFundedService;

    @Autowired
    private FundedProductsByFunderService fundedProductsByFunderService;

    @Override
    public Allocation calculateAllocations() {
        Allocation allocation = new Allocation();

        HashMap<String, Integer> amountFunded = new HashMap<>();

        for(FundedProductsByFunder funder: fundedProductsByFunderService.getAlFundedProductsByFunder()){
            amountFunded.put(funder.getFunder(), 0);
        }
        List<Product> allProducts = sortProductsByNumFunders(productsService.getAllProducts());

        for (Product product : allProducts) {
            log.info("Allocating product: {}", product.getProductId());
            List<Mortgage> mortgagesToBeFunded = mortgagesToBeFundedService.getMortgagesForProduct(product.getProductId());
            if (mortgagesToBeFunded.isEmpty()) {
                log.info("No mortgages to fund for product");
                continue;
            }
            log.info("Mortgages for product: {}", mortgagesToBeFunded.stream().map(Mortgage::getBorrower).collect(Collectors.toList()));


            List<FundedProductsByFunder> fundersAvailable = fundedProductsByFunderService.getFundersForProduct(product.getProductId());
            log.info("Funders available for product: {}", fundersAvailable.stream()
                    .map(FundedProductsByFunder::getFunder)
                    .collect(Collectors.toList())
            );

            int fundsToAllocate = mortgagesToBeFunded.stream().map(Mortgage::getAmount).reduce(0, Integer::sum);

            log.info("Funds to allocate: {}", fundsToAllocate);

            int numFunders = fundersAvailable.size();

            for (Mortgage mortgage : mortgagesToBeFunded) {
                for (FundedProductsByFunder funder : fundersAvailable) {
                    amountFunded.put(funder.getFunder(), amountFunded.get(funder.getFunder()) + mortgage.getAmount() / numFunders);
                    allocation.allocate(new Mortgage(mortgage.getBorrower(), mortgage.getProduct(), mortgage.getAmount() / numFunders), funder.getFunder());
                }
            }

        }
        log.info("Funded Ammount: {}", amountFunded);
        return allocation;
    }

    private List<Product> sortProductsByNumFunders(List<Product> allProducts) {
        allProducts.sort((o1, o2) -> Integer.compare(
                fundedProductsByFunderService.getFundersForProduct(o1.getProductId()).size(),
                fundedProductsByFunderService.getFundersForProduct(o2.getProductId()).size()
        ));
        return allProducts;
    }

    private List<FundedProductsByFunder> sortFunderByAmountFunded(List<FundedProductsByFunder> funders, HashMap<String, Integer> amountFunded) {
        funders.sort((Comparator.comparingInt(o -> amountFunded.get(o.getFunder()))));
        return funders;
    }
}
