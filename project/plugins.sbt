// scalafmt: { maxColumn = 120, style = defaultWithAlign }

addSbtPlugin("ch.epfl.scala" % "sbt-scalafix"       % "0.14.10")
addSbtPlugin("org.scala-js"  % "sbt-scalajs"        % "1.23.0")
addSbtPlugin("org.scala-js"  % "sbt-jsdependencies" % "1.0.2")

addSbtPlugin("org.scalameta" % "sbt-scalafmt" % "2.6.2")

addSbtPlugin("com.github.sbt" % "sbt-ci-release"      % "1.12.1")
addSbtPlugin("com.github.sbt" % "sbt-pgp"             % "2.4.0")
addSbtPlugin("com.eed3si9n"   % "sbt-assembly"        % "2.5.0")
addSbtPlugin("com.github.sbt" % "sbt-native-packager" % "1.13.0")

addSbtPlugin("org.portable-scala" % "sbt-scalajs-crossproject" % "1.4.0")
addSbtPlugin("io.spray"           % "sbt-revolver"             % "0.10.0")
addSbtPlugin("org.scalameta"      % "sbt-mdoc"                 % "2.10.0")

addSbtPlugin("com.github.sbt" % "sbt-unidoc"  % "0.6.1")
addSbtPlugin("com.github.sbt" % "sbt-ghpages" % "0.10.0")
addSbtPlugin("com.github.sbt" % "sbt-dynver"  % "5.2.0")
//addSbtPlugin("org.wartremover" % "sbt-wartremover" % "3.2.3")
addSbtPlugin("dev.cheleb" % "sbt-fullstack-js" % "0.10.0")
addSbtPlugin("dev.cheleb" % "sbt-plantuml"     % "0.4.3")
// Enforce semantic versioning (binary/source compatibility via MiMa)
addSbtPlugin("ch.epfl.scala" % "sbt-version-policy" % "3.4.0")
