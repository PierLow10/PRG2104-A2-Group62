package a2.analysis

import a2.model.*
import Params.*
import Support.*

/** Q1: Top restaurants by total order cost. */
object Q1 extends Analysis[OrderRecord, AnalysisResult.Ranking]:
  /** Section title of this analysis in the report. */
  val name = "Q1"

  /** Returns the top N restaurants, highest total first, ties broken by name. */
  def run(rows: List[OrderRecord]): AnalysisResult.Ranking =
    val ranks =
      groupSums[String](_.restaurantName)
        .map { case (restaurant, amount) => RestaurantRank(restaurant, amount) }
        .run(rows)

    val topRestaurants =
      topN[RestaurantRank, (Double, String)](TopN) { rank =>
        (-round2(rank.amount), rank.name)
      }

    AnalysisResult.Ranking(topRestaurants.run(ranks))
