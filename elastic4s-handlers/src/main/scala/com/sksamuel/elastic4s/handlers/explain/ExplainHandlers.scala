package com.sksamuel.elastic4s.handlers.explain

import com.sksamuel.elastic4s.requests.explain.{ExplainRequest, ExplainResponse}
import com.sksamuel.elastic4s.{ElasticRequest, Handler, HttpEntity, HttpResponse, ResponseHandler}

trait ExplainHandlers {

  implicit object ExplainHandler extends Handler[ExplainRequest, ExplainResponse] {

    override def responseHandler: ResponseHandler[ExplainResponse] = (response: HttpResponse) =>
      response.statusCode match {
        case 404 | 200 => Right(ResponseHandler.fromResponse[ExplainResponse](response))
        case _         => sys.error("Invalid response")
      }

    override def build(request: ExplainRequest): ElasticRequest = {

      val endpoint = s"/${request.index.index}/_explain/${request.id}"

      val params = scala.collection.mutable.Map.empty[String, String]
      request.routing.map(_.toString).foreach(params.put("routing", _))
      request.parent.map(_.toString).foreach(params.put("parent", _))
      request.preference.map(_.toString).foreach(params.put("preference", _))
      request.fetchSource.map(_.toString).foreach(params.put("_source", _))

      val body   = ExplainBodyFn(request).string
      val entity = HttpEntity(body, "application/json")

      ElasticRequest("GET", endpoint, params.toMap, entity)
    }
  }
}
