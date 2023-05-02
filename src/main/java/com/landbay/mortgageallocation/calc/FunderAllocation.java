package com.landbay.mortgageallocation.calc;

import java.util.List;

/**
 * A record of who is funding a mortgage and how much they are funding it by
 *
 * @param mortgages A list of mortgages and how much they are being funded
 * @param funder    The funder who is providing funding for this mortgage
 * @author Will Lake
 */
public record FunderAllocation(List<PartialFundingOfMortgage> mortgages, String funder) {
}
