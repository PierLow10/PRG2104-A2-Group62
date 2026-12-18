# D1 – Composable Query API

The D1 extension introduces a generic `Query[-A, +B]` abstraction for composing reusable list-processing operations. The API provides `map`, `filter` and `andThen`, together with `groupMapReduce`, `sortBy` and `take`. These operations allow each analysis to be expressed as a sequence of smaller, reusable transformations instead of placing all processing logic inside one method.

The variance annotations improve type flexibility. Contravariance (`-A`) allows a query that accepts a general input type to be used where a query for a more specific input type is expected. Covariance (`+B`) allows a query that produces a specific output type to be used where a more general output type is expected.

Q1 composes restaurant-cost grouping, ranking-record creation, sorting and top-N selection. Q2 composes cuisine-cost grouping with percentage-share calculation and alphabetical sorting. Q3 composes restaurant-average calculation with preparation-time ranking and the delivery-time filter. The delivery threshold is calculated from all restaurant averages before the top-percentage selection is filtered.

One trade-off is that the API uses `List` at each stage. This keeps execution predictable and straightforward to test, but intermediate lists may be created during composition. For this dataset, the simpler design is preferred over introducing a more complex lazy collection abstraction.

Run the D1 tests with:

```bash
sbt "testOnly a2.analysis.QuerySpec"
```
