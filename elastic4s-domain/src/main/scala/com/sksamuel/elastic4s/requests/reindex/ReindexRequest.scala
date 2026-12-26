package com.sksamuel.elastic4s.requests.reindex

import com.sksamuel.elastic4s.ext.OptionImplicits.*
import com.sksamuel.elastic4s.requests.common.{RefreshPolicy, Slice, Slicing, VersionType}
import com.sksamuel.elastic4s.requests.script.Script
import com.sksamuel.elastic4s.requests.searches.queries.Query
import com.sksamuel.elastic4s.{Index, Indexes}
import scala.annotation.nowarn
import scala.concurrent.duration.FiniteDuration

@nowarn("cat=deprecation")
case class ReindexRequest(
    sourceIndexes: Indexes,
    targetIndex: Index,
    filter: Option[Query] = None,
    requestsPerSecond: Option[Float] = None,
    refresh: Option[RefreshPolicy] = None,
    @deprecated(
      "Elasticsearch does not support this option for reindex requests and it is not sent",
      "9.5.3"
    ) maxRetries: Option[Int] = None,
    waitForCompletion: Option[Boolean] = None,
    waitForActiveShards: Option[Int] = None,
    timeout: Option[FiniteDuration] = None,
    @deprecated(
      "Elasticsearch does not support this option for reindex requests and it is not sent",
      "9.5.3"
    ) retryBackoffInitialTime: Option[FiniteDuration] = None,
    shouldStoreResult: Option[Boolean] = None,
    proceedOnConflicts: Option[Boolean] = None,
    remoteHost: Option[String] = None,
    remoteUser: Option[String] = None,
    remotePass: Option[String] = None,
    // It’s also possible to limit the number of processed documents by setting size.
    maxDocs: Option[Int] = None,
    script: Option[Script] = None,
    scroll: Option[String] = None,
    size: Option[Int] = None,
    createOnly: Option[Boolean] = None,
    slices: Option[Int] = None,
    slice: Option[Slice] = None,
    versionType: Option[VersionType] = None,
    pipeline: Option[String] = None,
    remoteApiKey: Option[String] = None,
    remoteHeaders: Map[String, String] = Map.empty,
    remoteSocketTimeout: Option[FiniteDuration] = None,
    remoteConnectTimeout: Option[FiniteDuration] = None
) {

  def remote(uri: String): ReindexRequest                             = copy(remoteHost = Option(uri))
  def remote(uri: String, user: String, pass: String): ReindexRequest =
    copy(remoteHost = Option(uri), remoteUser = Option(user), remotePass = Option(pass))

  def remoteApiKey(apiKey: String): ReindexRequest = copy(remoteApiKey = apiKey.some)

  def remoteHeaders(headers: Map[String, String]): ReindexRequest = copy(remoteHeaders = headers)

  def remoteSocketTimeout(timeout: FiniteDuration): ReindexRequest = copy(remoteSocketTimeout = timeout.some)

  def remoteConnectTimeout(timeout: FiniteDuration): ReindexRequest = copy(remoteConnectTimeout = timeout.some)

  def timeout(timeout: FiniteDuration): ReindexRequest = copy(timeout = timeout.some)

  def refresh(refresh: RefreshPolicy): ReindexRequest = copy(refresh = refresh.some)

  def filter(filter: Query): ReindexRequest = copy(filter = filter.some)

  def requestsPerSecond(requestsPerSecond: Float): ReindexRequest =
    copy(requestsPerSecond = requestsPerSecond.some)

  @deprecated("Elasticsearch does not support this option for reindex requests and it is not sent", "9.5.3")
  def maxRetries(maxRetries: Int): ReindexRequest = copy(maxRetries = maxRetries.some)

  def waitForActiveShards(count: Int): ReindexRequest =
    copy(waitForActiveShards = count.some)

  def waitForCompletion(waitForCompletion: Boolean): ReindexRequest =
    copy(waitForCompletion = waitForCompletion.some)

  @deprecated("Elasticsearch does not support this option for reindex requests and it is not sent", "9.5.3")
  def retryBackoffInitialTime(retryBackoffInitialTime: FiniteDuration): ReindexRequest =
    copy(retryBackoffInitialTime = retryBackoffInitialTime.some)

  def maxDocs(maxDocs: Int): ReindexRequest = copy(maxDocs = maxDocs.some)

  def shouldStoreResult(shouldStoreResult: Boolean): ReindexRequest =
    copy(shouldStoreResult = shouldStoreResult.some)

  def proceedOnConflicts(proceedOnConflicts: Boolean): ReindexRequest =
    copy(proceedOnConflicts = proceedOnConflicts.some)

  def script(script: Script): ReindexRequest = copy(script = script.some)

  def scroll(scroll: String): ReindexRequest           = copy(scroll = scroll.some)
  def scroll(duration: FiniteDuration): ReindexRequest = copy(scroll = s"${duration.toSeconds}s".some)
  def size(size: Int): ReindexRequest                  = copy(size = size.some)

  def createOnly(createOnly: Boolean): ReindexRequest = copy(createOnly = createOnly.some)
  def slice(slice: Slice): ReindexRequest             = copy(slice = slice.some)
  def slices(slices: Int): ReindexRequest             = copy(slices = slices.some)
  def automaticSlicing(): ReindexRequest              = copy(slices = Some(Slicing.AutoSlices))

  def versionType(versionType: String): ReindexRequest      = this.versionType(VersionType.valueOf(versionType))
  def versionType(versionType: VersionType): ReindexRequest = copy(versionType = versionType.some)

  def pipeline(pipeline: String): ReindexRequest = copy(pipeline = pipeline.some)
}
