package a2.analysis

/** An independent analysis that runs on a shared input list and returns a result of type B.
 * -A: accepts any supertype of its input record. +B: Analysis[A, Ranking] can be used
 * wherever Analysis[A, AnalysisResult] is expected, which is what lets one list hold all analyses.
 * To add an analysis: create one file with an object extending this trait, then add it to Group62Suite.all. */
trait Analysis[-A, +B]:
  /** Section title used in the report, e.g. "Q1". */
  def name: String
  /** Executes the analysis on the supplied records. */
  def run(rows: List[A]): B