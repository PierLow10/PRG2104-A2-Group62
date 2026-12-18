package a2

import a2.analysis.Group62Suite
import a2.io.CsvLoader
import a2.report.ReportFormatter

/** Entry point: connects the input, calculation, and output layers; `sbt "run <file>"`;
 * with no argument reads data/dataset.csv. Prints ONLY the report sections to standard output. */
@main def analyse(args: String*): Unit =
  // Allow a user-provided CSV path, or use the normal dataset path.
  val csvPath = args.headOption
    .map(_.trim)
    .filter(_.nonEmpty)
    .getOrElse(CsvLoader.DefaultCsvPath)

  CsvLoader.load(csvPath) match
    case Left(err) =>
      Console.err.println(s"Reading $csvPath")
      Console.err.println(s"Error: $err")
      sys.exit(1)

    case Right(loaded) =>
      // Every analysis in Group62Suite.all runs on the successfully loaded rows.
      val outputs = Group62Suite.runAll(loaded.rows)
      val report = ReportFormatter.format(loaded, outputs)

      println(report)
      ReportFormatter.write(report)