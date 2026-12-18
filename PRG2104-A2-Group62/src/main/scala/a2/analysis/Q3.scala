package a2.analysis

import a2.model.*
import Params.*
import Support.*

/** Q3: Restaurants in the top P% by preparation average whose delivery average is above the overall mean. */
object Q3 extends Analysis[OrderRecord, AnalysisResult.TimeComparisons]:
  /** Section title of this analysis in the report. */
  val name = "Q3"

  /** Calculate average preparation and delivery times for every restaurant. */
  private def restaurantAverages(rows: List[OrderRecord]): List[TimeComparison] =
    rows.groupBy(_.restaurantName).toList.map { case (restaurant, orders) =>
      TimeComparison(restaurant, mean(orders.map(_.foodPrepTime)), mean(orders.map(_.deliveryTime)))
    }

  /** Calculate the mean of restaurant-level delivery averages. */
  private def deliveryThreshold(averages: List[TimeComparison]): Double =
    if averages.isEmpty then 0.0
    else averages.iterator.map(_.delivery).sum / averages.size

  /** Number of restaurants in the top P%. Integer ceiling avoids floating-point rounding problems. */
  private def topCount(totalRestaurants: Int): Int =
    (PercentCut * totalRestaurants + PercentageScale - 1) / PercentageScale

  /** Takes the top P% by preparation average, then keeps those above the delivery threshold. */
  def run(rows: List[OrderRecord]): AnalysisResult.TimeComparisons =
    val averages = restaurantAverages(rows)
    val threshold = deliveryThreshold(averages)
    val count = topCount(averages.size)

    val preparationRanking =
      topN[TimeComparison, (Double, String)](count) {
        result => (-round2(result.prep), result.name)
      }

    val deliveryFilter =
      Query.fromList[TimeComparison]
        .filter(_.delivery > threshold)

    AnalysisResult.TimeComparisons(
      preparationRanking
        .andThen(deliveryFilter)
        .run(averages))