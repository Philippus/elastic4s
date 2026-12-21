package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.{HttpEntity, ResponseHandler}
import com.sksamuel.elastic4s.requests.pit.CreatePitResponse
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers.*
import tools.jackson.module.scala.JavaTypeable

class SearchResponseParsingTest extends AnyFlatSpec {

  private def parse[T: JavaTypeable](json: String): T =
    ResponseHandler.fromEntity[T](HttpEntity.StringEntity(json, Some("UTF-8")))

  private val plain =
    """{"took":3,"timed_out":false,"_shards":{"total":5,"successful":5,"skipped":0,"failed":0},
      |"hits":{"total":{"value":0,"relation":"eq"},"max_score":null,"hits":[]}}""".stripMargin

  private val ccs =
    """{"took":42,"timed_out":false,"num_reduce_phases":3,
      |"_shards":{"total":4,"successful":2,"skipped":1,"failed":1,"failures":[
      |  {"shard":0,"index":"idx","node":"n1","reason":{"type":"search_phase_execution_exception","reason":"boom"}}]},
      |"_clusters":{"total":2,"successful":1,"skipped":0,"running":0,"partial":1,"failed":0,"details":{
      |  "(local)":{"status":"successful","indices":"idx","took":10,"timed_out":false,
      |    "_shards":{"total":2,"successful":2,"skipped":0,"failed":0}},
      |  "remote1":{"status":"partial","indices":"idx2","took":40,"timed_out":false,
      |    "_shards":{"total":2,"successful":0,"skipped":1,"failed":1},
      |    "failures":[{"shard":1,"index":"idx2","node":"n2","reason":{"type":"x","reason":"y"}}]}}},
      |"profile":{"shards":[{"id":"[n][idx][0]"}]},
      |"hits":{"total":{"value":0,"relation":"eq"},"max_score":null,"hits":[]}}""".stripMargin

  it should "parse a response without cluster, profile and failure data" in {
    val response = parse[SearchResponse](plain)
    response.clusters shouldBe None
    response.profile shouldBe None
    response.numReducePhases shouldBe None
    response.shards.total shouldBe 5
    response.shards.skipped shouldBe 0
    response.shards.failures shouldBe empty
  }

  it should "parse a cross cluster response" in {
    val response = parse[SearchResponse](ccs)
    response.numReducePhases shouldBe Some(3)
    response.shards.skipped shouldBe 1
    response.shards.failures.map(f => (f.index, f.shard, f.node)) shouldBe Seq((Some("idx"), Some(0), Some("n1")))
    response.shards.failures.head.reason("type") shouldBe "search_phase_execution_exception"
    response.profile.get should contain key "shards"

    val clusters = response.clusters.get
    (
      clusters.total,
      clusters.successful,
      clusters.skipped,
      clusters.running,
      clusters.partial,
      clusters.failed
    ) shouldBe
      ((2, 1, 0, 0, 1, 0))
    clusters.details.keySet shouldBe Set("(local)", "remote1")
    clusters.details("(local)").status shouldBe Some("successful")
    clusters.details("(local)").took shouldBe Some(10L)
    clusters.details("remote1").timedOut shouldBe Some(false)
    clusters.details("remote1").shards.map(_.skipped) shouldBe Some(1)
    clusters.details("remote1").failures.map(_.shard) shouldBe Seq(Some(1))
  }

  it should "parse a create pit response with and without shards and clusters" in {
    parse[CreatePitResponse]("""{"id":"abc"}""") shouldBe CreatePitResponse("abc")

    val response = parse[CreatePitResponse](
      """{"id":"abc","_shards":{"total":2,"successful":2,"skipped":0,"failed":0},
        |"_clusters":{"total":1,"successful":1,"skipped":0,"running":0,"partial":0,"failed":0}}""".stripMargin
    )
    response.id shouldBe "abc"
    response.shards.map(_.total) shouldBe Some(2)
    response.clusters.map(_.total) shouldBe Some(1)
  }
}
