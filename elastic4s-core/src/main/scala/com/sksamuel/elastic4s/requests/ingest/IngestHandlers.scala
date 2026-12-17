package com.sksamuel.elastic4s.requests.ingest

import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}
import com.sksamuel.elastic4s.*
import com.sksamuel.elastic4s.handlers.ElasticErrorParser

trait IngestHandlers {

  private def parseProcessors(raw: Any): Seq[Processor] =
    raw.asInstanceOf[Seq[Map[String, Map[String, Any]]]].map { processor =>
      val name = processor.keys.head
      name match {
        case GeoIPProcessor.name      =>
          val mapping = processor(name)
          GeoIPProcessor(
            mapping("field").asInstanceOf[String],
            mapping.get("target_field").asInstanceOf[Option[String]],
            mapping.get("database_file").asInstanceOf[Option[String]],
            mapping.get("properties").asInstanceOf[Option[Seq[String]]],
            mapping.get("ignore_missing").asInstanceOf[Option[Boolean]],
            mapping.get("first_only").asInstanceOf[Option[Boolean]]
          )
        case IpLocationProcessor.name =>
          val mapping = processor(name)
          IpLocationProcessor(
            mapping("field").asInstanceOf[String],
            mapping.get("target_field").asInstanceOf[Option[String]],
            mapping.get("database_file").asInstanceOf[Option[String]],
            mapping.get("properties").asInstanceOf[Option[Seq[String]]],
            mapping.get("ignore_missing").asInstanceOf[Option[Boolean]],
            mapping.get("first_only").asInstanceOf[Option[Boolean]],
            mapping.get("download_database_on_pipeline_creation").asInstanceOf[Option[Boolean]]
          )
        case _                        =>
          val b = XContentFactory.jsonBuilder()
          processor(name).foreach { case (k, v) =>
            b.autofield(k, v)
          }
          b.endObject()
          CustomProcessor(name, b.string)
      }
    }

  implicit object GetPipelineRequestHandler extends Handler[GetPipelineRequest, GetPipelineResponse] {
    override def build(request: GetPipelineRequest): ElasticRequest = {
      val endpoint = s"/_ingest/pipeline/${request.id}"
      ElasticRequest("GET", endpoint)
    }

    override def responseHandler: ResponseHandler[GetPipelineResponse] = (response: HttpResponse) =>
      response.statusCode match {
        case 200 =>
          val raw  = ResponseHandler.fromResponse[Map[String, Map[String, Any]]](response)
          val resp = raw.map { case (id, types) =>
            GetPipelineResponse(
              id,
              types("description").asInstanceOf[String],
              types.get("version").asInstanceOf[Option[Int]],
              parseProcessors(types("processors")),
              types.get("on_failure").map(parseProcessors).getOrElse(Seq.empty),
              types.get("_meta").map(_.asInstanceOf[Map[String, Any]]).getOrElse(Map.empty),
              types.get("deprecated").asInstanceOf[Option[Boolean]],
              types.get("field_access_pattern").asInstanceOf[Option[String]]
            )
          }
          Right(resp.head)
        case _   =>
          Left(ElasticErrorParser.parse(response))
      }
  }

  implicit object PutPipelineRequestHandler extends Handler[PutPipelineRequest, PutPipelineResponse] {
    private def processorToXContent(p: Processor): XContentBuilder = {
      val xcb = XContentFactory.jsonBuilder()
      xcb.rawField(p.name, p.buildProcessorBody())
      xcb
    }

    override def build(request: PutPipelineRequest): ElasticRequest = {
      val xcb = XContentFactory.jsonBuilder()
      xcb.field("description", request.description)
      request.version.map(xcb.field("version", _))
      xcb.array("processors", request.processors.map(processorToXContent).toArray)
      if (request.onFailure.nonEmpty)
        xcb.array("on_failure", request.onFailure.map(processorToXContent).toArray)
      if (request.meta.nonEmpty) xcb.autofield("_meta", request.meta)
      request.deprecated.foreach(xcb.field("deprecated", _))
      request.fieldAccessPattern.foreach(xcb.field("field_access_pattern", _))
      xcb.endObject()
      ElasticRequest("PUT", s"/_ingest/pipeline/${request.id}", HttpEntity(xcb.string))
    }
  }

  implicit object DeletePipelineRequestHandler extends Handler[DeletePipelineRequest, DeletePipelineResponse] {
    override def build(request: DeletePipelineRequest): ElasticRequest = {
      val endpoint = s"/_ingest/pipeline/${request.id}"
      ElasticRequest("DELETE", endpoint)
    }
  }

}
