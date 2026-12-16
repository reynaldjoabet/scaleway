import Dependencies._

ThisBuild / scalaVersion := "3.10.0"
ThisBuild / version      := "0.1.0-SNAPSHOT"

ThisBuild / scalacOptions := Seq(
  "-encoding",
  "UTF-8",
  "-no-indent",
  "-deprecation",
  "-feature",
  "-unchecked",
  // "-Werror",
  // "-Wunused:all",
  "-Wvalue-discard",
  "-Wnonunit-statement",
  "-language:strictEquality",
  "-Xcheck-macros",
  "-Xmax-inlines:64"
)

Global / onChangedBuildSource := ReloadOnSourceChanges

val generatedScalacOptions = Seq(
  "-encoding",
  "UTF-8",
  "-java-output-version:17",
  "-Xmax-inlines:64"
)

val commonSettings = Seq(
  scalacOptions           := generatedScalacOptions,
  openApiModelNamePrefix  := "",
  openApiModelNameSuffix  := "",
  openApiGenerateMetadata := SettingDisabled,
  // Use the module-local config.json
  openApiConfigFile := (baseDirectory.value / "config.json").getPath,
  // Single shared ignore file at modules/, one level above each module dir
  openApiIgnoreFileOverride := (baseDirectory.value.getParentFile / ".openapi-generator-ignore").getPath,
  openApiOutputDir          := (baseDirectory.value / "src/main/scala").getAbsolutePath,
  openApiGenerateModelTests := SettingDisabled,
  openApiGenerateApiTests   := SettingDisabled,
  // Scaleway specs do not pass the generator's validator
  openApiValidateSpec := SettingDisabled,
  // WHY: sbt 2 caches task results, and a cached result must be serializable.
  // java.io.File is not -- sbt accepts only xsbti.{HashedVirtualFileRef,
  // VirtualFileRef, VirtualFile} -- so a plain `generate := openApiGenerate.value`
  // fails the reload outright with "java.io.File and Path are not valid output
  // types for a cached task".
  //
  // HOW: Def.uncached opts this one task out of the cache. (Annotating the key
  // @transient is the other way out.) Opting out is what we want regardless:
  // running it means regenerating.
  generate := Def.uncached {
    openApiGenerate.value
  },
  // The generated sources are checked in and compiled as ordinary sources:
  // compiling (or an IDE build import) never regenerates them, so they are the
  // code the generator wrote when they were committed, whichever generator that
  // was. Regenerate on purpose with `sbt <module>/generate` (the plugin's
  // generator) or the openapi-generator CLI with the module's config.json.
  Compile / unmanagedSourceDirectories := Seq(baseDirectory.value / "src/main/scala"),
  libraryDependencies                 ++=
    Seq(http.sttp.jsoniter, json.jsoniter.circe) ++ json.jsoniter.core
)

def scalewayModule(id: String, spec: String, pkg: String): Project =
  Project(s"scaleway-$id-codegen", file(s"modules/scaleway-$id-codegen"))
    .enablePlugins(OpenApiGeneratorPlugin)
    .settings(commonSettings *)
    .settings(
      name                  := s"scaleway-$id-codegen",
      openApiInputSpec      := (baseDirectory.value / spec).getPath,
      openApiApiPackage     := s"scaleway.$pkg.api",
      openApiModelPackage   := s"scaleway.$pkg.models",
      openApiInvokerPackage := s"scaleway.$pkg"
    )

lazy val autoscaling = scalewayModule("autoscaling", "scaleway.autoscaling.yml", "autoscaling")
lazy val containers  = scalewayModule("containers", "scaleway.containers.yml", "containers")
lazy val iam         = scalewayModule("iam", "scaleway.iam.yml", "iam")
lazy val ipam        = scalewayModule("ipam", "scaleway.ipam.yml", "ipam")
lazy val keyManager  = scalewayModule("key-manager", "scaleway.key_manager.yml", "keymanager")
lazy val mongodb     = scalewayModule("mongodb", "scaleway.mongodb.yml", "mongodb")

lazy val secretManager =
  scalewayModule("secret-manager", "scaleway.secret_manager.yml", "secretmanager")

lazy val vpc        = scalewayModule("vpc", "scaleway.vpc.yml", "vpc")
lazy val vpcGw      = scalewayModule("vpc-gw", "scaleway.vpc_gw.yml", "vpcgw")
lazy val instance   = scalewayModule("instance", "scaleway.instance.yml", "instance")
lazy val kubernetes = scalewayModule("kubernetes", "scaleway.kubernetes.yml", "kubernetes")
lazy val kafka      = scalewayModule("kafka", "scaleway.kafka.yml", "kafka")
lazy val redis      = scalewayModule("redis", "scaleway.redis.yml", "redis")

lazy val serverlessDatabases =
  scalewayModule("serverless-databases", "scaleway.serverless_databases.yml", "serverlessdatabases")

lazy val postgreMysql =
  scalewayModule("postgre-mysql", "scaleway.postgre_mysql.yml", "postgremysql")

lazy val lb     = scalewayModule("lb", "scaleway.lb.zoned.yml", "lb")
lazy val s2sVpn = scalewayModule("s2s-vpn", "scaleway.s2s_vpn.yml", "s2svpn")

lazy val modules: Seq[Project] = Seq(
  autoscaling,
  containers,
  iam,
  ipam,
  keyManager,
  mongodb,
  secretManager,
  vpc,
  vpcGw,
  instance,
  kubernetes,
  kafka,
  redis,
  serverlessDatabases,
  postgreMysql,
  lb,
  s2sVpn
)

lazy val root = (project in file("."))
  .settings(
    name                 := "scaleway",
    semanticdbEnabled    := true,
    libraryDependencies ++= Seq(
      http.sttp.core,
      http.sttp.backends.http4s,
      core.fs2,
      core.catsEffect,
      domain.chimney,
      // config and testing clash with sbt's own imports, hence the qualifier.
      Dependencies.config.pureconfig.core,
      logging.slf4j,
      logging.scribe.core,
      logging.scribe.slf4j,
      logging.scribe.cats,
      Dependencies.testing.munit
    ) ++ http.http4s.core,
    buildInfoKeys    := Seq[BuildInfoKey](name, version, scalaVersion, sbtVersion),
    buildInfoPackage := "scaleway"
  )
  .enablePlugins(BuildInfoPlugin)
  .dependsOn(modules.map(_ % "compile->compile;test->test") *)
  .aggregate(modules.map(m => LocalProject(m.id)) *)

//if(sbtVersion>2.)
// Global / mcpEnabled     := true        // default: false
// Global / mcpDisableInCI := true        // default: true; set false to allow startup in CI/Heroku
// Global / mcpPort        := 5010        // default: 5010
// Global / mcpHost        := "127.0.0.1" // default: loopback only
