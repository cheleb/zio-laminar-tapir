import sbt._
import sbt.Keys._
import org.portablescala.sbtplatformdeps.PlatformDepsPlugin.autoImport._

object Dependencies {
  object Versions {
    val laminar = "17.2.1"
    val logbackClassic = "1.6.10"
    val webawesome = "3.14.1"
    val tapir = "1.14.5"
    val sttp = "4.2.0"
    val sttpModelCore = "1.9.2"
    val zio = "2.1.28"
    val zioPrelude = "1.0.0-RC49"
  }

  /** Test dependencies (ZIO Test), cross-built for JVM and Scala.js. */
  val testingDependencies = Seq(
    libraryDependencies ++= Seq(
      "dev.zio" %%% "zio-test" % Versions.zio % Test,
      "dev.zio" %%% "zio-test-sbt" % Versions.zio % Test
    ),
    testFrameworks += new TestFramework("zio.test.sbt.ZTestFramework")
  )

  val coreDependencies =
    libraryDependencies ++= Seq(
      "com.softwaremill.sttp.tapir" %%% "tapir-sttp-client4" % Versions.tapir,
      "com.softwaremill.sttp.tapir" %%% "tapir-json-zio" % Versions.tapir,
      "com.softwaremill.sttp.client4" %%% "zio" % Versions.sttp
    )

  val laminarDependencies =
    libraryDependencies ++= Seq(
      "com.raquo" %%% "laminar" % Versions.laminar
    )
  val exampleClientDependencies =
    libraryDependencies ++= Seq(
      "io.github.nguyenyou" %%% "webawesome-laminar" % Versions.webawesome
    )
}
