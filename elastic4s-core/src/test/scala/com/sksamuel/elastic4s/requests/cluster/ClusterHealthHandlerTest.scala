package com.sksamuel.elastic4s.requests.cluster

import com.sksamuel.elastic4s.handlers.cluster.ClusterHandlers
import com.sksamuel.elastic4s.requests.common.Priority
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers.*

class ClusterHealthHandlerTest extends AnyFlatSpec with ClusterHandlers {

  "ClusterHealthHandler" should "send no parameters by default" in {
    val request = ClusterHealthHandler.build(ClusterHealthRequest(Seq("a")))
    request.method shouldBe "GET"
    request.endpoint shouldBe "/_cluster/health/a"
    request.params shouldBe empty
  }

  it should "send wait_for_events in lower case" in {
    ClusterHealthHandler.build(ClusterHealthRequest(Nil).waitForEvents(Priority.Languid)).params shouldBe
      Map("wait_for_events" -> "languid")
    ClusterHealthHandler.build(ClusterHealthRequest(Nil).waitForEvents(Priority.Immediate)).params shouldBe
      Map("wait_for_events" -> "immediate")
  }
}
