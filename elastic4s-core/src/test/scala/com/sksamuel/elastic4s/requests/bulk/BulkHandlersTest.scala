package com.sksamuel.elastic4s.requests.bulk

import com.sksamuel.elastic4s.ElasticRequest
import com.sksamuel.elastic4s.HttpEntity.StringEntity
import com.sksamuel.elastic4s.handlers.bulk.BulkHandlers
import com.sksamuel.elastic4s.requests.indexes.IndexRequest
import com.sksamuel.elastic4s.requests.searches.aggs.responses.JacksonSupport
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers.*

class BulkHandlersTest extends AnyFlatSpec with BulkHandlers {

  import com.sksamuel.elastic4s.testutils.StringExtensions.*

  it should "build bulk definition http body" in {
    val request: BulkRequest = BulkRequest(Seq(
      IndexRequest("my_index1", source = Some("""{"field1":"value1"}""")),
      IndexRequest("my_index2", source = Some("""{"field2":"value2"}"""))
    ))

    val expected =
      """{"index":{"_index":"my_index1"}}
        |{"field1":"value1"}
        |{"index":{"_index":"my_index2"}}
        |{"field2":"value2"}
        |""".stripMargin.withUnixLineEndings

    val esRequest: ElasticRequest = BulkHandler.build(request)
    esRequest.entity should not be empty
    esRequest.entity.get shouldBe a[StringEntity]
    esRequest.entity.get.get shouldBe expected
  }

  it should "add the optional bulk parameters to the request" in {
    val request = BulkRequest(Seq(IndexRequest("my_index1", source = Some("""{"field1":"value1"}"""))))
      .pipeline("my_pipeline")
      .routing("r1")
      .requireAlias(true)
      .waitForActiveShards(2)
      .includeSourceOnError(false)

    BulkHandler.build(request).params shouldBe Map(
      "pipeline"                -> "my_pipeline",
      "routing"                 -> "r1",
      "require_alias"           -> "true",
      "wait_for_active_shards"  -> "2",
      "include_source_on_error" -> "false"
    )
  }

  it should "parse items that were stored in the failure store" in {
    val json =
      """{
        |  "took": 3,
        |  "errors": false,
        |  "items": [
        |    {"create": {"_index": ".fs-logs-app-default-2026.01.01-000001", "_id": "1", "_version": 1,
        |      "result": "created", "status": 201, "failure_store": "used"}},
        |    {"create": {"_index": ".ds-logs-app-default-2026.01.01-000001", "_id": "2", "_version": 1,
        |      "result": "created", "status": 201}}
        |  ]
        |}""".stripMargin

    val response = JacksonSupport.mapper.readValue[BulkResponse](json)

    response.items.map(_.failureStore) shouldBe Seq(Some("used"), None)
    response.storedInFailureStore.map(_.itemId) shouldBe Seq(0)
    response.hasFailures shouldBe false
  }
}
