package a2.analysis

import a2.model.*
import Params.*

/** Q4: Percentage of customers who ordered in more than one period (Weekday and Weekend). */
object Q4 extends Analysis[OrderRecord, AnalysisResult.Rate]:
  /** Section title of this analysis in the report. */
  val name = "Q4"
  private val Label = "repeat_rate"

  /** Returns the percentage of customers who ordered in more than one period. */
  def run(rows: List[OrderRecord]): AnalysisResult.Rate =
    val daysByCustomer =
      Query.fromList[OrderRecord]
        .groupMapReduce(_.customerId)(row => Set(row.dayOfWeek))((first, second) => first ++ second)
        .run(rows)

    // A repeat customer appears in more than one distinct period.
    val repeatCustomers = daysByCustomer.count { case (_, days) => days.size > 1 }

    val percent =
      if daysByCustomer.isEmpty then 0.0
      else PercentageScale.toDouble * repeatCustomers / daysByCustomer.size
    AnalysisResult.Rate(Label, percent)