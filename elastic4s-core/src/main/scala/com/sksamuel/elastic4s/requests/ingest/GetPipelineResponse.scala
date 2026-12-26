package com.sksamuel.elastic4s.requests.ingest

case class GetPipelineResponse(
    id: String,
    description: String,
    version: Option[Int],
    processors: Seq[Processor],
    onFailure: Seq[Processor] = Seq.empty,
    meta: Map[String, Any] = Map.empty,
    deprecated: Option[Boolean] = None,
    fieldAccessPattern: Option[String] = None
)
