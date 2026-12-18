package a2.analysis

import a2.model.*

/** Q1-Q3 on a small clean fixture whose answers can be checked by hand.
  * Totals: A 25, B 20, C 20, D 15, E 10, F 5, G 5 (sum 100). N = 5, P = 30% of 7 restaurants -> k = 3. */
class AnalysisSpec extends munit.FunSuite:
  private def order(id: Int, customer: Int, restaurant: String, cuisine: String,
                    cost: Double, day: String, prep: Int, delivery: Int) =
    OrderRecord(id, customer, restaurant, cuisine, cost, day, None, prep, delivery)

  private val rows = List(
    order(1, 1, "A", "Italian",  10.0, "Weekday", 40, 40),
    order(2, 1, "A", "Italian",  15.0, "Weekend", 30, 40),
    order(3, 2, "B", "Japanese", 20.0, "Weekday", 50, 35),
    order(4, 3, "C", "Japanese", 20.0, "Weekday", 45, 38),
    order(5, 4, "D", "Italian",  15.0, "Weekend", 20, 20),
    order(6, 5, "E", "Mexican",  10.0, "Weekend", 10, 15),
    order(7, 6, "F", "Mexican",   5.0, "Weekday", 15, 10),
    order(8, 7, "G", "Thai",      5.0, "Weekday", 30, 30))

  test("Q1: top 5 by total, tie between B and C broken by name, F and G cut"):
    val got = Q1.run(rows).items.map(r => (r.name, r.amount))
    assertEquals(got, List(("A", 25.0), ("B", 20.0), ("C", 20.0), ("D", 15.0), ("E", 10.0)))

  test("Q2: cuisine shares are alphabetical and sum to 100"):
    val got = Q2.run(rows).items.map(s => (s.cuisine, s.percent))
    assertEquals(got, List(("Italian", 40.0), ("Japanese", 40.0), ("Mexican", 15.0), ("Thai", 5.0)))
    assertEqualsDouble(got.map(_._2).sum, 100.0, 1e-9)

  test("Q3: exactly 3 rows (k = ceil(30% of 7)), in prep order; a different k would change the count"):
    // delivery mean of the 7 averages = 188 / 7 = 26.857; B, C, A all exceed it, and so would G (4th)
    val got = Q3.run(rows).items.map(t => (t.name, t.prep, t.delivery))
    assertEquals(got, List(("B", 50.0, 35.0), ("C", 45.0, 38.0), ("A", 35.0, 40.0)))

  test("Q1-Q3 on an empty list give empty results"):
    assertEquals(Q1.run(Nil).items, Nil)
    assertEquals(Q2.run(Nil).items, Nil)
    assertEquals(Q3.run(Nil).items, Nil)
