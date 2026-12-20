package gitbucket.detectedin.model

/** Per-repository configuration of the managed "Detected in" custom field.
  *
  * @param userName
  *   the owner of the repository
  * @param repositoryName
  *   the name of the repository
  * @param enabled
  *   whether the plugin manages the field for this repository
  * @param fieldName
  *   the name of the managed custom field
  * @param source
  *   where the values come from, see [[DetectedInSource]]
  * @param ordering
  *   how the values are ordered, see [[DetectedInOrdering]]
  * @param lastSyncedAt
  *   when the last synchronisation ran, in epoch milliseconds
  * @param lastError
  *   the last warning or error, if any
  */
case class DetectedInConfig(
  userName: String,
  repositoryName: String,
  enabled: Boolean,
  fieldName: String,
  source: String,
  ordering: String,
  lastSyncedAt: Option[Long],
  lastError: Option[String]
)

object DetectedInConfig {

  /** The default name of the managed custom field. */
  val DefaultFieldName = "Detected in"

  /** A disabled configuration with default values for the given repository. */
  def default(owner: String, repository: String): DetectedInConfig =
    DetectedInConfig(
      userName = owner,
      repositoryName = repository,
      enabled = false,
      fieldName = DefaultFieldName,
      source = DetectedInSource.Default.value,
      ordering = DetectedInOrdering.Default.value,
      lastSyncedAt = None,
      lastError = None
    )
}
