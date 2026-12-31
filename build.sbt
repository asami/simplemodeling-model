import org.goldenport.cozy.CozyPlugin.autoImport._

val scala3Version = "3.9.0"

lazy val root = project
  .in(file("."))
  .enablePlugins(org.goldenport.cozy.CozyPlugin)
  .settings(
    organization := "org.simplemodeling",
    name := "simplemodeling-model",
    version := "1.0.0",

    scalaVersion := scala3Version,
    Compile / scalacOptions ++= Seq("-release:17", "-deprecation"),
    Compile / javacOptions ++= Seq("--release", "17"),

    cozyGeneratorBackend := "cozy",
    cozyDelegateProjectDir := None,
    cozyDelegateCoursierVersion := Some("1.0.0"),
    cozyGenerationTarget := "library",
    Compile / sourceManaged := target.value / "library-model" / "src_managed" / "main",

    resolvers ++= Seq(
      Resolver.defaultLocal,
      Resolver.mavenLocal,
      "SimpleModeling.org" at "https://www.simplemodeling.org/repository/maven"
    ),

    libraryDependencies ++= Seq(
      // Functional core
      "org.typelevel" %% "cats-core"   % "2.10.0",
      "org.typelevel" %% "cats-free"   % "2.10.0",
      "org.typelevel" %% "cats-effect" % "3.5.4",

      // JSON
      "io.circe" %% "circe-core"    % "0.14.6",
      "io.circe" %% "circe-generic" % "0.14.6",
      "io.circe" %% "circe-parser"  % "0.14.6",

      "org.goldenport" %% "goldenport-core" % "1.0.0",
      // Testing
      "org.scalatest" %% "scalatest" % "3.2.18" % Test,
      "org.scalatestplus" %% "scalacheck-1-17" % "3.2.18.0" % Test,
      "org.scalacheck" %% "scalacheck" % "1.17.1" % Test
    ),

    cozyManifestMetadata ++= Map(
      "component" -> "simplemodeling-model",
      "boundedContext" -> "model",
      "domain" -> "simplemodeling"
    ),

    publishMavenStyle := true,
    Compile / packageDoc / publishArtifact := false,

    publishTo := {
      val repo = sys.env.get("SIMPLEMODELING_MAVEN_LOCAL")
        .map(file)
        .getOrElse(baseDirectory.value / "maven-local")

      Some(
        Resolver.file(
          "local-simplemodeling-maven",
          repo
        )
      )
    }
  )
