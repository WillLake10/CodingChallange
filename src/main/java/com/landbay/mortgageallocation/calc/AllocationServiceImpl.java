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
    private final HashMap<String, Integer> amountFunded = new HashMap<>();
    private final Allocation allocation = new Allocation();

    @Autowired
    private ProductService productsService;

    @Autowired
    private MortgagesToBeFundedService mortgagesToBeFundedService;

    @Autowired
    private FundedProductsByFunderService fundedProductsByFunderService;

    @Override
    public Allocation calculateAllocations() {
        for (FundedProductsByFunder funder : fundedProductsByFunderService.getAlFundedProductsByFunder()) {
            amountFunded.put(funder.getFunder(), 0);
        }
        List<Product> allProducts = sortProductsByNumFunders(productsService.getAllProducts());

        for (Product product : allProducts) {
            log.info("Allocating product: {}", product.getProductId());

            List<Mortgage> mortgagesToBeFunded =
                    mortgagesToBeFundedService.getMortgagesForProduct(product.getProductId());
            if (mortgagesToBeFunded.isEmpty()) {
                log.info("No mortgages to fund for product");
                continue;
            }
            log.info(
                    "Mortgages for product: {}",
                    mortgagesToBeFunded.stream().map(Mortgage::getBorrower).collect(Collectors.toList())
            );

            List<FundedProductsByFunder> fundersAvailable =
                    fundedProductsByFunderService.getFundersForProduct(product.getProductId());
            log.info("Funders available for product: {}", fundersAvailable.stream()
                    .map(FundedProductsByFunder::getFunder)
                    .collect(Collectors.toList())
            );

            int fundsToAllocate = mortgagesToBeFunded.stream().map(Mortgage::getAmount).reduce(0, Integer::sum);
            log.info("Funds to allocate: {}", fundsToAllocate);

            int numFunders = fundersAvailable.size();
            int numMortgages = mortgagesToBeFunded.size();

            fundersAvailable.sort(Comparator.comparingInt(o -> amountFunded.get(o.getFunder())));

            HashMap<Mortgage, Integer> leftToFund = new HashMap<>();

            for (Mortgage mortgage : mortgagesToBeFunded) {
                leftToFund.put(mortgage, mortgage.getAmount());
            }

            if (numFunders > 1) {
                int funderLowNum = 0;
                int funderHighNum = 1;
                int funderGap = 0;
                for (int i = 1; i < fundersAvailable.size(); i++) {
                    funderGap = amountFunded.get(fundersAvailable.get(funderHighNum).getFunder()) - amountFunded.get(fundersAvailable.get(funderLowNum).getFunder());
                    if (funderGap > 0){
                        funderHighNum = i;
                        break;
                    }
                }
                final int finalFunderGap = funderGap;

                mortgagesToBeFunded.stream()
                        .filter(mortgage -> mortgage.getAmount()<(finalFunderGap / numMortgages))
                        .forEach(mortgage -> {
                            amountFunded.put(
                                    fundersAvailable.get(funderLowNum).getFunder(),
                                    amountFunded.get(fundersAvailable.get(funderLowNum).getFunder()) + mortgage.getAmount()
                            );
                            allocation.allocate(
                                    mortgage,
                                    fundersAvailable.get(funderLowNum).getFunder()
                            );
                            leftToFund.put(mortgage, leftToFund.get(mortgage)-mortgage.getAmount());
                            log.info("£{} from {} allocated to {}", mortgage.getAmount(), fundersAvailable.get(funderLowNum).getFunder(), mortgage);
                        });

                mortgagesToBeFunded.removeIf(mortgage -> leftToFund.get(mortgage) == 0);

                funderGap = amountFunded.get(fundersAvailable.get(funderHighNum).getFunder()) - amountFunded.get(fundersAvailable.get(funderLowNum).getFunder());

                for (Mortgage mortgage : mortgagesToBeFunded) {
                    int forMortgage = Math.min(funderGap / mortgagesToBeFunded.size(), mortgage.getAmount());
                    amountFunded.put(
                            fundersAvailable.get(funderLowNum).getFunder(),
                            amountFunded.get(fundersAvailable.get(funderLowNum).getFunder()) + forMortgage
                    );
                    allocation.allocate(
                            new Mortgage(
                                    mortgage.getBorrower(),
                                    mortgage.getProduct(),
                                    forMortgage
                            ),
                            fundersAvailable.get(funderLowNum).getFunder()
                    );
                    log.info("£{} from {} allocated to {}", forMortgage, fundersAvailable.get(funderLowNum).getFunder(), mortgage);
//                    funderGap -= forMortgage;
                    leftToFund.put(mortgage, leftToFund.get(mortgage)-forMortgage);
                }
            } else {
                for (Mortgage mortgage : mortgagesToBeFunded) {
                    FundedProductsByFunder funder = fundersAvailable.get(0);
                    amountFunded.put(
                            funder.getFunder(),
                            amountFunded.get(funder.getFunder()) + (mortgage.getAmount() / numFunders)
                    );
                    allocation.allocate(
                            new Mortgage(
                                    mortgage.getBorrower(),
                                    mortgage.getProduct(),
                                    (mortgage.getAmount() / numFunders)
                            ),
                            funder.getFunder()
                    );
                    log.info("£{} from {} allocated to {}", (mortgage.getAmount() / numFunders), fundersAvailable.get(0).getFunder(), mortgage);
                    leftToFund.put(mortgage, leftToFund.get(mortgage)-(mortgage.getAmount() / numFunders));
                }
            }

            log.info("Left to fund: {}", leftToFund);


//            int chunkSize = 500;
//
//            HashMap<Mortgage, Integer> ammountForMortgage = new HashMap<>();
//
//            for (Mortgage mortgage : mortgagesToBeFunded) {
//                ammountForMortgage.put(mortgage, mortgage.getAmount());
//            }
//
//            while (fundsToAllocate >= chunkSize) {
//                fundersAvailable.sort((Comparator.comparingInt(o -> amountFunded.get(o.getFunder()))));
//                FundedProductsByFunder funder = fundersAvailable.get(0);
//                for (Mortgage mortgage : mortgagesToBeFunded) {
//                    if (ammountForMortgage.get(mortgage) >= chunkSize) {
//                        amountFunded.put(
//                                funder.getFunder(),
//                                amountFunded.get(funder.getFunder()) + chunkSize
//                        );
//                        allocation.allocate(
//                                new Mortgage(
//                                        mortgage.getBorrower(),
//                                        mortgage.getProduct(),
//                                        chunkSize
//                                ),
//                                funder.getFunder()
//                        );
//                        fundsToAllocate -= chunkSize;
//                        ammountForMortgage.put(mortgage, ammountForMortgage.get(mortgage)-chunkSize);
//                    } else {
//                        amountFunded.put(
//                                funder.getFunder(),
//                                amountFunded.get(funder.getFunder()) + ammountForMortgage.get(mortgage)
//                        );
//                        allocation.allocate(
//                                new Mortgage(
//                                        mortgage.getBorrower(),
//                                        mortgage.getProduct(),
//                                        ammountForMortgage.get(mortgage)
//                                ),
//                                funder.getFunder()
//                        );
//                        fundsToAllocate -= ammountForMortgage.get(mortgage);
//                        ammountForMortgage.put(mortgage, 0);
//                    }
//                }
//            }

//            log.info("Funds to allocate after first pass: {}", fundsToAllocate);
//            log.info("Funds to allocate per mortgage: {}", ammountForMortgage);

//            for (Mortgage mortgage : mortgagesToBeFunded) {
//                for (FundedProductsByFunder funder : fundersAvailable) {
//                    amountFunded.put(
//                            funder.getFunder(),
//                            amountFunded.get(funder.getFunder()) + mortgage.getAmount() / numFunders
//                    );
//                    allocation.allocate(
//                            new Mortgage(
//                                    mortgage.getBorrower(),
//                                    mortgage.getProduct(),
//                                    mortgage.getAmount() / numFunders
//                            ),
//                            funder.getFunder()
//                    );
//                }
//            }
        }
        log.info("Funded Amount: {}", amountFunded);
        return allocation;
    }

    private List<Product> sortProductsByNumFunders(List<Product> allProducts) {
        allProducts.sort((o1, o2) -> Integer.compare(
                fundedProductsByFunderService.getFundersForProduct(o1.getProductId()).size(),
                fundedProductsByFunderService.getFundersForProduct(o2.getProductId()).size()
        ));
        return allProducts;
    }

    private List<Mortgage> removeFullyFundedMortgage(List<Mortgage> mortgagesToBeFunded, HashMap<Mortgage, Integer> leftToFund) {
        mortgagesToBeFunded.removeIf(mortgage -> leftToFund.get(mortgage) == 0);
        return mortgagesToBeFunded;
    }

    // recurse
    private void allocateRemainingFunds(){

    }
}
