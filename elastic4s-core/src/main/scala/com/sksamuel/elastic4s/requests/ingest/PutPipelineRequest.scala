package com.sksamuel.elastic4s.requests.ingest

case class PutPipelineRequest(
    id: String,
    description: String,
    processors: Seq[Processor] = Seq.empty,
    version: Option[Int] = None,
    onFailure: Seq[Processor] = Seq.empty,
    meta: Map[String, Any] = Map.empty,
    deprecated: Option[Boolean] = None,
    fieldAccessPattern: Option[String] = None
)

object PutPipelineRequest {

  def apply(id: String, description: String, processor: Processor): PutPipelineRequest =
    PutPipelineRequest(id, description, Seq(processor))
}
