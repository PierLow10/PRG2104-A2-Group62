# Design (write before your first AI prompt)

Date: 9 December 2026
1. Group ID:62
- Parameters: N = 5, AGG = share, P = 30%, Q4 = repeat 
- Dataset: Dataset 4 — NYC Restaurants Food Ordering & Delivery (data/dataset.csv, sourced from food_order.csv, 1,899 rows with 1898 datas, 9 columns)
- Distinction Challenge: D1 — Composable query API (trait Query[-A, +B])

2. Team Roles:
- Pier Low Qi Heng: Architect (repo layout, submission.json schema mapping, layered package contracts, ParseError ADT, pre-AI docs/design.md)
- Chong Zhen Ze: Coder (CSV parser, Q1–Q4 analytics, Query[-A, +B] pipelines, MUnit tests)
- Be Yuan Seng: Documenter (docs/distinction.md, docs/output.txt, final doc review, AI usage log)

3. Dataset Schema & Submission.json Mapping
CSV Columns (data/dataset.csv):
- order_id: Int 
- customer_id: Int
- restaurant_name: String 
- cuisine_type: String 
- cost_of_the_order: Double 
- day_of_the_week: String ("Weekday" or "Weekend")
- rating: Option[Int] ("Not given": None, "3"/"4"/"5": Some(Int))
- food_preparation_time: Int 
- delivery_time: Int

submission.json:
- group: 62 
- dataset: 4 
- distinction: "D1"
- numericColumns: ["cost_of_the_order", "food_preparation_time", "delivery_time"]
- q1: entity = "restaurant_name", metric = "cost_of_the_order", agg = "sum"
- q2: group = "cuisine_type", value = "cost_of_the_order" (with N = 5, AGG = share)
- q3: entity = "restaurant_name", attr1 = "food_preparation_time", attr2 = "delivery_time", op = ">", threshold = "mean" (paired with P = 30%)
- q4: entity = "customer_id", period = "day_of_the_week", value = "cost_of_the_order" (with Q4 = repeat)

4. Layered Architecture & Dependency Direction
    a2.Main  (src/main/scala/a2/Main.scala)
   /    |        \ 
  v     v         v
a2.io a2.analysis a2.report
   \     |        /
    v    v       v
     a2.model

- a2.model (model/package.scala): Immutable domain case classes (OrderRecord, Quality, Loaded, query summary types RestaurantRank, ShareItem, TimeComparison), the ParseError ADT (FileError, HeaderError, RowError), and the result types AnalysisResult and AnalysisOutput that let one list hold every analysis; no dependencies on upper packages.
- a2.io (io/CsvLoader.scala): The only layer that opens and parses data/dataset.csv; returns Either[ParseError, Loaded], where Loaded holds the accepted rows, the data-quality counts and the RowError for each rejected row; depends only on a2.model.
- a2.analysis (analysis/): The Analysis trait (name, run), the composable Query[-A, +B], Q1–Q4 as separate Analysis objects, shared generic helpers (Support: groupSums, topN) and the group parameters (Params); Group62Suite holds one list of all analyses and runs them in order. Pure functional code with immutable collections and no printing; depends only on a2.model.
- a2.report (report/ReportFormatter.scala): Pure text formatting for the console and docs/output.txt, written as one section per AnalysisOutput; depends only on a2.model.
- a2.Main (Main.scala): CLI entry point (sbt "run data/dataset.csv") that wires io -> analysis -> report, prints only the report to standard output, and sends fatal file/header errors to standard error with exit code 1.

5. Error Handling (ParseError), Edge Cases & Tie-Breaking 
- ParseError ADT: A sealed hierarchy with three cases. FileError (file unreadable or empty) and HeaderError (header differs from the expected nine columns) are fatal: the program prints the error to standard error and exits with code 1. RowError(rowNumber, reason) rejects only one data row and records its line number and the rule it broke, so one bad row never crashes the run.
- Row rejection rules: A row is rejected for a wrong column count, an empty required field, or a numeric field (cost, preparation time, delivery time) that is not a finite number. Blank lines are skipped and not counted. An exact duplicate of an earlier accepted record is rejected. The counts always satisfy read = accepted + rejected.
- Empty & Zero-Denominator Guards: Empty inputs or zero totals return empty results or 0.0 safely, without NaN or division-by-zero errors.
- Tie-Breaking & Precision: Results are ordered by the query metric (descending where a ranking is needed). Values that are equal at two decimal places count as tied and are then ordered by name in ascending alphabetical order, so output is deterministic. Full Double precision is kept in the calculations; the two-decimal formatting is applied only in a2.report.

6. Distinction Design (D1): Composable Query API
- Selected Challenge: D1 — trait Query[-A, +B], a list-to-list query with map, filter and andThen, extended with groupMapReduce, sortBy and take.
- Use in the analyses: Q1 and Q2 build their per-group totals from one shared groupSums query, and Q1 and Q3 rank with one shared topN query. Q3 joins ranking and delivery filtering with andThen, and Q4 builds its per-customer sets with groupMapReduce. Q3's per-restaurant averaging step is plain list code.
- Polymorphism: Query uses parametric polymorphism (type parameters A and B, plus an Ordering bound on sortBy) and variance (-A input, +B output). Analysis[-A, +B] and the AnalysisResult enum let one list in Group62Suite run Q1–Q4 together, so adding an analysis needs one new file and one list entry.

