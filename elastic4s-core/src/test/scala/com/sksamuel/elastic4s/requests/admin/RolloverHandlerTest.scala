package com.sksamuel.elastic4s.requests.admin

import com.sksamuel.elastic4s.ElasticApi
import com.sksamuel.elastic4s.handlers.index.RolloverHandlers
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers.*

import scala.concurrent.duration.*

class RolloverHandlerTest extends AnyFlatSpec with RolloverHandlers with ElasticApi {

  private def body(request: RolloverIndexRequest): String =
    RolloverHandler.build(request).entity.map(_.get).getOrElse("")

  "RolloverHandler" should "build a bare request with only conditions" in {
    val request = RolloverHandler.build(rolloverIndex("alias").maxDocs(10))
    request.method shouldBe "POST"
    request.endpoint shouldBe "/alias/_rollover"
    request.params shouldBe empty
    body(rolloverIndex("alias").maxDocs(10)) shouldBe """{"conditions":{"max_docs":10}}"""
  }

  it should "send wait_for_active_shards and master_timeout as parameters" in {
    val request = RolloverHandler.build(
      rolloverIndex("alias").newIndexName("new").waitForActiveShards(2).masterNodeTimeout(5.seconds).dryRun(true)
    )
    request.endpoint shouldBe "/alias/_rollover/new"
    request.params shouldBe Map("dry_run" -> "true", "wait_for_active_shards" -> "2", "master_timeout" -> "5000ms")
  }

  it should "send settings and mappings in the body" in {
    val request = rolloverIndex("alias")
      .maxDocs(10)
      .settings(Map("index.number_of_shards" -> 2))
      .mappings(Seq(properties(textField("name"))))
    body(request) shouldBe
      """{"conditions":{"max_docs":10},"settings":{"index.number_of_shards":2},"mappings":{"properties":{"name":{"type":"text"}}}}"""
  }
}
