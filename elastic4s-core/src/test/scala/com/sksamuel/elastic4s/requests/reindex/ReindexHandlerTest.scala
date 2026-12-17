package com.sksamuel.elastic4s.requests.reindex

import com.sksamuel.elastic4s.ElasticApi
import com.sksamuel.elastic4s.handlers.reindex.ReindexHandlers
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers.*

import scala.concurrent.duration.*

class ReindexHandlerTest extends AnyFlatSpec with ReindexHandlers with ElasticApi {

  "ReindexHandler" should "send no timeout by default" in {
    val request = ReindexHandler.build(reindex("source", "target"))
    request.method shouldBe "POST"
    request.endpoint shouldBe "/_reindex"
    request.params shouldBe empty
  }

  it should "send the timeout parameter in milliseconds" in {
    ReindexHandler.build(reindex("source", "target").timeout(30.seconds)).params shouldBe
      Map("timeout" -> "30000ms")
  }
}
