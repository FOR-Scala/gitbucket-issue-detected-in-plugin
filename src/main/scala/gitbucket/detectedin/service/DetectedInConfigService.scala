package gitbucket.detectedin.service

import gitbucket.detectedin.model.DetectedInConfig
import gitbucket.detectedin.model.DetectedInProfile._
import gitbucket.detectedin.model.DetectedInProfile.profile.blockingApi._

/** Reads and writes the per-repository configuration of the plugin. */
trait DetectedInConfigService {

  def getConfig(owner: String, repository: String)(implicit s: Session): Option[DetectedInConfig] =
    DetectedInConfigs.filter(_.byRepository(owner, repository)).firstOption

  /** Inserts a new configuration or updates the editable columns of an existing one. */
  def saveConfig(config: DetectedInConfig)(implicit s: Session): Unit = {
    val query = DetectedInConfigs.filter(_.byRepository(config.userName, config.repositoryName))
    if (query.firstOption.isDefined) {
      query
        .map(t => (t.enabled, t.fieldName, t.source, t.ordering))
        .update((config.enabled, config.fieldName, config.source, config.ordering))
    } else {
      DetectedInConfigs.insert(config)
    }
  }

  /** Records the outcome of a synchronisation. */
  def updateSyncStatus(
    owner: String,
    repository: String,
    lastSyncedAt: Option[Long],
    lastError: Option[String]
  )(implicit s: Session): Unit = {
    DetectedInConfigs
      .filter(_.byRepository(owner, repository))
      .map(t => (t.lastSyncedAt, t.lastError))
      .update((lastSyncedAt, lastError))
    ()
  }
}
