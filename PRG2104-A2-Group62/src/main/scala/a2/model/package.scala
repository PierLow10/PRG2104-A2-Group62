package a2.model

/** One immutable record representing a single row in the food-order CSV.
 * Option[Int] represents a missing ("Not given") rating as None. */
final case class OrderRecord(orderId: Int, customerId: Int, restaurantName: String,
                             cuisineType: String, costOfOrder: Double, dayOfWeek: String,
                             rating: Option[Int], foodPrepTime: Int, deliveryTime: Int)

/** Data quality statistics. */
final case class Quality(read: Int, accepted: Int, rejected: Int)

/** Successfully loaded records, their quality statistics, and the reason each bad row was rejected. */
final case class Loaded(rows: List[OrderRecord], quality: Quality, rowErrors: List[ParseError] = Nil)

/** Everything that can go wrong while loading. File and header errors are fatal;
 * a RowError rejects only that row, and the loader carries on with the next one. */
enum ParseError:
  /** The CSV file cannot be opened or is empty. */
  case FileError(message: String)
  /** The actual CSV header does not match the expected header. */
  case HeaderError(expected: List[String], actual: List[String])
  /** One data row is invalid. `rowNumber` is the line number in the file (the header is line 1). */
  case RowError(rowNumber: Int, reason: String)

/** Named result types make it clear what each query returns. */
/** One row of the Q1 ranking.
 * @param name   restaurant name
 * @param amount total order cost for that restaurant */
final case class RestaurantRank(name: String, amount: Double)

/** One row of the Q2 result.
 * @param cuisine cuisine type
 * @param percent that cuisine's share of the grand total cost, as a percentage */
final case class ShareItem(cuisine: String, percent: Double)

/** One row of the Q3 result.
 * @param name     restaurant name
 * @param prep     average food preparation time
 * @param delivery average delivery time */
final case class TimeComparison(name: String, prep: Double, delivery: Double)

/** The shapes an Analysis can return. Q1-Q4 each use one shape, so a new analysis
 * that reuses a shape needs no change here or in the report layer. */
enum AnalysisResult:
  /** An ordered ranking of restaurants by an amount. */
  case Ranking(items: List[RestaurantRank])
  /** Percentage shares per category. */
  case Shares(items: List[ShareItem])
  /** Per-restaurant prep/delivery averages. */
  case TimeComparisons(items: List[TimeComparison])
  /** A single labelled percentage. */
  case Rate(label: String, percent: Double)

/** One analysis result together with the analysis name used as its report section title. */
final case class AnalysisOutput(name: String, result: AnalysisResult)