package com.sksamuel.elastic4s.requests.bulk

import com.sksamuel.elastic4s.ext.OptionImplicits.*
import com.sksamuel.elastic4s.requests.common.RefreshPolicy

import scala.concurrent.duration.Duration

case class BulkRequest(
    requests: Seq[BulkCompatibleRequest],
    timeout: Option[String] = None,
    refresh: Option[RefreshPolicy] = None,
    pipeline: Option[String] = None,
    routing: Option[String] = None,
    requireAlias: Option[Boolean] = None,
    waitForActiveShards: Option[Int] = None,
    includeSourceOnError: Option[Boolean] = None
) {

  def timeout(timeout: Duration): BulkRequest = copy(timeout = s"${timeout.toNanos}nanos".some)
  def timeout(timeout: String): BulkRequest   = copy(timeout = timeout.some)

  def refresh(refresh: RefreshPolicy): BulkRequest = copy(refresh = refresh.some)

  def pipeline(pipeline: String): BulkRequest = copy(pipeline = pipeline.some)

  def routing(routing: String): BulkRequest = copy(routing = routing.some)

  def requireAlias(requireAlias: Boolean): BulkRequest = copy(requireAlias = requireAlias.some)

  def waitForActiveShards(waitForActiveShards: Int): BulkRequest = copy(waitForActiveShards = waitForActiveShards.some)

  /** Whether to include the document source in the error response when a document fails to parse (default true in
    * Elasticsearch 9.0+).
    */
  def includeSourceOnError(includeSourceOnError: Boolean): BulkRequest =
    copy(includeSourceOnError = includeSourceOnError.some)

  def refreshImmediately: BulkRequest = refresh(RefreshPolicy.IMMEDIATE)
  def waitForRefresh: BulkRequest     = refresh(RefreshPolicy.WaitFor)
}
