package a2.analysis

/** D1 tests for the composable Query[-A, +B] API. */
class QuerySpec extends munit.FunSuite:
  test("map transforms every element"):
    assertEquals(Query.fromList[Int].map(_ * 2).run(List(1, 2, 3)), List(2, 4, 6))

  test("filter keeps only matching elements"):
    assertEquals(Query.fromList[Int].filter(_ % 2 == 0).run(List(1, 2, 3, 4)), List(2, 4))

  test("andThen feeds one query's output into the next"):
    val plusOne = Query.fromList[Int].map(_ + 1)
    val evens = Query.fromList[Int].filter(_ % 2 == 0)
    assertEquals(plusOne.andThen(evens).run(List(1, 2, 3, 4)), List(2, 4))

  test("sortBy, take and groupMapReduce compose"):
    val top2 = Query.fromList[Int].sortBy(n => -n).take(2)
    assertEquals(top2.run(List(3, 9, 1, 7)), List(9, 7))
    val sums = Query.fromList[String].groupMapReduce(_.length)(_.length)(_ + _)
    assertEquals(sums.run(List("a", "b", "cc")).toMap, Map(1 -> 2, 2 -> 2))

  test("contravariance: a Query for a wider input type works where a narrower one is expected"):
    def lengthsOfStrings(q: Query[String, Int]): List[Int] = q.run(List("a", "bb"))
    val wider: Query[CharSequence, Int] = Query.fromList[CharSequence].map(_.length)
    assertEquals(lengthsOfStrings(wider), List(1, 2))   // String <: CharSequence, so Query[CharSequence, _] <: Query[String, _]

  test("covariance: a Query with a specific output works where a more general one is expected"):
    val ints: Query[Int, Int] = Query.fromList[Int]
    val asAny: Query[Int, Any] = ints
    assertEquals(asAny.run(List(1, 2)), List(1, 2))
