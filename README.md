# Landbay Mortgage Challenge

A solution to the Landbay Mortgage Coding Challenge

## Run

To run the code it can be run from the command line using the jar file at the root of the project using the arguments
specified below. For example to run it from the root using the data files in resources the following command should be
run

```bash
java -jar MortgageAllocation.jar -p src/main/resources/products.csv -mf src/main/resources/mortgages_to_be_funded.csv -fp src/main/resources/funded_products_by_funder.csv
```

## Arguments

```bash
-p      Path to 'products.csv'
-mf     Path to 'mortgages_to_be_funded.csv'
-fp     Path to 'funded_product_by_funder.csv'
```

## Assumptions

### Definition of Fair

To allow fair allocation I made sure that each funder supplies the same amount of funds. This is achieved through making
sure the difference between the amount the largest funder funds and the amount the smallest funder funds is as low as
possible

## Bonus Tasks

### Location

To prevent build up of mortgages at a specific location further constraints could be added to the solver that either:

- Require a funders funds to be split over all locations that a product is available
    - This could be done through keeping track of how many mortgages in each available location are being funded by a
      funder and ensuring that each funder has some funds in every location
- Set a constraint on the maximum percentage of a funders funds that can be allocated to a location
    - This could, for example, constrain a funder to only be able to put 50% of their total funds into one location
    - This could cause issues if only one product is available to fund or only a small mortgage is available in another
      location

In my opinion the first solution is the better one

### Landbay profit of mortgage

This could also be solved by adding a constraint, for example for a specific mortgage a funder specified has to make
up > 50% of the funds. This extra constraint can be added by a user in another file that designates priority funders for
a mortgage and what percentage they should fund as a minimum.

Alternitvly a constraint could be added that states that the amount funded by a funder has to be grater than any other
funder

## Uses

Java 17, Spring Boot 3.0.6, OpenCsv 5.7.1, Choco Solver 4.10.10