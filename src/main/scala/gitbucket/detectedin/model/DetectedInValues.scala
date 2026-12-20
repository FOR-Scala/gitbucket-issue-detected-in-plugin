package gitbucket.detectedin.model

import java.util.Date

/** A tag or release name with the information needed to order it.
  *
  * @param name
  *   the tag/release name
  * @param time
  *   the (newest) time associated with the name
  * @param fromTag
  *   whether the name exists as a Git tag
  * @param fromRelease
  *   whether the name exists as a GitBucket release
  */
case class VersionEntry(name: String, time: Date, fromTag: Boolean, fromRelease: Boolean)

/** Pure helpers computing the values of the managed custom field. */
object DetectedInValues {

  /** Trims names and drops empty ones and ones containing a comma (the enum separator). */
  def normalize(names: Seq[String]): Seq[String] =
    names.map(_.trim).filter(name => name.nonEmpty && !name.contains(",")).distinct

  /** Collects the tag and release names selected by `source`, one entry per name. */
  def collect(tags: Seq[(String, Date)], releases: Seq[(String, Date)], source: String): Seq[VersionEntry] = {
    val selected = DetectedInSource.valueOf(source)
    val tagEntries = if (selected == DetectedInSource.Releases) Nil else tags
    val releaseEntries = if (selected == DetectedInSource.Tags) Nil else releases
    normalize(tagEntries.map(_._1) ++ releaseEntries.map(_._1)).flatMap { name =>
      val times = (tagEntries ++ releaseEntries).collect { case (entryName, time) if entryName.trim == name => time }
      if (times.isEmpty) {
        None
      } else {
        Some(
          VersionEntry(
            name,
            time = times.maxBy(_.getTime),
            fromTag = tagEntries.exists(_._1.trim == name),
            fromRelease = releaseEntries.exists(_._1.trim == name)
          )
        )
      }
    }
  }

  /** Orders the collected entries and returns the value names. */
  def order(entries: Seq[VersionEntry], ordering: String): Seq[String] =
    DetectedInOrdering.valueOf(ordering) match {
      case DetectedInOrdering.Oldest =>
        entries.sortWith((a, b) => compareEntries(a, b, ascending = true) < 0).map(_.name)
      case DetectedInOrdering.Name => entries.sortWith((a, b) => compareNatural(a.name, b.name) > 0).map(_.name)
      case _ => entries.sortWith((a, b) => compareEntries(a, b, ascending = false) < 0).map(_.name)
    }

  private def compareEntries(a: VersionEntry, b: VersionEntry, ascending: Boolean): Int = {
    val byTime = a.time.compareTo(b.time)
    val result = if (byTime != 0) byTime else compareNatural(a.name, b.name)
    if (ascending) result else -result
  }

  /** The source values followed by values still used by issues but no longer offered by a source. */
  def merge(options: Seq[String], inUse: Seq[String]): Seq[String] = {
    val normalized = normalize(options)
    normalized ++ normalize(inUse).filterNot(normalized.contains).sortWith((a, b) => compareNatural(a, b) > 0)
  }

  /** Renders the values as GitBucket's comma separated enum constraints. */
  def toConstraints(options: Seq[String]): String = options.mkString(",")

  /** Compares two names chunk by chunk, comparing digit chunks numerically.
    *
    * This makes `0.9.0` sort before `0.10.0`, unlike a plain string comparison.
    */
  def compareNatural(a: String, b: String): Int = {
    val aChunks = chunks(a)
    val bChunks = chunks(b)
    val common = math.min(aChunks.size, bChunks.size)
    var index = 0
    while (index < common) {
      val left = aChunks(index)
      val right = bChunks(index)
      val result =
        if (left.forall(_.isDigit) && right.forall(_.isDigit)) BigInt(left).compare(BigInt(right))
        else left.compareToIgnoreCase(right)
      if (result != 0) return result
      index += 1
    }
    aChunks.size - bChunks.size
  }

  private def chunks(value: String): Seq[String] = "\\d+|\\D+".r.findAllIn(value).toSeq
}
