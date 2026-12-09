ThisBuild / scalaVersion := "3.3.3"

lazy val root = (project in file("."))
  .settings(
    name := "Project_23091754",
    libraryDependencies ++= Seq(
      "org.scalafx" %% "scalafx" % "21.0.0-R32",
      "org.scalikejdbc" %% "scalikejdbc" % "4.3.0",
      "org.apache.derby" % "derby" % "10.14.2.0",
      "ch.qos.logback" % "logback-classic" % "1.4.14"
    ),
    scalacOptions ++= Seq("-Wunused:all", "-Wconf:cat=deprecation:s")
  )
