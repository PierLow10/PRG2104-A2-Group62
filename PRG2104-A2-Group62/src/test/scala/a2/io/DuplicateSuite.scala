package a2.io

import a2.model.*
import java.nio.file.Files

/** Tests that duplicates are judged by raw CSV text, as the assignment defines them. */
class DuplicateSuite extends munit.FunSuite:

  private val header =
    "order_id,customer_id,restaurant_name,cuisine_type,cost_of_the_order,day_of_the_week,rating,food_preparation_time,delivery_time"

  private def loadLines(lines: String*): Loaded =
    val file = Files.createTempFile("a2-duplicates", ".csv")
    Files.writeString(file, (header +: lines).mkString("\n"))
    val result = CsvLoader.load(file.toString)
    Files.delete(file)
    result match
      case Right(loaded) => loaded
      case Left(error)   => fail(s"unexpected load failure: $error")

  test("a row whose raw text repeats an earlier accepted row is rejected as a duplicate") {
    val row = "1,10,A,Thai,5.0,Weekday,Not given,20,20"
    val loaded = loadLines(row, row)
    // Hand calculation: 2 rows read; the second is identical text, so 1 accepted + 1 rejected
    assertEquals(loaded.quality, Quality(2, 1, 1))
    assertEquals(loaded.rowErrors, List(ParseError.RowError(3, "duplicate")))
  }

  test("two rows that parse to equal records but have different raw text are both accepted") {
    // 5.0 and 5.00 are the same Double, but the CSV text differs, so neither is a duplicate
    val loaded = loadLines("1,10,A,Thai,5.0,Weekday,Not given,20,20", "1,10,A,Thai,5.00,Weekday,Not given,20,20")
    assertEquals(loaded.quality, Quality(2, 2, 0))
    assertEquals(loaded.rowErrors, Nil)
  }

  test("a row that fails to parse is not remembered, so read = accepted + rejected still holds") {
    val loaded = loadLines("x,10,A,Thai,5.0,Weekday,Not given,20,20", "1,10,A,Thai,5.0,Weekday,Not given,20,20")
    assertEquals(loaded.quality.read, loaded.quality.accepted + loaded.quality.rejected)
    assertEquals(loaded.quality, Quality(2, 1, 1))
    assertEquals(loaded.rowErrors.size, loaded.quality.rejected)
  }
