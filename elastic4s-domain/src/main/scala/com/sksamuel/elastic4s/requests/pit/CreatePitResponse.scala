package com.sksamuel.elastic4s.requests.pit

import com.fasterxml.jackson.annotation.JsonProperty
import com.sksamuel.elastic4s.requests.common.{Clusters, Shards}

case class CreatePitResponse(
    id: String,
    @JsonProperty("_shards") shards: Option[Shards] = None,
    @JsonProperty("_clusters") clusters: Option[Clusters] = None
)
