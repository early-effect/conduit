import dev.earlyeffect.specular.{Site, SiteCi, Specular}
import histos.*
import histos.plugin.{BuildServices, NoteKey, NoteText, PluginId, SitePublish}
import zio.*

object build extends HistosBuild:
  def graph =
    val scala3     = scala"3.10.1"
    val zio        = dep"dev.zio::zio:2.1.27"
    val zioTest    = dep"dev.zio::zio-test:2.1.27"
    val zioTestSbt = dep"dev.zio::zio-test-sbt:2.1.27"
    // Specular 0.21.5 pulls TASTy inspector 3.9.0, which cannot read 3.10.1 TASTy.
    val tastyInspector = dep"org.scala-lang::scala3-tasty-inspector:3.10.1".on(Jvm)
    val javaTime       = List(
      dep"io.github.cquiroz::scala-java-time:2.11.0".on(Js, Native),
      dep"io.github.cquiroz::scala-java-time-tzdb:2.11.0".on(Js, Native),
    )

    val ship = Ship("conduit")
    val core = ship
      .parent(Jvm, Js, Native)(scala3)
      .in(path"core")
      .clang(ClangMajor(21))
      .nativeVersion(NativeVersion("0.5.13"))
      .description(pom"A ZIO-based library for building event-driven systems")
      .libraryDependencies((zio :: dep"dev.zio::zio-streams:2.1.27" :: javaTime)*)
      .testDependencies(zioTest, zioTestSbt)
      .scalac(ScalacFlag.Deprecation, ScalacFlag.UnusedAll, ScalacFlag.Feature)

    val example = module("example", Jvm, Js, Native)(scala3)
      .dependsOn(core)
      .clang(ClangMajor(21))
      .nativeVersion(NativeVersion("0.5.13"))
      .main(MainClass("example.MyApp"))
      .scalac(ScalacFlag.Deprecation, ScalacFlag.UnusedAll, ScalacFlag.Feature)

    val mermoid       = dep"rocks.earlyeffect::mermoid-ascent:0.2.0"
    val ascent        = dep"rocks.earlyeffect::ascent-core:0.10.2"
    val ascentCss     = dep"rocks.earlyeffect::ascent-css:0.10.2"
    val ascentJs      = dep"rocks.earlyeffect::ascent-js:0.11.1"
    val ascentHtml    = dep"rocks.earlyeffect::ascent-html:0.10.1"
    val ascentConduit = dep"rocks.earlyeffect::ascent-conduit:0.10.0"
      .excluding(organization"io.github.russwyte", artifact"conduit_3")
      .excluding(organization"io.github.russwyte", artifact"conduit_sjs1_3")
      .excluding(organization"io.github.russwyte", artifact"conduit_native0.5_3")
      .excluding(organization"rocks.earlyeffect", artifact"conduit_3")
      .excluding(organization"rocks.earlyeffect", artifact"conduit_sjs1_3")
      .excluding(organization"rocks.earlyeffect", artifact"conduit_native0.5_3")

    val docs = module("docs", Jvm, Js)(scala3)
      .dependsOn(core)
      .libraryDependencies(
        zio,
        mermoid,
        ascent,
        ascentCss,
        ascentJs.on(Js),
        ascentConduit,
        ascentHtml.on(Jvm),
        dep"rocks.earlyeffect::specular-core:0.21.5",
        dep"rocks.earlyeffect::specular-site:0.21.5".on(Jvm),
        dep"rocks.earlyeffect::early-effect-docs-theme:0.21.5".on(Jvm),
        tastyInspector,
        dep"io.github.cquiroz::scala-java-time:2.11.0".on(Js),
        dep"io.github.cquiroz::scala-java-time-tzdb:2.11.0".on(Js),
      )
      .testDependencies(
        dep"rocks.earlyeffect::specular-zio-test:0.21.5".on(Jvm),
        tastyInspector,
        zioTest.on(Jvm),
        zioTestSbt.on(Jvm),
      )
      .jsModule(JsModuleKind.ESModule)
      .main(MainClass("conduit.docs.ClientMain"))
      .runPlatform(Js)
      .scalac(
        ScalacFlag.Deprecation,
        ScalacFlag.UnusedAll,
        ScalacFlag.Feature,
        ScalacFlag.ImplicitConversions,
      )
      .note(PluginId("dev.earlyeffect.specular"), NoteKey("library"), NoteText("0.1.0"))

    val library = ship.next(0, 1, 0)(core)

    Projects
      .organization(organization"rocks.earlyeffect")
      .organizationName(pom"Early Effect")
      .organizationHomepage(MetadataUri("https://www.earlyeffect.rocks"))
      .versionScheme(VersionScheme.EarlySemver)
      .license(License(license"Apache-2.0", MetadataUri("https://www.apache.org/licenses/LICENSE-2.0.txt")))
      .developer(
        Developer(
          developer"russwyte",
          pom"Russ White",
          histos.supply.Email("356303+russwyte@users.noreply.github.com"),
          MetadataUri("https://github.com/russwyte"),
        )
      )
      .scm(
        Scm(
          MetadataUri("https://github.com/early-effect/conduit"),
          connection"scm:git@github.com:early-effect/conduit.git",
        )
      )
      .description(pom"A ZIO-based library for building event-driven systems")
      .url(MetadataUri("https://github.com/early-effect/conduit"))
      .runnerTools(
        RunnerTools(
          Some(NodeFloor(25)),
          Some(ToolRevision("21.1.8")),
          None,
          jdk = Some(JdkFloor(25)),
        )
      )
      .scalafmt
      .docCheck(
        ships(library),
        core,
        example,
        docs,
      )
  end graph

  override def services =
    BuildServices.default
      .add[Specular](ZLayer.succeed(site) >>> Specular.layer)
      .tasks[Specular](ZLayer.succeed(site) >>> Specular.layer)

  private val site =
    Site
      .forProject("docs", "conduit.docs.BuildSite")
      .basePath("/conduit")
      .docsUrl("https://www.earlyeffect.rocks/conduit")
      .name("conduit")
      .organization("rocks.earlyeffect")
      .title("Conduit")
      .description("ZIO-based unidirectional state management")
      .homepage("https://github.com/early-effect/conduit")
      .artifactKind("library")
      .displayVersion("0.0.7")
      .linkClient
      .preview
      .libraryShip
      .ci(SiteCi.Publish(SitePublish.Automatic))
end build
