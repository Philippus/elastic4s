package com.sksamuel.elastic4s.requests.cluster

import com.sksamuel.elastic4s.handlers.cluster.{NodeHotThreadsHandler, NodeHotThreadsRequest, NodeUsageHandler}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers.*

import scala.annotation.nowarn

@nowarn("cat=deprecation")
class NodeHandlersTest extends AnyFlatSpec {

  "NodeUsageHandler" should "not send master_timeout" in {
    val request = NodeUsageHandler.build(NodeUsageRequest().masterTimeout("5s").timeout("10s"))
    request.endpoint shouldBe "/_nodes/usage"
    request.params shouldBe Map("timeout" -> "10s")
  }

  "NodeHotThreadsHandler" should "not send master_timeout" in {
    val request = NodeHotThreadsHandler.build(NodeHotThreadsRequest().masterTimeout("5s").timeout("10s").threads(3))
    request.endpoint shouldBe "/_nodes/hot_threads"
    request.params shouldBe Map("timeout" -> "10s", "threads" -> "3")
  }
}
