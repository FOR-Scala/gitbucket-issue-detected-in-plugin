package gitbucket.detectedin.model

import gitbucket.core.model.Profile

/** The `DETECTED_IN_CONFIG` table, defined like the GitBucket core tables. */
trait DetectedInConfigComponent { self: Profile =>
  import profile.api._

  lazy val DetectedInConfigs = TableQuery[DetectedInConfigs]

  class DetectedInConfigs(tag: Tag) extends Table[DetectedInConfig](tag, "DETECTED_IN_CONFIG") {
    val userName = column[String]("USER_NAME", O.PrimaryKey)
    val repositoryName = column[String]("REPOSITORY_NAME", O.PrimaryKey)
    val enabled = column[Boolean]("ENABLED")
    val fieldName = column[String]("FIELD_NAME")
    val source = column[String]("SOURCE")
    val ordering = column[String]("ORDERING")
    val lastSyncedAt = column[Option[Long]]("LAST_SYNCED_AT")
    val lastError = column[Option[String]]("LAST_ERROR")

    def * = (userName, repositoryName, enabled, fieldName, source, ordering, lastSyncedAt, lastError)
      .<>((DetectedInConfig.apply _).tupled, DetectedInConfig.unapply)

    def byRepository(owner: String, repository: String) =
      (userName === owner.bind) && (repositoryName === repository.bind)
  }
}
