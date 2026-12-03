package conduit.docs

import earlyeffect.docs.EarlyEffectTheme
import specular.site.*
import zio.*

import java.nio.file.Path

/** Docs-as-tests site builder (JVM Test classpath; the Specular Histos task forks it). */
object BuildSite extends DocsSite:

  def pages = DocPages.all

  override def site(settings: DocsSettings): SiteModel =
    val m       = settings.meta
    val branded = EarlyEffectTheme.brand(super.site(settings))
    branded.copy(
      clientScript = Some("assets/client.js"),
      summaryMarkdown = Some(
        """Actions go in, a handler returns the next model, and a listener runs only when FastEq says its slice changed.

The dispatch loop and a running counter are on [Overview](overview.html).
"""
      ),
      installSnippets = Vector(
        ArtifactKind.defaultInstall(m, ArtifactKind.Library),
        CodeSnippet(
          "Scala.js / Native",
          s"""libraryDependencies += "${m.organization}" %%% "${m.name}" % "${m.docsVersion}"""",
        ),
      ),
      brand = Some(
        Brand(
          name = m.displayTitle,
          links = Vector(EarlyEffectTheme.github("https://github.com/early-effect/conduit")),
        )
      ),
    )

  override def layers: ZLayer[Any, Nothing, SiteBuilder] =
    EarlyEffectTheme.layers

  override def afterBuild(out: Path, result: SiteOutput): IO[SiteError, Unit] =
    val _ = result
    EarlyEffectTheme.writeLogo(out)
end BuildSite
