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
    a2.Main  (wires io -> analysis -> report)
   /    |        \ 
  v     v         v
a2.io a2.analysis a2.report
   \     |        /
    v    v       v
     a2.model

- a2.model: Immutable domain case classes (OrderRecord, query summary types) and ParseError ADT; no dependencies on upper packages. 
- a2.io: Reads and validates data/dataset.csv into Either[ParseError, List[OrderRecord]]; depends only on a2.model. 
- a2.analysis: Pure functional query implementations (Query[-A, +B] and Q1–Q4) with immutable collections and no side effects; depends only on a2.model. 
- a2.report: Pure text/report formatting for console and docs/output.txt; depends only on a2.model. 
- a2.Main: CLI entry point (sbt "run data/dataset.csv") wiring io -> analysis -> report and surfacing ParseError cleanly.

5. Error Handling (ParseError), Edge Cases & Tie-Breaking 
- ParseError ADT: Represents empty/unreadable files, missing/mismatched headers, column count mismatches, and invalid field values without uncaught exceptions. 
- Empty & Zero-Denominator Guards: Empty inputs or zero totals return empty results or 0.0 safely without NaN or division-by-zero errors. 
- Tie-Breaking & Precision: Primary sort orders by the query metric/share/threshold, breaking ties deterministically in ascending alphabetical order by identifier; keep full Double precision in a2.analysis and format decimals in a2.report.

6. Distinction Design (D1): Composable Query API
- Selected Challenge: D1 — trait Query[-A, +B] with map, filter, and andThen.