package com.sksamuel.elastic4s.handlers.bulk

import com.sksamuel.elastic4s.requests.bulk.{BulkRequest, BulkResponse}
import com.sksamuel.elastic4s.requests.common.RefreshPolicyHttpValue
import com.sksamuel.elastic4s.{ElasticRequest, Handler, HttpEntity}

object BulkHandlers extends BulkHandlers

trait BulkHandlers {

  implicit object BulkHandler extends Handler[BulkRequest, BulkResponse] {

    override def build(bulk: BulkRequest): ElasticRequest = {
      val httpBody: String = BulkBuilderFn(bulk).mkString("", "\n", "\n")
      val entity           = HttpEntity(httpBody, "application/x-ndjson")
      if (logger.isDebugEnabled()) {
        logger.debug("Sending bulk request")
        logger.debug(httpBody)
      }

      val params = scala.collection.mutable.Map.empty[String, String]
      bulk.timeout.foreach(params.put("timeout", _))
      bulk.refresh.map(RefreshPolicyHttpValue.apply).foreach(params.put("refresh", _))
      bulk.pipeline.foreach(params.put("pipeline", _))
      bulk.routing.foreach(params.put("routing", _))
      bulk.requireAlias.foreach(v => params.put("require_alias", v.toString))
      bulk.waitForActiveShards.foreach(v => params.put("wait_for_active_shards", v.toString))
      bulk.includeSourceOnError.foreach(v => params.put("include_source_on_error", v.toString))

      ElasticRequest("POST", "/_bulk", params.toMap, entity)
    }
  }
}
