package gitbucket.detectedin

import gitbucket.detectedin.model.DetectedInValues
import org.scalatest.funsuite.AnyFunSuite

import java.util.Date

class DetectedInValuesSpec extends AnyFunSuite {

  private def date(millis: Long): Date = new Date(millis)

  test("normalize trims names and drops empty ones and ones containing a comma") {
    assert(
      DetectedInValues.normalize(Seq(" v1.0.0 ", "", "  ", "v1.1.0", "v1.0.0", "a,b")) ==
        Seq("v1.0.0", "v1.1.0")
    )
  }

  test("collect unions tags and releases when the source is both") {
    val entries = DetectedInValues.collect(
      tags = Seq("v1.0.0" -> date(1000), "v1.1.0" -> date(2000)),
      releases = Seq("v1.1.0" -> date(3000), "v2.0.0" -> date(4000)),
      source = "both"
    )
    assert(entries.map(_.name) == Seq("v1.0.0", "v1.1.0", "v2.0.0"))
    assert(entries.find(_.name == "v1.1.0").exists(e => e.time == date(3000) && e.fromTag && e.fromRelease))
    assert(entries.find(_.name == "v1.0.0").exists(e => e.fromTag && !e.fromRelease))
    assert(entries.find(_.name == "v2.0.0").exists(e => !e.fromTag && e.fromRelease))
  }

  test("collect honours the source") {
    val tags = Seq("v1.0.0" -> date(1000))
    val releases = Seq("v2.0.0" -> date(2000))
    assert(DetectedInValues.collect(tags, releases, "tags").map(_.name) == Seq("v1.0.0"))
    assert(DetectedInValues.collect(tags, releases, "releases").map(_.name) == Seq("v2.0.0"))
  }

  test("order sorts by time or by natural name") {
    val entries = DetectedInValues.collect(
      tags = Seq("v0.9.0" -> date(2000), "v0.10.0" -> date(1000)),
      releases = Nil,
      source = "tags"
    )
    assert(DetectedInValues.order(entries, "newest") == Seq("v0.9.0", "v0.10.0"))
    assert(DetectedInValues.order(entries, "oldest") == Seq("v0.10.0", "v0.9.0"))
    assert(DetectedInValues.order(entries, "name") == Seq("v0.10.0", "v0.9.0"))
  }

  test("merge appends values still used by issues after the offered options") {
    assert(
      DetectedInValues.merge(Seq("v2.0.0", "v1.0.0"), Seq("v0.5.0", "v1.0.0", "v0.4.0")) ==
        Seq("v2.0.0", "v1.0.0", "v0.5.0", "v0.4.0")
    )
  }

  test("merge of empty options keeps the used values") {
    assert(DetectedInValues.merge(Nil, Seq("v1.0.0")) == Seq("v1.0.0"))
  }

  test("compareNatural compares digit chunks numerically") {
    assert(DetectedInValues.compareNatural("0.9.0", "0.10.0") < 0)
    assert(DetectedInValues.compareNatural("v1.2", "v1.10") < 0)
    assert(DetectedInValues.compareNatural("v1.0.0", "v1.0.0") == 0)
    assert(DetectedInValues.compareNatural("release-2", "release-10") < 0)
  }

  test("toConstraints joins the values with commas") {
    assert(DetectedInValues.toConstraints(Seq("v1.0.0", "v2.0.0")) == "v1.0.0,v2.0.0")
  }
}
