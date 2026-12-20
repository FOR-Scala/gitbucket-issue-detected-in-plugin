package gitbucket.detectedin.hook

import gitbucket.core.model.Profile.profile.blockingApi._
import gitbucket.core.plugin.ReceiveHook
import gitbucket.core.service.{AccountService, RepositoryService}
import gitbucket.detectedin.service.{DetectedInService, SyncResult}
import org.eclipse.jgit.transport.{ReceiveCommand, ReceivePack}
import org.slf4j.LoggerFactory

/** Re-synchronises the managed field whenever a tag is pushed or deleted. */
class DetectedInReceiveHook extends ReceiveHook with DetectedInService with AccountService with RepositoryService {

  private val logger = LoggerFactory.getLogger(getClass)

  override def postReceive(
    owner: String,
    repository: String,
    receivePack: ReceivePack,
    command: ReceiveCommand,
    pusher: String,
    mergePullRequest: Boolean
  )(implicit session: Session): Unit = {
    if (command.getRefName.startsWith("refs/tags/")) {
      syncDetectedIn(owner, repository) match {
        case SyncResult.Failed(message) => logger.warn(s"Detected-in sync failed for $owner/$repository: $message")
        case _                          => ()
      }
    }
  }
}
