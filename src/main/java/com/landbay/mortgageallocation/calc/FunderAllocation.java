package com.landbay.mortgageallocation.calc;

import java.util.List;

public record FunderAllocation(List<MortgageFunded> mortgages, String funder) {
}
