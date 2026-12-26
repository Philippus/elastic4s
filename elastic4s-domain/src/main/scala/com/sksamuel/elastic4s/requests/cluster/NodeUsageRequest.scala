package com.sksamuel.elastic4s.requests.cluster

import com.sksamuel.elastic4s.ext.OptionImplicits.*

import scala.annotation.nowarn
import scala.concurrent.duration.Duration

@nowarn("cat=deprecation")
case class NodeUsageRequest(
    nodeId: Option[String] = None,
    // Specifies the period of time to wait for a connection to the master node
    @deprecated("master_timeout is not supported by the node usage API and is no longer sent", "9.5.3")
    masterTimeout: Option[String] = None,
    // Specifies the period of time to wait for a response
    timeout: Option[String] = None
) {

  def nodeId(nodeId: String): NodeUsageRequest = copy(nodeId = nodeId.some)

  @deprecated("master_timeout is not supported by the node usage API and is no longer sent", "9.5.3")
  def masterTimeout(timeout: Duration): NodeUsageRequest = copy(masterTimeout = s"${timeout.toNanos}nanos".some)
  @deprecated("master_timeout is not supported by the node usage API and is no longer sent", "9.5.3")
  def masterTimeout(timeout: String): NodeUsageRequest   = copy(masterTimeout = timeout.some)

  def timeout(timeout: Duration): NodeUsageRequest = copy(timeout = s"${timeout.toNanos}nanos".some)
  def timeout(timeout: String): NodeUsageRequest   = copy(timeout = timeout.some)
}
