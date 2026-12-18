package a2.io

import a2.model.*
import scala.io.*
import scala.util.*

/** IO layer: only this file opens and parses CSV data.
 *
 * Row rejection rules (a row is rejected when any one fails):
 *  1. it does not have exactly [[ColumnCount]] fields;
 *  2. order_id or customer_id is not an integer;
 *  3. cost_of_the_order is not a finite number;
 *  4. rating is neither "Not given" nor an integer in [[MinRating]]..[[MaxRating]];
 *  5. food_preparation_time or delivery_time is not an integer >= [[MinTime]];
 *  6. restaurant_name or cuisine_type is empty;
 *  7. day_of_the_week is not "Weekday" or "Weekend".
 * A row is also rejected as a duplicate when its original CSV text is identical to an earlier accepted row.
 * Keep this list in step with the brief: delete any rule the brief does not state. */
object CsvLoader:
  /** CSV file read when no path is given on the command line. */
  val DefaultCsvPath = "data/dataset.csv"

  /** An unexpected header is fatal because the column positions below would become incorrect. */
  private val ExpectedHeader = List("order_id", "customer_id", "restaurant_name", "cuisine_type",
    "cost_of_the_order", "day_of_the_week", "rating", "food_preparation_time", "delivery_time")

  private val ColumnCount = ExpectedHeader.size
  private val OrderIdCol = 0
  private val CustomerIdCol = 1
  private val RestaurantCol = 2
  private val CuisineCol = 3
  private val CostCol = 4
  private val DayCol = 5
  private val RatingCol = 6
  private val PrepTimeCol = 7
  private val DeliveryTimeCol = 8

  private val NotGivenRating = "Not given"
  private val MinRating = 3
  private val MaxRating = 5
  private val MinTime = 0
  private val Weekday = "Weekday"
  private val Weekend = "Weekend"
  private val ValidDays = Set(Weekday, Weekend)
  /** The header is line 1, so the first data row is line 2. */
  private val FirstDataRowNumber = 2

  /** Unlike String.split(","), this also supports fields containing quoted commas.
   * Two consecutive quote characters inside quotes represent a literal quote. */
  private def split(line: String): List[String] =
    val result = List.newBuilder[String]
    val part = new StringBuilder
    var quoted = false
    var i = 0
    while i < line.length do
      val c = line(i)
      if c == '"' then
        if quoted && i + 1 < line.length && line(i + 1) == '"' then
          part.append('"')
          i += 1
        else quoted = !quoted
      else if c == ',' && !quoted then
        result += part.toString
        part.clear()
      else part.append(c)
      i += 1
    result += part.toString
    result.result().map(_.trim)

  /** Outer Option: is the rating valid? Inner Option: is it present?
   * "Not given" is valid and becomes Some(None). */
  private def parseRating(text: String): Option[Option[Int]] =
    if text.equalsIgnoreCase(NotGivenRating) then Some(None)
    else text.toIntOption.filter(n => n >= MinRating && n <= MaxRating).map(Some(_))

  /** Parses one data row.
   *
   * @param rowNumber the line number in the file, used in the error
   * @param line      the raw CSV line
   * @return Right(record) if every rule passes, otherwise Left(RowError) naming the first rule broken */
  private[io] def parseRow(rowNumber: Int, line: String): Either[ParseError, OrderRecord] =
    val x = split(line)
    def reject(reason: String): ParseError = ParseError.RowError(rowNumber, reason)
    def need[A](column: String, value: Option[A]): Either[ParseError, A] =
      value.toRight(reject(s"invalid $column"))
    def check(ok: Boolean, reason: String): Either[ParseError, Unit] =
      Either.cond(ok, (), reject(reason))

    if x.length != ColumnCount then Left(reject(s"expected $ColumnCount fields but found ${x.length}"))
    else
      for
        id <- need("order_id", x(OrderIdCol).toIntOption)
        customer <- need("customer_id", x(CustomerIdCol).toIntOption)
        cost <- need("cost_of_the_order", x(CostCol).toDoubleOption.filter(_.isFinite))
        rating <- need("rating", parseRating(x(RatingCol)))
        prep <- need("food_preparation_time", x(PrepTimeCol).toIntOption.filter(_ >= MinTime))
        delivery <- need("delivery_time", x(DeliveryTimeCol).toIntOption.filter(_ >= MinTime))
        _ <- check(x(RestaurantCol).nonEmpty, "empty restaurant_name")
        _ <- check(x(CuisineCol).nonEmpty, "empty cuisine_type")
        _ <- check(ValidDays.contains(x(DayCol)), s"day_of_the_week must be $Weekday or $Weekend")
      yield OrderRecord(id, customer, x(RestaurantCol), x(CuisineCol), cost, x(DayCol),
        rating, prep, delivery)

  /** Loads and parses a CSV file.
   * Using closes the file even if reading throws an exception.
   * A bad row is rejected and recorded in rowErrors; it is not a fatal file error. */
  def load(path: String = DefaultCsvPath): Either[ParseError, Loaded] =
    Using(Source.fromFile(path, "UTF-8"))(_.getLines().toList).toEither
      .left.map(e => ParseError.FileError(Option(e.getMessage).getOrElse(e.toString)))
      .flatMap:
        case Nil => Left(ParseError.FileError("CSV file is empty"))
        case header :: lines =>
          val actual = split(header.stripPrefix("\uFEFF"))
          if actual != ExpectedHeader then Left(ParseError.HeaderError(ExpectedHeader, actual))
          else
            val numbered = lines.zipWithIndex.collect:
              case (line, i) if line.trim.nonEmpty => (i + FirstDataRowNumber, line)
            // ai-assisted: #5 (duplicate check by raw text, found in review)
            // Each raw line is remembered only after it parses, so a duplicate is a line whose
            // original text is identical to an earlier accepted line (not merely an equal record).
            val (reversedErrors, reversedAccepted, _) =
              numbered.foldLeft((List.empty[ParseError], List.empty[OrderRecord], Set.empty[String])):
                case ((errors, accepted, seen), (number, line)) =>
                  if seen.contains(line) then
                    (ParseError.RowError(number, "duplicate") :: errors, accepted, seen)
                  else
                    parseRow(number, line) match
                      case Right(record) => (errors, record :: accepted, seen + line)
                      case Left(error)   => (error :: errors, accepted, seen)

            val errors = reversedErrors.reverse
            val accepted = reversedAccepted.reverse
            Right(Loaded(accepted,
              Quality(numbered.size, accepted.size, numbered.size - accepted.size), errors))
