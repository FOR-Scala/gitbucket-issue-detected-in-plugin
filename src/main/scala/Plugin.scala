import gitbucket.core.controller.Context
import gitbucket.core.plugin.{Link, ReceiveHook}
import gitbucket.core.service.RepositoryService.RepositoryInfo
import gitbucket.detectedin.controller.DetectedInController
import gitbucket.detectedin.hook.DetectedInReceiveHook
import io.github.gitbucket.solidbase.migration.LiquibaseMigration
import io.github.gitbucket.solidbase.model.Version

class Plugin extends gitbucket.core.plugin.Plugin {

  override val pluginId: String = "issue-detected-in"

  override val pluginName: String = "Detected-in Issue Field Plugin"

  override val description: String =
    "Manages a \"Detected in\" issue custom field whose enum values are synchronised from Git tags and GitBucket releases."

  override val versions: List[Version] = List(
    new Version("0.1.0", new LiquibaseMigration("update/gitbucket-issue-detected-in_0.1.xml"))
  )

  override val controllers: Seq[(String, DetectedInController)] = Seq("/*" -> new DetectedInController())

  override val repositorySettingTabs: Seq[(RepositoryInfo, Context) => Option[Link]] =
    Seq((_: RepositoryInfo, _: Context) => Some(Link("detectedin", "Detected in", "settings/detectedin")))

  override val receiveHooks: Seq[ReceiveHook] = Seq(new DetectedInReceiveHook())
}
