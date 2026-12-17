package com.sksamuel.elastic4s.requests.ingest

import com.sksamuel.elastic4s.HttpEntity.StringEntity
import com.sksamuel.elastic4s.json.XContentFactory
import com.sksamuel.elastic4s.{ElasticRequest, HttpEntity, HttpResponse}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class PipelineOptionsHandlerTest extends AnyFlatSpec with IngestHandlers with Matchers {

  it should "build a pipeline request with on_failure, _meta, deprecated and field_access_pattern" in {
    val req         = PutPipelineRequest(
      "opts",
      "A pipeline with options",
      Seq(CustomProcessor("set", """{"field":"a","value":"b"}""")),
      Some(2),
      Seq(CustomProcessor("set", """{"field":"error","value":"{{ _ingest.on_failure_message }}"}""")),
      Map("owner" -> "team-a"),
      Some(true),
      Some("flexible")
    )
    val correctJson = XContentFactory.parse(
      """{"description":"A pipeline with options","version":2,"processors":[{"set":{"field":"a","value":"b"}}],"on_failure":[{"set":{"field":"error","value":"{{ _ingest.on_failure_message }}"}}],"_meta":{"owner":"team-a"},"deprecated":true,"field_access_pattern":"flexible"}"""
    ).string
    PutPipelineRequestHandler.build(req) shouldBe ElasticRequest(
      "PUT",
      "/_ingest/pipeline/opts",
      HttpEntity(correctJson)
    )
  }

  it should "not send the pipeline options when they are not set" in {
    val req = PutPipelineRequest("plain", "Plain", Seq.empty)
    PutPipelineRequestHandler.build(req) shouldBe ElasticRequest(
      "PUT",
      "/_ingest/pipeline/plain",
      HttpEntity(XContentFactory.parse("""{"description":"Plain","processors":[]}""").string)
    )
  }

  it should "parse the pipeline options of a get pipeline response" in {
    val responseBody =
      """
        |{
        |  "opts" : {
        |    "description" : "A pipeline with options",
        |    "processors" : [ { "set" : { "field" : "a", "value" : "b" } } ],
        |    "on_failure" : [ { "set" : { "field" : "error", "value" : "failed" } } ],
        |    "_meta" : { "owner" : "team-a" },
        |    "deprecated" : true,
        |    "field_access_pattern" : "flexible"
        |  }
        |}
        |""".stripMargin
    val response     = HttpResponse(200, Some(StringEntity(responseBody, None)), Map.empty)

    GetPipelineRequestHandler.responseHandler.handle(response).toOption.get shouldBe
      GetPipelineResponse(
        "opts",
        "A pipeline with options",
        None,
        Seq(CustomProcessor("set", """{"field":"a","value":"b"}""")),
        Seq(CustomProcessor("set", """{"field":"error","value":"failed"}""")),
        Map("owner" -> "team-a"),
        Some(true),
        Some("flexible")
      )
  }
}
