package a2.analysis

/** A reusable list-to-list query.
 * -A lets it accept wider input types; +B lets it return more specific types. */
trait Query[-A, +B]:
  /** Executes the query on an input list. */
  def run(input: List[A]): List[B]

  /** Transforms every output element. */
  def map[C](f: B => C): Query[A, C] =
    (input: List[A]) => run(input).map(f)

  /** Keeps only output elements that satisfy a condition. */
  def filter(pred: B => Boolean): Query[A, B] =
    (input: List[A]) => run(input).filter(pred)

  /** Sends this query's results directly into another query. */
  def andThen[C](next: Query[B, C]): Query[A, C] =
    (input: List[A]) => next.run(run(input))

  /** Groups output elements and combines their values. */
  def groupMapReduce[K, C](key: B => K)(value: B => C)(reduce: (C, C) => C): Query[A, (K, C)] =
    (input: List[A]) => run(input).groupMapReduce(key)(value)(reduce).toList

  /** Sorts output elements using the supplied key. */
  def sortBy[K: Ordering](key: B => K): Query[A, B] =
    (input: List[A]) => run(input).sortBy(key)

  /** Keeps at most the specified number of elements. */
  def take(count: Int): Query[A, B] =
    (input: List[A]) => run(input).take(count)

/** Entry point for building queries. */
object Query:
  /** Identity query: returns the original list. */
  def fromList[A]: Query[A, A] =
    (input: List[A]) => input