package a2.analysis

import a2.model.*
import Params.*
import Support.*

/** Q2: Cuisine percentage share of total order cost. */
object Q2 extends Analysis[OrderRecord, AnalysisResult.Shares]:
  /** Section title of this analysis in the report. */
  val name = "Q2"

  /** Returns cuisine percentage shares alphabetically. */
  def run(rows: List[OrderRecord]): AnalysisResult.Shares =
    val cuisineTotals = groupSums[String](_.cuisineType).run(rows)
    val totalCost = cuisineTotals.iterator.map(_._2).sum

    val shares = cuisineTotals.map { case (cuisine, cost) =>
      val percentage =
        if totalCost == 0.0 then 0.0
        else PercentageScale * cost / totalCost
      ShareItem(cuisine, percentage)
    }

    AnalysisResult.Shares(shares.sortBy(_.cuisine))
