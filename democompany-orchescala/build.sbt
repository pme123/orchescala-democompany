// // This file was created with `./helperCompany.scala init` - to reset delete it and run the command.
import sbt.*
import sbt.Keys.*
import Settings.*

ThisBuild / version := projectV
ThisBuild / organization := projectOrg
ThisBuild / versionScheme := Some("early-semver")
ThisBuild / onLoadMessage := loadingMessage
// sbt 2 keeps the build loaded in a server - reload it when `./helper.scala update` changed it
Global / onChangedBuildSource := ReloadOnSourceChanges

lazy val root = (project in file("."))
  .settings(name := projectName, sourcesInBase := false)
  .settings(preventPublication)
  .aggregate(
    domain,
    engine,
    api,
    dmn,
    simulation,
    worker,
    gateway,
    helper
  )

lazy val domain = project
  .in(file("./01-domain"))
  .settings(generalSettings(Some("domain")))
  .settings(publicationSettings)
  .settings(libraryDependencies ++= domainDeps)
  .settings(buildInfoSettings())
  .enablePlugins(BuildInfoPlugin)

lazy val engine = project
  .in(file("./02-engine"))
  .settings(generalSettings(Some("engine")))
  .settings(publicationSettings)
  .settings(libraryDependencies ++= engineDeps)
  .dependsOn(domain)

lazy val api = project
  .in(file("./03-api"))
  .settings(generalSettings(Some("api")))
  .settings(publicationSettings)
  .settings(unitTestSettings)
  .settings(libraryDependencies ++= apiDeps)
  .dependsOn(engine)

lazy val dmn = project
  .in(file("./03-dmn"))
  .settings(generalSettings(Some("dmn")))
  .settings(publicationSettings)
  .settings(libraryDependencies ++= dmnDeps)
  .dependsOn(domain)

lazy val simulation = project
  .in(file("./03-simulation"))
  .settings(generalSettings(Some("simulation")))
  .settings(publicationSettings)
  .settings(libraryDependencies ++= simulationDeps)
  .dependsOn(engine)

lazy val worker = project
  .in(file("./03-worker"))
  .settings(generalSettings(Some("worker")))
  .settings(publicationSettings)
  .settings(unitTestSettings)
  .settings(libraryDependencies ++= workerDeps)
  .dependsOn(engine)

lazy val gateway = project
  .in(file("./04-gateway"))
  .settings(generalSettings(Some("gateway")))
  .settings(publicationSettings)
  .settings(unitTestSettings)
  .settings(zioTestSettings)
  .settings(libraryDependencies ++= gatewayDeps)
  .dependsOn(worker)
  .enablePlugins(JavaAppPackaging)

lazy val helper = project
  .in(file("./04-helper"))
  .settings(generalSettings(Some("helper")))
  .settings(publicationSettings)
  .settings(libraryDependencies ++= helperDeps)
  .dependsOn(api, simulation)

// The documentation site (00-docs/site) as a jar of its own: only the site, under `site/` as on the
// classpath of the gateway, no Scala version in its name. Not part of `root`:
// `./helper.scala publishDocsJar` publishes it with a version of its own, the Orch Studio loads the
// newest one. Its settings are here, not in Settings.scala: `crossPaths` there is the one of the modules.
lazy val docs = project
  .in(file("./00-docs"))
  .settings(publicationSettings)
  .settings(
    name := s"$projectName-docs",
    crossPaths := false,
    autoScalaLibrary := false,
    Compile / unmanagedSourceDirectories := Nil,
    Compile / unmanagedResourceDirectories := Nil,
    Compile / packageSrc / publishArtifact := false,
    Compile / packageDoc / publishArtifact := false,
    Compile / packageBin / mappings := {
      val site = baseDirectory.value / "site"
      val converter = fileConverter.value
      Path
        .allSubpaths(site)
        .filter(_._1.isFile)
        .map { case (file, path) => (converter.toVirtualFile(file.toPath): xsbti.HashedVirtualFileRef) -> s"site/$path" }
        .toSeq
    }
  )
