// DO NOT ADJUST. This file is replaced by `./helper.scala update`.
import sbt.*

object ProjectDef {
  val org = "democompany"
  val name = "democompany-cards"
  val version = "0.1.0-SNAPSHOT"

  lazy val democompanyServicesVersion = "0.1.0-SNAPSHOT"
  lazy val z9naiFinnovaNeoIsVersion = "0.1.0-SNAPSHOT"

  lazy val domainDependencies = Seq(
    "democompany" % "democompany-services-domain" % democompanyServicesVersion,
    "z9nai" % "z9nai-finnovaNeoIs-domain" % z9naiFinnovaNeoIsVersion
  )
  lazy val workerDependencies = Seq(
    "democompany" % "democompany-services-worker" % democompanyServicesVersion,
    "z9nai" % "z9nai-finnovaNeoIs-worker" % z9naiFinnovaNeoIsVersion
  )

}