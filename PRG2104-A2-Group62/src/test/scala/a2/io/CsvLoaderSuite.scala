package a2.io

import a2.model.*

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Paths}

class CsvLoaderSuite extends munit.FunSuite:
  /** The messy fixture: real rows mixed with deliberately broken ones. */
  private val Fixture = "src/test/resources/fixtures/testcase.csv"
  private val Header = "order_id,customer_id,restaurant_name,cuisine_type,cost_of_the_order," +
    "day_of_the_week,rating,food_preparation_time,delivery_time"

  private def row(line: String) = CsvLoader.parseRow(2, line)

  private def reasonOf(line: String): String = row(line) match
    case Left(ParseError.RowError(_, reason)) => reason
    case other                                => fail(s"expected RowError, got $other")

  test("a valid row parses"):
    assert(row("1,10,Parm,Italian,12.5,Weekday,4,20,25").isRight)

  test("'Not given' rating is valid and becomes None"):
    assertEquals(row("1,10,Parm,Italian,12.5,Weekend,Not given,20,25").map(_.rating), Right(None))

  test("each rule produces a RowError"):
    assert(reasonOf("1,10,Parm").contains("fields"))
    assert(reasonOf("x,10,Parm,Italian,12.5,Weekday,4,20,25").contains("order_id"))
    assert(reasonOf("1,10,Parm,Italian,abc,Weekday,4,20,25").contains("cost"))
    assert(reasonOf("1,10,Parm,Italian,12.5,Weekday,abc,20,25").contains("rating"))
    assert(reasonOf("1,10,Parm,Italian,12.5,Weekday,4,-1,25").contains("preparation"))
    assert(reasonOf("1,10,Parm,Italian,12.5,Weekday,4,20,n/a").contains("delivery"))
    assert(reasonOf("1,10,,Italian,12.5,Weekday,4,20,25").contains("restaurant"))
    assert(reasonOf("1,10,Parm,,12.5,Weekday,4,20,25").contains("cuisine"))
    assert(reasonOf("1,10,Parm,Italian,12.5,Friday,4,20,25").contains("day_of_the_week"))
    assertEquals(CsvLoader.parseRow(7, "bad"),
      Left(ParseError.RowError(7, "expected 9 fields but found 1")))

  test("a quoted comma stays inside one field"):
    val parsed = row("1,10,\"Joe's, Pizza\",Italian,9.99,Weekend,3,15,22")
    assertEquals(parsed.map(_.restaurantName), Right("Joe's, Pizza"))

  test("load counts rejected rows and reports their line numbers"):
    val text = List(Header,
      "1,10,Parm,Italian,12.5,Weekday,4,20,25",
      "",
      "2,11,Parm,Italian,oops,Weekday,4,20,25",
      "3,12,Shake Shack,American,9.0,Weekend,Not given,15,30").mkString("\n")
    val file = Files.createTempFile("messy", ".csv")
    Files.writeString(file, text, StandardCharsets.UTF_8)
    val loaded = CsvLoader.load(file.toString).toOption.get
    assertEquals(loaded.quality, Quality(3, 2, 1))
    assertEquals(loaded.rowErrors.collect { case ParseError.RowError(n, _) => n }, List(4))

  test("a wrong header is fatal"):
    val file = Files.createTempFile("badheader", ".csv")
    Files.writeString(file, "a,b,c\n1,2,3", StandardCharsets.UTF_8)
    assert(CsvLoader.load(file.toString).left.exists(_.isInstanceOf[ParseError.HeaderError]))

  test("a missing file is a FileError"):
    assert(CsvLoader.load("data/does-not-exist.csv").left.exists(_.isInstanceOf[ParseError.FileError]))

  test("testcase.csv gives the exact expected counts and error lines"):
    assert(Files.exists(Paths.get(Fixture)), s"$Fixture not found")
    val loaded = CsvLoader.load(Fixture).toOption.get
    assertEquals(loaded.quality, Quality(16, 5, 11))
    assertEquals(loaded.rowErrors.collect { case ParseError.RowError(n, _) => n },
      List(5, 6, 7, 8, 9, 10, 11, 12, 13, 18))
    assert(loaded.rows.exists(_.restaurantName == "Joe's, Pizza"))