package com.sksamuel.elastic4s.requests.snapshots

import com.sksamuel.elastic4s.ext.OptionImplicits.*

case class GetSnapshotsRequest(
    snapshotNames: Seq[String],
    repositoryName: String,
    ignoreUnavailable: Option[Boolean] = None,
    verbose: Option[Boolean] = None,
    state: Seq[String] = Nil
) {
  def ignoreUnavailable(ignore: Boolean): GetSnapshotsRequest  = copy(ignoreUnavailable = ignore.some)
  def verbose(v: Boolean): GetSnapshotsRequest                 = copy(verbose = v.some)
  def state(states: Seq[String]): GetSnapshotsRequest          = copy(state = states)
  def state(first: String, rest: String*): GetSnapshotsRequest = copy(state = first +: rest)
}
