package gitbucket.detectedin.controller

import gitbucket.core.controller.ControllerBase
import gitbucket.core.service.RepositoryService.RepositoryInfo
import gitbucket.core.service.{AccountService, RepositoryService}
import gitbucket.core.util.OwnerAuthenticator
import gitbucket.core.util.Implicits._
import gitbucket.detectedin.model.{DetectedInConfig, DetectedInOrdering, DetectedInSource}
import gitbucket.detectedin.service.DetectedInService

trait DetectedInControllerBase extends ControllerBase {
  self: DetectedInService with AccountService with RepositoryService with OwnerAuthenticator =>

  private def settingsUrl(repository: RepositoryInfo): String =
    s"/${repository.owner}/${repository.name}/settings/detectedin"

  get("/:owner/:repository/settings/detectedin")(ownerOnly { repository =>
    val config = getConfig(repository.owner, repository.name)
      .getOrElse(DetectedInConfig.default(repository.owner, repository.name))
    val managedField = getCustomFields(repository.owner, repository.name).find(_.fieldName == config.fieldName)
    gitbucket.detectedin.html.settings(
      config,
      managedField,
      repository,
      flash.get("info").map(_.toString),
      flash.get("error").map(_.toString)
    )
  })

  post("/:owner/:repository/settings/detectedin")(ownerOnly { repository =>
    val fieldName = params.getOrElse("fieldName", "").trim
    val source = params.getOrElse("source", DetectedInSource.Default.value)
    val ordering = params.getOrElse("ordering", DetectedInOrdering.Default.value)
    if (fieldName.isEmpty) {
      flash.update("error", "The field name must not be empty.")
    } else if (!DetectedInSource.values.exists(_.value == source)) {
      flash.update("error", s"Unknown source: $source")
    } else if (!DetectedInOrdering.values.exists(_.value == ordering)) {
      flash.update("error", s"Unknown ordering: $ordering")
    } else {
      val config = getConfig(repository.owner, repository.name)
        .getOrElse(DetectedInConfig.default(repository.owner, repository.name))
        .copy(
          enabled = params.get("enabled").isDefined,
          fieldName = fieldName,
          source = source,
          ordering = ordering
        )
      saveConfig(config)
      if (config.enabled) {
        flash.update("info", s"Settings saved. ${syncDetectedIn(repository.owner, repository.name).message}")
      } else {
        flash.update("info", "Settings saved.")
      }
    }
    redirect(settingsUrl(repository))
  })

  post("/:owner/:repository/settings/detectedin/sync")(ownerOnly { repository =>
    flash.update("info", syncDetectedIn(repository.owner, repository.name).message)
    redirect(settingsUrl(repository))
  })
}

class DetectedInController
    extends DetectedInControllerBase
    with DetectedInService
    with AccountService
    with RepositoryService
    with OwnerAuthenticator
