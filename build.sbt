import java.nio.charset.StandardCharsets
import org.scalajs.linker.interface.ModuleSplitStyle

import Dependencies._

val dev = sys.env.get("DEV").getOrElse("demo")

val scala3 = "3.9.0"

inThisBuild(
  List(
    scalaVersion := scala3,
    organization := "dev.cheleb",
    homepage := Some(uri("https://github.com/cheleb/")),
    scalacOptions ++= usedScalacOptions,
    fullstackJsModules := "examples",
    fullstackJsProject := exampleClient,
    pgpPublicRing := file("/tmp/public.asc"),
    pgpSecretRing := file("/tmp/secret.asc"),
    pgpPassphrase := sys.env.get("PGP_PASSWORD").map(_.toArray),
    publishTo := {
      val centralSnapshots =
        "https://central.sonatype.com/repository/maven-snapshots/"
      if (isSnapshot.value) Some("central-snapshots" at centralSnapshots)
      else localStaging.value
    },
    versionScheme := Some("early-semver"),
    // Semver enforcement (sbt-version-policy + MiMa), checked against the
    // previous release tag. Declare the intended compatibility level of the
    // next release here, and reset it to BinaryAndSourceCompatible after each
    // release:
    //  - BinaryAndSourceCompatible => next release is a patch (x.y.Z)
    //  - BinaryCompatible          => next release is a minor (x.Y.0)
    //  - None                      => next release is a major (X.0.0)
    versionPolicyIntention := Compatibility.BinaryAndSourceCompatible,
    // Ignore snapshot versions of inter-module dependencies (core -> shared...)
    versionPolicyIgnoredInternalDependencyVersions := Some(
      "^\\d+\\.\\d+\\.\\d+\\+\\d+".r
    ),
    // Tapir does not publish a versionScheme (defaults to strict PVP).
    libraryDependencySchemes += "com.softwaremill.sttp.tapir" % "*" % VersionScheme.EarlySemVer,
    // sttp client4 only declares its versionScheme (early-semver) on core, not on
    // the backend modules such as zio.
    libraryDependencySchemes += "com.softwaremill.sttp.client4" % "*" % VersionScheme.EarlySemVer,
    scmInfo := Some(
      ScmInfo(
        uri("https://github.com/cheleb/zio-laminar-tapir/"),
        "scm:git:git@github.com:cheleb/zio-laminar-tapir.git"
      )
    ),
    developers := List(
      Developer(
        "cheleb",
        "Olivier NOUGUIER",
        "olivier.nouguier@gmail.com",
        uri("https://github.com/cheleb")
      )
    ),
    startYear := Some(2023),
    licenses += (
      "Apache-2.0",
      uri(
        "http://www.apache.org/licenses/LICENSE-2.0"
      )
    ),
    run / fork := true

//    wartremoverErrors ++= Warts.all
  )
)

// Set by sbt-git (via sbt-ghpages) but unused here: the version comes from sbt-dynver.
Global / excludeLintKeys ++= Set(
  git.gitDescribedVersion,
  git.gitUncommittedChanges
)

lazy val root = project
  .in(file("."))
//  .disablePlugins(WartRemover)
  .aggregate(
    docs,
    server,
    client,
    coreJs,
    coreJvm,
    laminar,
    webawesome,
    sharedJs,
    sharedJvm
  )
  .settings(
    publish / skip := true
  )
  .enablePlugins(
    SiteScaladocPlugin,
    SitePreviewPlugin,
    ScalaUnidocPlugin,
    GhpagesPlugin
  )
  .settings(websiteSettings)
  .settings(buildEnvSettings)

lazy val docs = project // new documentation project
  .in(file("zio-laminar-tapir-docs")) // important: it must not be docs/
  .dependsOn(coreJs, coreJvm, laminar, sharedJs, sharedJvm)
  .settings(
    publish / skip := true,
    moduleName := "zio-laminar-tapir-docs",
    // mdoc 2.9.3 no longer excludes com.lihaoyi from scalameta_2.13,
    // which leaks sourcecode_2.13 next to sourcecode_3.
    excludeDependencies += ExclusionRule("com.lihaoyi", "sourcecode_2.13"),
    // ScalaUnidoc / unidoc / unidocProjectFilter := inProjects(
    //   core,
    //   sharedJs,
    //   sharedJvm
    // ),
    ScalaUnidoc / unidoc / target := (LocalRootProject / baseDirectory).value / "website" / "static" / "api",
    cleanFiles += (ScalaUnidoc / unidoc / target).value,
    mdocVariables := Map(
      "VERSION" -> sys.env.getOrElse("VERSION", version.value),
      "ORG" -> organization.value,
      "GITHUB_MASTER" -> "https://github.com/cheleb/zio-laminar-tapir/tree/master"
    )
  )
//  .disablePlugins(WartRemover)
  .enablePlugins(
    MdocPlugin,
//    ScalaUnidocPlugin,
    PlantUMLPlugin
  )
  .settings(
    plantUMLSource := file("docs/_docs"),
    Compile / plantUMLTarget := "mdoc/_assets/images",
    Compile / plantUMLFormats := Seq(PlantUMLPlugin.Formats.SVG),
    // sbt 2 requires generated resources to live in a managed directory.
    Compile / managedResourceDirectories += mdocOut.value / "_assets" / "images"
  )
  .settings(
    libraryDependencies += "ch.qos.logback" % "logback-classic" % Versions.logbackClassic
  )

lazy val server = project
  .dependsOn(coreJvm, sharedJvm)
  .in(file("modules/server"))
  .settings(name := "zio-tapir-server")
  .settings(
    libraryDependencies ++= Seq(
      "com.softwaremill.sttp.tapir" %% "tapir-zio" % Versions.tapir
    )
  )
  .settings(testingDependencies)
  .settings(
    run / fork := true
  )

lazy val client = project
  .dependsOn(coreJvm, sharedJvm)
  .in(file("modules/client"))
  .settings(name := "zio-tapir-client")
  .settings(
    libraryDependencies ++= Seq(
      "com.softwaremill.sttp.tapir" %% "tapir-zio" % Versions.tapir
    )
  )
  .settings(testingDependencies)
  .settings(
    run / fork := true
  )

val usedScalacOptions = Seq(
  "-encoding",
  "utf8",
  "-unchecked",
  "-language:higherKinds",
  "-language:implicitConversions",
  "-deprecation",
  "-feature",
  "-Werror",
  "-Wunused:all",
  "-Wunused:imports"
)

lazy val shared = crossProject(JSPlatform, JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("modules/shared"))
  .settings(
    name := "zio-tapir-shared"
  )
  .settings(
    libraryDependencies ++= Seq(
      "dev.zio" %% "zio" % Versions.zio,
      "dev.zio" %% "zio-prelude" % Versions.zioPrelude,
      "com.softwaremill.sttp.model" %% "core" % Versions.sttpModelCore
    )
  )
  .settings(testingDependencies)
  .jsSettings(jsVersionPolicySettings)

lazy val sharedJvm = shared.jvm
lazy val sharedJs = shared.js

lazy val core = crossProject(JSPlatform, JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("modules/core"))
  .settings(
    name := "zio-tapir-core"
  )
  .dependsOn(shared)
  .settings(scalacOptions ++= usedScalacOptions)
  .settings(
    coreDependencies
  )
  .settings(testingDependencies)
  .jsSettings(jsVersionPolicySettings)

lazy val coreJvm = core.jvm
lazy val coreJs = core.js

lazy val laminar = scalajsProject("laminar")
  .dependsOn(coreJs)
  .settings(
    name := "zio-tapir-laminar"
  )
  .settings(
    laminarDependencies
  )
  .settings(testingDependencies)
  .settings(scalacOptions ++= usedScalacOptions)

lazy val webawesome = scalajsProject("webawesome")
  .settings(
    name := "zio-tapir-laminar-webawesome"
  )
  .dependsOn(laminar)
  .settings(
    exampleClientDependencies
  )

lazy val exampleShared = crossProject(JSPlatform, JVMPlatform)
  .crossType(CrossType.Pure)
  .in(file("examples/shared"))
  .dependsOn(shared)
  .settings(
    name := "zio-tapir-laminar-example-shared"
  )
  .settings(
    libraryDependencies ++= Seq(
      "dev.zio" %% "zio" % Versions.zio,
      "com.softwaremill.sttp.model" %% "core" % Versions.sttpModelCore,
      "com.softwaremill.sttp.tapir" %% "tapir-zio" % Versions.tapir,
      "com.softwaremill.sttp.tapir" %% "tapir-json-zio" % Versions.tapir
    )
  )

lazy val exampleSharedJvm = exampleShared.jvm
lazy val exampleSharedJs = exampleShared.js

lazy val exampleServer = project
  .in(file("examples/server"))
  .settings(
    name := "zio-tapir-laminar-example-server"
  )
  .dependsOn(exampleSharedJvm, server, client, coreJvm)
  .settings(
    libraryDependencies ++= Seq(
      "dev.zio" %% "zio" % Versions.zio,
      "com.softwaremill.sttp.tapir" %% "tapir-zio-http-server" % Versions.tapir
    )
  )
  // End-to-end tests: start the example server and call it through the client.
  .settings(testingDependencies)
  .settings(
    Test / fork := true,
    publish / skip := true
  )

lazy val exampleClient = scalajsExampleProject("client")
  .enablePlugins(FullstackPlugin)
  .settings(
    scalaJSUseMainModuleInitializer := true,
    scalaJSLinkerConfig ~= { config =>
      config
        .withModuleKind(ModuleKind.ESModule)
        .withSourceMap(false)
        .withModuleSplitStyle(ModuleSplitStyle.SmallestModules)
    },
    // sbt 2 links into <root>/target/out, from where Vite can not resolve the
    // npm imports: keep the output next to examples/client/node_modules.
    Compile / fastLinkJS / scalaJSLinkerOutputDirectory := baseDirectory.value / "target" / "client-fastopt",
    Compile / fullLinkJS / scalaJSLinkerOutputDirectory := baseDirectory.value / "target" / "client-opt"
  )
  .settings(scalacOptions ++= usedScalacOptions)
  .dependsOn(coreJs, webawesome, exampleSharedJs)
  .settings(
    publish / skip := true
  )

// sbt-version-policy 3.4.0 ignores the sbt 2 platform suffix (_sjs1), so it would
// look up the JVM artifacts of the Scala.js modules, or none at all.
// All modules are released together: take the previous version from the JVM side.
lazy val jsVersionPolicySettings: Seq[Setting[?]] = Seq(
  versionPolicyPreviousVersions := (LocalProject("sharedJVM") / versionPolicyPreviousVersions).value,
  versionPolicyPreviousArtifacts := mimaPreviousArtifacts.value.toSeq
    .map(m => m.withName(s"${m.name}_sjs1"))
)

def scalajsProject(projectId: String): Project =
  Project(
    id = projectId,
    base = file(s"modules/$projectId")
  )
    .enablePlugins(ScalaJSPlugin)
    .settings(
      scalacOptions := Seq(
        "-scalajs"
      )
    )
    .settings(jsVersionPolicySettings)

/** Helper to create example projects with the same settings, but different base
  * directories.
  *
  * prepended project.id with "sample-" to avoid conflicts with the main
  * modules, and to make it clear that these are example projects.
  *
  * @param projectId
  * @return
  */
def scalajsExampleProject(projectId: String): Project =
  Project(
    id = s"sample-$projectId",
    base = file(s"examples/$projectId")
  )
    .enablePlugins(ScalaJSPlugin)
    .settings(
      scalacOptions := Seq(
        "-scalajs"
      )
    )

lazy val currentYear: String =
  java.util.Calendar.getInstance().get(java.util.Calendar.YEAR).toString

// sbt 2 applies bare settings to every subproject: these are for the root only.
lazy val websiteSettings: Seq[Setting[?]] = Seq(
  ScalaUnidoc / siteSubdirName := "",
  addMappingsToSiteDir(
    ScalaUnidoc / packageDoc / mappings,
    ScalaUnidoc / siteSubdirName
  ),
  git.remoteRepo := "git@github.com:cheleb/zio-laminar-tapir.git",
  ghpagesNoJekyll := true,
  Compile / doc / scalacOptions ++= Seq(
    "-siteroot",
    (docs / mdocOut).value.getPath,
    "-groups",
    "-project-version",
    sys.env.getOrElse("VERSION", version.value),
    "-revision",
    version.value,
    "-project-footer",
    s"Copyright (c) 2025-$currentYear, Olivier NOUGUIER",
    "-social-links:github::https://github.com/cheleb/zio-laminar-tapir,twitter::https://twitter.com/oNouguier,linkedIn::https://www.linkedin.com/in/olivier-nouguier::linkedin-day.png::linkedin-night.png,bluesky::https://bsky.app/profile/onouguier.bsky.social::bluesky-day.svg::bluesky-night.jpg",
    "-Ygenerate-inkuire",
    "-skip-by-regex:demo\\..*",
    "-skip-by-regex:facades\\..*",
    "-snippet-compiler:compile"
  )
) ++ addCommandAlias("website", "docs/mdoc; makeSite")

lazy val buildEnvSettings: Seq[Setting[?]] = Seq(Global / onLoad := {

  val buildEnvShPath = sys.env.get("BUILD_ENV_SH_PATH")
  buildEnvShPath.foreach { path =>
    val outputFile = Path(path).asFile
    println(s"🍺 Generating build-env.sh at $outputFile")

    val SCALA_VERSION = (exampleClient / scalaVersion).value

    val MAIN_JS_PATH =
      (exampleClient / Compile / fastLinkJS / scalaJSLinkerOutputDirectory).value / "main.js"

    val NPM_DEV_PATH =
      root.base.getAbsoluteFile / "target" / "npm-dev-server-running.marker"

    IO.writeLines(
      outputFile,
      s"""  
  |# Generated file see build.sbt
  |SCALA_VERSION="$SCALA_VERSION"
  |# Marker file to indicate that npm dev server has been started
  |MAIN_JS_PATH="${MAIN_JS_PATH}"
  |# Marker file to indicate that npm dev server has been started
  |NPM_DEV_PATH="${NPM_DEV_PATH}"
  |""".stripMargin.split("\n").toList,
      StandardCharsets.UTF_8
    )
  }
  (Global / onLoad).value
})
