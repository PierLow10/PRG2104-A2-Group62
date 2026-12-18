package a2

import a2.analysis.Group62Suite
import a2.model.*

class SuiteSpec extends munit.FunSuite:
  private def order(id: Int, customer: Int, restaurant: String, day: String) =
    OrderRecord(id, customer, restaurant, "Italian", 10.0, day, None, 20, 25)

  private def q4Percent(rows: List[OrderRecord]): Double =
    Group62Suite.runAll(rows).last.result match
      case AnalysisResult.Rate(_, percent) => percent
      case other                           => fail(s"unexpected $other")

  test("runAll runs every analysis in order, one output each"):
    val outputs = Group62Suite.runAll(List(order(1, 1, "A", "Weekday"), order(2, 1, "A", "Weekend")))
    assertEquals(outputs.map(_.name), List("Q1", "Q2", "Q3", "Q4"))

  test("Q4 counts a customer who ordered in both periods"):
    val rows = List(order(1, 1, "A", "Weekday"), order(2, 1, "A", "Weekend"), order(3, 2, "A", "Weekday"))
    assertEqualsDouble(q4Percent(rows), 50.0, 0.001)

  test("Q4 is 0 when no customer ordered in both periods"):
    val rows = List(order(1, 1, "A", "Weekday"), order(2, 1, "A", "Weekday"), order(3, 2, "A", "Weekend"))
    assertEqualsDouble(q4Percent(rows), 0.0, 0.001)

  test("Q4 is 0 for no rows, without dividing by zero"):
    assertEqualsDouble(q4Percent(Nil), 0.0, 0.001)
