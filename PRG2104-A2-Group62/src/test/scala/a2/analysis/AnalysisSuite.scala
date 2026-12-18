package a2.analysis

import a2.model.*

/** Tests for Q1 (tie-break) and Q3 (top-P% count k). */
class AnalysisSuite extends munit.FunSuite:

  private def order(id: Int, restaurant: String, cost: Double, prep: Int = 20, delivery: Int = 20): OrderRecord =
    OrderRecord(id, id, restaurant, "Cuisine", cost, "Weekday", None, prep, delivery)

  test("Q1 breaks a tie in total cost by restaurant name") {
    val rows = List(
      order(1, "B", 5.0), order(2, "B", 5.0), // B total = 10.00
      order(3, "A", 10.0),                    // A total = 10.00 (tie with B)
      order(4, "C", 20.0))                    // C total = 20.00
    // Hand calculation: C = 20 is first; A and B tie on 10.00, so A comes before B by name
    assertEquals(Q1.run(rows).items.map(_.name), List("C", "A", "B"))
  }

  test("Q3 keeps k = ceil(30% of 10) = 3 restaurants, then filters by the delivery mean") {
    // Restaurant Ri has prep time i. Deliveries: R1..R6 = 20, R7 = 50, R8 = 30, R9 = 10, R10 = 40.
    val delivery = Map(7 -> 50, 8 -> 30, 9 -> 10, 10 -> 40).withDefaultValue(20)
    val rows = (1 to 10).toList.map(i => order(i, s"R$i", 1.0, prep = i, delivery = delivery(i)))
    // Hand calculation:
    //   k = (30 * 10 + 99) / 100 = 3, so the top 3 by prep are R10, R9, R8.
    //   mean delivery = (6*20 + 50 + 30 + 10 + 40) / 10 = 250 / 10 = 25.
    //   Of R10 (40), R9 (10), R8 (30), only those above 25 stay: R10 and R8.
    //   (k = 4 would also keep R7 with 50; k = 2 would drop R8.)
    assertEquals(Q3.run(rows).items.map(_.name), List("R10", "R8"))
  }
