package a2.analysis

import a2.model.*

/** The analyses for Group 62, held in one list and run in order. */
object Group62Suite:
  /** Every analysis to run. Adding a fifth = one new file + one entry here. */
  private val all: List[Analysis[OrderRecord, AnalysisResult]] = List(Q1, Q2, Q3, Q4)

  /** Runs every analysis on the same loaded order records. */
  def runAll(rows: List[OrderRecord]): List[AnalysisOutput] =
    all.map(analysis => AnalysisOutput(analysis.name, analysis.run(rows)))