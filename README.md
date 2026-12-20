# GitBucket Detected-in Issue Field Plugin

[![build](https://github.com/FOR-Scala/gitbucket-issue-detected-in-plugin/actions/workflows/build.yml/badge.svg)](https://github.com/FOR-Scala/gitbucket-issue-detected-in-plugin/actions/workflows/build.yml)

Manages a **"Detected in"** custom field for issues in [GitBucket](https://github.com/gitbucket/gitbucket)
repositories.

The enum values of the field are synchronised from the repository's **Git tags** and
**GitBucket releases**, so issues can record the version in which a behaviour was observed.

| Plugin version | GitBucket version |
|:---------------|:------------------|
| 0.1.x          | 4.48.x            |

## Features

- Per-repository opt-in from the repository settings page (issues only, not pull requests)
- Values from Git tags, GitBucket releases, or both
- Values are ordered (newest first by default, or oldest first / natural name order)
- Values that are no longer offered by a tag or release are kept while an issue still uses them
- Automatic re-sync when a tag is pushed or deleted, plus a manual "Sync now" button

## Usage

Open **Repository settings → Detected in**, enable the feature and save. The plugin then creates (or
updates) an enum custom field named "Detected in" for the repository, and issues show it in their
sidebar and edit form. Saving an enabled configuration runs a synchronisation immediately.

The synchronisation source can be changed at any time. Renaming the field in the settings makes the
plugin manage a different custom field; the old one is left untouched and can be deleted in the
Issues settings page.

## Limitations

- GitBucket stores enum values as a comma separated list, so tag/release names containing a comma are
  skipped.
- Releases do not trigger an automatic synchronisation (GitBucket has no release hook); use
  "Sync now" or push a tag.
- Removed values stay in the field while an issue still uses them and are dropped once unused.
- Only issues are managed; pull requests are left out.
- The field is matched by name: renaming it in the settings does not rename the existing custom field.

## Installation

Download the jar file from the [Releases page](https://github.com/FOR-Scala/gitbucket-issue-detected-in-plugin/releases)
and put it into `GITBUCKET_HOME/plugins`.

## Build

Run `sbt assembly` and copy `target/scala-2.13/gitbucket-issue-detected-in-plugin-0.1.0.jar` to
`~/.gitbucket/plugins/` (or just run `sbt install`).
