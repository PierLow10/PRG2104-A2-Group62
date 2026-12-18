package a2.report

import a2.model.*
import java.util.Locale
import java.nio.file.{Files, Paths}
import java.nio.charset.StandardCharsets

/** Formats analysis results and writes the final report.
 * This layer is responsible only for presentation and file output.
 * It does not perform CSV parsing or analytical calculations. */
object ReportFormatter:
  private val OutputPath = "docs/output.txt"

  /** Formats a numeric value to two decimal places. Locale.ROOT ensures consistent decimal formatting. */
  private def formatting(value: Double): String =
    String.format(Locale.ROOT, "%.2f", Double.box(value))

  /** Formats the data quality statistics. */
  private def dataQualityLines(quality: Quality): List[String] =
    List(s"read|${quality.read}",
      s"accepted|${quality.accepted}",
      s"rejected|${quality.rejected}")

  /** Formats one analysis result according to its shape. */
  private def resultLines(result: AnalysisResult): List[String] = result match
    case AnalysisResult.Ranking(items) =>
      items.zipWithIndex.map:
        case (restaurant, index) => s"${index + 1}|${restaurant.name}|${formatting(restaurant.amount)}"
    case AnalysisResult.Shares(items) =>
      items.map(item => s"${item.cuisine}|${formatting(item.percent)}")
    case AnalysisResult.TimeComparisons(items) =>
      items.map(item => s"${item.name}|${formatting(item.prep)}|${formatting(item.delivery)}")
    case AnalysisResult.Rate(label, percent) =>
      List(s"$label|${formatting(percent)}")

  /** Creates the complete report: the data quality section, then one section per analysis.
   *
   * @param loaded  successfully loaded dataset and quality information
   * @param outputs completed analysis results, in report order
   * @return formatted report as a single string */
  def format(loaded: Loaded, outputs: List[AnalysisOutput]): String =
    val lines =
      List("== DATA QUALITY ==") ++ dataQualityLines(loaded.quality) ++
        outputs.flatMap(output => s"== ${output.name} ==" :: resultLines(output.result))
    lines.mkString("\n")

  /** Writes the complete report to docs/output.txt, creating the docs directory if needed. */
  def write(report: String): Unit =
    val path = Paths.get(OutputPath)
    Files.createDirectories(path.getParent)
    Files.writeString(path, report + "\n", StandardCharsets.UTF_8)