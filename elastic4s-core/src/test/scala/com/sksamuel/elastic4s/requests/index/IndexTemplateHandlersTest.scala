package com.sksamuel.elastic4s.requests.index

import com.sksamuel.elastic4s.HttpEntity.StringEntity
import com.sksamuel.elastic4s.HttpResponse
import com.sksamuel.elastic4s.handlers.index.{IndexTemplateBody, IndexTemplateHandlers}
import com.sksamuel.elastic4s.requests.indexes.{CreateIndexTemplateRequest, GetIndexTemplateRequest}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class IndexTemplateHandlersTest extends AnyFunSuite with Matchers with IndexTemplateHandlers {

  test("get index template should parse a composable index template response") {
    val body =
      """{
        |  "index_templates": [
        |    {
        |      "name": "logs",
        |      "index_template": {
        |        "index_patterns": ["logs-*"],
        |        "template": {
        |          "settings": {"index": {"number_of_shards": "1"}},
        |          "mappings": {"properties": {"message": {"type": "text"}}},
        |          "aliases": {"logs-alias": {}}
        |        },
        |        "composed_of": ["component-a", "component-b"],
        |        "priority": 200,
        |        "version": 3,
        |        "_meta": {"owner": "team-a"},
        |        "data_stream": {"hidden": false, "allow_custom_routing": false},
        |        "allow_auto_create": true,
        |        "ignore_missing_component_templates": ["component-c"],
        |        "deprecated": false,
        |        "created_date_millis": 1767225600000,
        |        "modified_date_millis": 1767225700000
        |      }
        |    }
        |  ]
        |}""".stripMargin

    val response = HttpResponse(200, Some(StringEntity(body, None)), Map.empty)
    val template = GetIndexTemplateHandler.responseHandler.handle(response).toOption.get.indexTemplates.head.template

    template.indexPatterns shouldBe Seq("logs-*")
    template.order shouldBe 0
    template.priority shouldBe Some(200)
    template.version shouldBe Some(3)
    template.composedOf shouldBe Seq("component-a", "component-b")
    template.meta shouldBe Map("owner" -> "team-a")
    template.dataStream shouldBe Some(Map("hidden" -> false, "allow_custom_routing" -> false))
    template.allowAutoCreate shouldBe Some(true)
    template.ignoreMissingComponentTemplates shouldBe Seq("component-c")
    template.deprecated shouldBe Some(false)
    template.createdDateMillis shouldBe Some(1767225600000L)
    template.modifiedDateMillis shouldBe Some(1767225700000L)
    template.template shouldBe Some(
      IndexTemplateBody(
        Map("index"      -> Map("number_of_shards" -> "1")),
        Map("properties" -> Map("message" -> Map("type" -> "text"))),
        Map("logs-alias" -> Map.empty)
      )
    )
    template.settings shouldBe Map("index" -> Map("number_of_shards" -> "1"))
    template.mappings shouldBe Map("properties" -> Map("message" -> Map("type" -> "text")))
    template.aliases shouldBe Map("logs-alias" -> Map.empty)
  }

  test("get index template should parse a minimal composable index template response") {
    val body     = """{"index_templates":[{"name":"min","index_template":{"index_patterns":["min-*"]}}]}"""
    val response = HttpResponse(200, Some(StringEntity(body, None)), Map.empty)
    val template = GetIndexTemplateHandler.responseHandler.handle(response).toOption.get.indexTemplates.head.template

    template.indexPatterns shouldBe Seq("min-*")
    template.template shouldBe None
    template.composedOf shouldBe empty
    template.meta shouldBe empty
    template.settings shouldBe empty
    template.mappings shouldBe empty
    template.aliases shouldBe empty
    template.priority shouldBe None
  }

  test("create index template should send the create parameter when set") {
    val request = CreateIndexTemplateRequest("tpl", Seq("tpl-*")).create(true)
    CreateIndexTemplateHandler.build(request).params shouldBe Map("create" -> "true")
  }

  test("create index template should not send the create parameter by default") {
    CreateIndexTemplateHandler.build(CreateIndexTemplateRequest("tpl", Seq("tpl-*"))).params shouldBe empty
  }

  test("get index template should build the request") {
    GetIndexTemplateHandler.build(GetIndexTemplateRequest("tpl")).endpoint shouldBe "/_index_template/tpl"
  }
}
