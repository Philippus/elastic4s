package com.sksamuel.elastic4s.requests.admin

import com.sksamuel.elastic4s.handlers.index.IndexAdminHandlers
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers.*

class FlushIndexHandlerTest extends AnyFlatSpec with IndexAdminHandlers {

  "FlushIndexHandler" should "send force and wait_if_ongoing parameters" in {
    val request = FlushIndexHandler.build(FlushIndexRequest(Seq("a", "b")).force(true).waitIfOngoing(false))
    request.method shouldBe "POST"
    request.endpoint shouldBe "/a,b/_flush"
    request.params shouldBe Map("force" -> "true", "wait_if_ongoing" -> "false")
  }

  it should "send no parameters by default" in {
    FlushIndexHandler.build(FlushIndexRequest(Seq("a"))).params shouldBe empty
  }
}
