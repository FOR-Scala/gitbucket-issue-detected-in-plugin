package gitbucket.detectedin.service

import gitbucket.core.model.Profile._
import gitbucket.core.model.Profile.profile.blockingApi._
import gitbucket.core.service.{AccountService, CustomFieldsService, ReleaseService, RepositoryService}
import gitbucket.core.util.JGitUtil
import gitbucket.detectedin.model.DetectedInValues

import scala.util.control.NonFatal

/** The outcome of a synchronisation. */
sealed trait SyncResult {

  /** A message suitable for a flash message or a log line. */
  def message: String
}

object SyncResult {
  case object NotConfigured extends SyncResult {
    override val message = "The Detected-in field is not configured for this repository."
  }
  case object Disabled extends SyncResult {
    override val message = "The Detected-in field is disabled for this repository."
  }
  case class Created(count: Int) extends SyncResult {
    override val message = s"Created the field with $count values."
  }
  case class Updated(count: Int) extends SyncResult {
    override val message = s"Updated the field to $count values."
  }
  case class Unchanged(count: Int) extends SyncResult {
    override val message = s"The field is up to date ($count values)."
  }
  case class Warned(override val message: String) extends SyncResult
  case class Failed(override val message: String) extends SyncResult
}

/** Creates and updates the managed enum custom field from tags and releases. */
trait DetectedInService extends DetectedInConfigService with CustomFieldsService with ReleaseService {
  self: AccountService & RepositoryService =>

  /** Synchronises the managed custom field of the repository, if it is enabled.
    *
    * Values that are no longer offered by a tag or release are kept as long as an issue still uses them.
    */
  def syncDetectedIn(owner: String, repository: String)(implicit s: Session): SyncResult =
    getConfig(owner, repository) match {
      case None                            => SyncResult.NotConfigured
      case Some(config) if !config.enabled => SyncResult.Disabled
      case Some(config)                    =>
        try {
          getCustomFields(owner, repository).find(_.fieldName == config.fieldName) match {
            case Some(field) if field.fieldType != "enum" =>
              val message = s"""The custom field "${config.fieldName}" exists but is not an enum field."""
              updateSyncStatus(owner, repository, None, Some(message))
              SyncResult.Failed(message)
            case field =>
              val entries = DetectedInValues.collect(
                JGitUtil.getRepositoryInfo(owner, repository).tags.map(tag => tag.name -> tag.time),
                getReleases(owner, repository).map(release => release.tag -> release.updatedDate),
                config.source
              )
              val options = DetectedInValues.order(entries, config.ordering)
              val inUse = field.map(f => valuesInUse(owner, repository, f.fieldId)).getOrElse(Nil)
              val merged = DetectedInValues.merge(options, inUse)
              if (merged.isEmpty) {
                val message = "No tags or releases were found; existing values were kept."
                updateSyncStatus(owner, repository, Some(System.currentTimeMillis()), Some(message))
                SyncResult.Warned(message)
              } else {
                val constraints = DetectedInValues.toConstraints(merged)
                field match {
                  case Some(f) =>
                    if (
                      f.constraints != Some(constraints) || !f.enableForIssues || f.enableForPullRequests ||
                      f.fieldName != config.fieldName
                    ) {
                      updateCustomField(
                        owner,
                        repository,
                        f.fieldId,
                        config.fieldName,
                        "enum",
                        Some(constraints),
                        enableForIssues = true,
                        enableForPullRequests = false
                      )
                      updateSyncStatus(owner, repository, Some(System.currentTimeMillis()), None)
                      SyncResult.Updated(merged.size)
                    } else {
                      updateSyncStatus(owner, repository, Some(System.currentTimeMillis()), None)
                      SyncResult.Unchanged(merged.size)
                    }
                  case None =>
                    createCustomField(
                      owner,
                      repository,
                      config.fieldName,
                      "enum",
                      Some(constraints),
                      enableForIssues = true,
                      enableForPullRequests = false
                    )
                    updateSyncStatus(owner, repository, Some(System.currentTimeMillis()), None)
                    SyncResult.Created(merged.size)
                }
              }
          }
        } catch {
          case NonFatal(e) =>
            val message = Option(e.getMessage).getOrElse(e.getClass.getName)
            try updateSyncStatus(owner, repository, None, Some(message))
            catch { case NonFatal(_) => () }
            SyncResult.Failed(message)
        }
    }

  /** The values of the field that are stored on issues. */
  private def valuesInUse(owner: String, repository: String, fieldId: Int)(implicit s: Session): Seq[String] =
    IssueCustomFields
      .filter(t => t.userName === owner.bind && t.repositoryName === repository.bind && t.fieldId === fieldId.bind)
      .map(_.value)
      .list
      .distinct
}
