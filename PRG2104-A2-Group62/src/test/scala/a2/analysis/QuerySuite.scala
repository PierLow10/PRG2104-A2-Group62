package a2.analysis

/** D1 tests: the composable Query[-A, +B] API (map, filter, andThen, variance). */
class QuerySuite extends munit.FunSuite:

  private val numbers = List(5, 1, 4, 2, 3)

  test("map transforms every element and keeps the order") {
    val doubled = Query.fromList[Int].map(_ * 2)
    // Hand calculation: 5*2=10, 1*2=2, 4*2=8, 2*2=4, 3*2=6
    assertEquals(doubled.run(numbers), List(10, 2, 8, 4, 6))
  }

  test("filter keeps only elements that satisfy the predicate") {
    val evens = Query.fromList[Int].filter(_ % 2 == 0)
    // Hand calculation: of 5,1,4,2,3 only 4 and 2 are even, in their original order
    assertEquals(evens.run(numbers), List(4, 2))
  }

  test("andThen feeds the output of one query into the next") {
    val toText = Query.fromList[Int].map(_.toString)
    val longOnes = Query.fromList[String].filter(_.length > 1)
    val pipeline = Query.fromList[Int].map(_ * 5).andThen(toText).andThen(longOnes)
    // Hand calculation: *5 gives 25,5,20,10,15; as text, "5" has length 1 and is dropped
    assertEquals(pipeline.run(numbers), List("25", "20", "10", "15"))
  }

  test("a query is reusable and does not change its input") {
    val query = Query.fromList[Int].filter(_ > 2)
    val first = query.run(numbers)
    assertEquals(query.run(numbers), first)
    assertEquals(numbers, List(5, 1, 4, 2, 3))
  }

  test("queries on an empty list return an empty list") {
    val query = Query.fromList[Int].map(_ + 1).filter(_ > 0)
    assertEquals(query.run(Nil), Nil)
  }

  test("contravariance: a Query[Any, B] can be used where Query[String, B] is expected") {
    val size: Query[Any, Int] = Query.fromList[Any].map(_.toString.length)
    val asStringQuery: Query[String, Int] = size
    // Hand calculation: "a".length = 1, "bcd".length = 3
    assertEquals(asStringQuery.run(List("a", "bcd")), List(1, 3))
  }

  test("sortBy and take build a top-N query") {
    val top2 = Query.fromList[Int].sortBy(n => -n).take(2)
    // Hand calculation: sorting by -n gives 5,4,3,2,1; the first 2 are 5 and 4
    assertEquals(top2.run(numbers), List(5, 4))
  }
