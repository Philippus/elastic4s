package com.sksamuel.elastic4s.api

import com.sksamuel.elastic4s.requests.ingest.{DeletePipelineRequest, GetPipelineRequest, Processor, PutPipelineRequest}

trait IngestApi {

  def getPipeline(id: String): GetPipelineRequest = GetPipelineRequest(id)

  def putPipeline(
      id: String,
      description: String,
      processors: Seq[Processor],
      version: Option[Int] = None,
      onFailure: Seq[Processor] = Seq.empty,
      meta: Map[String, Any] = Map.empty,
      deprecated: Option[Boolean] = None,
      fieldAccessPattern: Option[String] = None
  ): PutPipelineRequest =
    PutPipelineRequest(id, description, processors, version, onFailure, meta, deprecated, fieldAccessPattern)

  def deletePipeline(id: String): DeletePipelineRequest = DeletePipelineRequest(id)

}
