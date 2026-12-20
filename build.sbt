organization := "FOR-Scala.IT"
name := "gitbucket-issue-detected-in-plugin"
version := "0.1.0"
scalaVersion := "2.13.18"
gitbucketVersion := "4.48.0"

scalacOptions := Seq(
  "-deprecation",
  "-language:postfixOps",
  "-opt:l:method",
  "-feature",
  "-Werror",
  "-Wunused:imports",
  "-Wconf:cat=unused&src=twirl/.*:s"
)
scalacOptions ++= {
  scalaBinaryVersion.value match {
    case "2.13" => Seq("-Xsource:3-cross")
    case _      => Nil
  }
}

libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.19" % Test

// The plugin is published with curl (see publish.fish, which is not committed):
// sbt's own publisher does not work against GitHub Packages because the
// registry does not send a WWW-Authenticate challenge.
publishMavenStyle := true
pomIncludeRepository := { _ => false }
