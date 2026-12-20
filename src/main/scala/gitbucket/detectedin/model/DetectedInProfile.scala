package gitbucket.detectedin.model

import gitbucket.core.model.CoreProfile

/** The Slick profile of the plugin: the core tables plus the plugin's own table. */
object DetectedInProfile extends CoreProfile with DetectedInConfigComponent
