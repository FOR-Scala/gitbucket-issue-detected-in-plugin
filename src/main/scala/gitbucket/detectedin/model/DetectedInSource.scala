package gitbucket.detectedin.model

/** Where the values of the managed custom field come from. */
sealed abstract class DetectedInSource(val value: String, val label: String)

object DetectedInSource {

  /** Use tags and releases. */
  case object Both extends DetectedInSource("both", "Tags and releases")

  /** Use Git tags only. */
  case object Tags extends DetectedInSource("tags", "Tags")

  /** Use GitBucket releases only. */
  case object Releases extends DetectedInSource("releases", "Releases")

  /** All selectable sources, in display order. */
  val values: Seq[DetectedInSource] = Seq(Both, Tags, Releases)

  /** The source used when none (or an unknown one) is specified. */
  val Default: DetectedInSource = Both

  /** Resolves a source from its stored value. Unknown values fall back to [[Default]]. */
  def valueOf(value: String): DetectedInSource = values.find(_.value == value).getOrElse(Default)
}

/** How the values of the managed custom field are ordered. */
sealed abstract class DetectedInOrdering(val value: String, val label: String)

object DetectedInOrdering {

  /** Newest tags/releases first. */
  case object Newest extends DetectedInOrdering("newest", "Newest first")

  /** Oldest tags/releases first. */
  case object Oldest extends DetectedInOrdering("oldest", "Oldest first")

  /** Natural name order, latest-looking version first (e.g. 0.10.0 before 0.9.0). */
  case object Name extends DetectedInOrdering("name", "Name (natural order)")

  /** All selectable orderings, in display order. */
  val values: Seq[DetectedInOrdering] = Seq(Newest, Oldest, Name)

  /** The ordering used when none (or an unknown one) is specified. */
  val Default: DetectedInOrdering = Newest

  /** Resolves an ordering from its stored value. Unknown values fall back to [[Default]]. */
  def valueOf(value: String): DetectedInOrdering = values.find(_.value == value).getOrElse(Default)
}
