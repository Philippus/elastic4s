package com.sksamuel.elastic4s.requests.ingest

import com.sksamuel.elastic4s.HttpEntity.StringEntity
import com.sksamuel.elastic4s.json.XContentFactory
import com.sksamuel.elastic4s.{ElasticRequest, HttpEntity, HttpResponse}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class IpLocationProcessorTest extends AnyFlatSpec with IngestHandlers with Matchers {

  it should "build a pipeline request with an ip_location processor" in {
    val proc        = IpLocationProcessor(
      "ip",
      Some("geo"),
      Some("ip_location.mmdb"),
      Some(Seq("country_iso_code")),
      Some(true),
      Some(false),
      Some(false)
    )
    val req         = PutPipelineRequest("loc", "Add location info", proc)
    val correctJson = XContentFactory.parse(
      """{"description":"Add location info","processors":[{"ip_location":{"field":"ip","target_field":"geo","database_file":"ip_location.mmdb","properties":["country_iso_code"],"ignore_missing":true,"first_only":false,"download_database_on_pipeline_creation":false}}]}"""
    ).string

    PutPipelineRequestHandler.build(req) shouldBe
      ElasticRequest("PUT", "/_ingest/pipeline/loc", HttpEntity(correctJson))
  }

  it should "only send the field of a minimal ip_location processor" in {
    IpLocationProcessor("ip").buildProcessorBody().string shouldBe """{"field":"ip"}"""
  }

  it should "parse an ip_location processor in a get pipeline response" in {
    val responseBody =
      """
        |{
        |  "loc" : {
        |    "description" : "Add location info",
        |    "processors" : [
        |      {
        |        "ip_location" : {
        |          "field" : "ip",
        |          "target_field" : "geo",
        |          "database_file" : "ip_location.mmdb",
        |          "properties": ["country_iso_code"],
        |          "ignore_missing": true,
        |          "first_only": false,
        |          "download_database_on_pipeline_creation": false
        |        }
        |      }
        |    ]
        |  }
        |}
        |""".stripMargin
    val response     = HttpResponse(200, Some(StringEntity(responseBody, None)), Map.empty)

    GetPipelineRequestHandler.responseHandler.handle(response).toOption.get shouldBe
      GetPipelineResponse(
        "loc",
        "Add location info",
        None,
        Seq(
          IpLocationProcessor(
            "ip",
            Some("geo"),
            Some("ip_location.mmdb"),
            Some(Seq("country_iso_code")),
            Some(true),
            Some(false),
            Some(false)
          )
        )
      )
  }
}
