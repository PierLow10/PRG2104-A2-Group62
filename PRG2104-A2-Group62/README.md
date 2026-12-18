# PRG2104 Assignment 2 — Group 62

## Group Parameters (G = 62)
* N (Top-N): `3 + (62 mod 5) = 5`
* AGG (Q2): `62 mod 3 = 2` (percentage share of grand total)
* P (Q3 cut): `20 + 5 * (62 mod 4) = 30` (top 30%)
* Q4 twist: `62 mod 4 = 2` (`repeat`)

## Dataset
* Dataset: Dataset 4 — NYC Restaurants — Food Ordering & Delivery (`data/dataset.csv`, 1,899 rows (1898 rows of data), 9 columns)
* Source: (`kaggle.com/datasets/ahsan81/food-ordering-and-delivery-app-dataset`)
* Scope: Full dataset (food_order.csv, placed at data/dataset.csv — 1,899 lines including header; 1,898 order records, 9 columns, 178 restaurants, 14 cuisine types, and 1,200 unique customers)
* Licence: CC0 1.0 Universal, Academic coursework dataset
* Licence URL: (`https://creativecommons.org/publicdomain/zero/1.0/`)

## Team Roles
* Architect: Pier Low Qi Heng (25141516)
* Coder: Chong Zhen Ze (26060053)
* Documenter: Be Yuan Seng (23128804)

## How to Run
* Clean: `sbt clean`
* Compile: `sbt compile`
* Run on default dataset: `sbt "run data/dataset.csv"` (or `sbt run`)
* Run on custom CSV: `sbt "run path/to/file.csv"`
* Run on the custom test case file (testcase.csv): `sbt "run src/test/resources/fixtures/testcase.csv"`
* Run tests: `sbt test`

## Q4 One-Sentence Interpretation
A repeat customer is a customer_id that placed orders in both the Weekday and the Weekend period, 
and Q4 reports repeat_rate, the percentage of the 1,200 customers who did so (204 of them, 17.00%).

