import histos.*
import histos.plugin.*

object plugins extends HistosPlugins:
  override def resolvers =
    PluginResolvers.Listed(
      List(
        Resolver.Maven(RepositoryUrl("https://central.sonatype.com/repository/maven-snapshots/")),
        Resolver.Central,
      )
    )

  // The published 0.0.x adapters cannot load on Histos 0.7.3: 0.0.1 has no version
  // marker and 0.0.2 has no rebuild recipe. The snapshot ships both.
  def sources =
    PluginCatalog(
      PluginSources
        .ship(dep"rocks.earlyeffect::specular-histos:0.1.0-SNAPSHOT")
        .link(LinkStrategy.BinaryOrSource)
    )
end plugins
