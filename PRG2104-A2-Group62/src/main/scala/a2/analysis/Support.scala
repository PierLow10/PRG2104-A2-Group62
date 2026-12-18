package a2.analysis

import a2.model.*

/** Group 62 parameters (G = 62). */
private[analysis] object Params:
  private val GroupNumber = 62
  /** Q1: Top-N: 3 + (G mod 5). */
  val TopN: Int = 3 + (GroupNumber % 5)
  /** Q3: percentile cut: 20 + 5 * (G mod 4). */
  val PercentCut: Int = 20 + 5 * (GroupNumber % 4)
  /** Multiplier that turns a fraction into a percentage (also the denominator for integer percent maths). */
  val PercentageScale = 100
  /** Number of decimal places used when rounding for comparisons and ties. */
  val RoundingScale: Int = 2
  /** Rounding rule used together with [[RoundingScale]]: half-up, as in everyday money rounding. */
  val RoundingMode: BigDecimal.RoundingMode.Value = BigDecimal.RoundingMode.HALF_UP

/** Helpers shared by the analyses. */
private[analysis] object Support:
  /** Round to 2 decimal places. */
  def round2(value: Double): Double =
    BigDecimal(value).setScale(Params.RoundingScale, Params.RoundingMode).toDouble

  /** Mean of integer values; 0.0 for an empty list. */
  def mean(values: List[Int]): Double =
    if values.isEmpty then 0.0
    else values.iterator.map(_.toDouble).sum / values.size

  /** Groups records and sums order costs. Shared by Q1 and Q2. */
  def groupSums[K](key: OrderRecord => K): Query[OrderRecord, (K, Double)] =
    Query.fromList[OrderRecord]
      .groupMapReduce(key)(_.costOfOrder)(_ + _)

  /** Sorts and selects the first `count` elements. Shared by Q1 and Q3. */
  def topN[A, K: Ordering](count: Int)(key: A => K): Query[A, A] =
    Query.fromList[A]
      .sortBy(key)
      .take(count)