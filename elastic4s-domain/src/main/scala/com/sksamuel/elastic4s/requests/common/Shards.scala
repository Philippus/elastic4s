package com.sksamuel.elastic4s.requests.common

import com.fasterxml.jackson.annotation.JsonProperty

case class Shards(
    total: Int,
    failed: Int,
    successful: Int,
    skipped: Int = 0,
    failures: Seq[ShardFailure] = Nil
)

case class ShardFailure(
    index: Option[String] = None,
    shard: Option[Int] = None,
    node: Option[String] = None,
    reason: Map[String, Any] = Map.empty
)

case class ClusterDetails(
    status: Option[String] = None,
    indices: Option[String] = None,
    took: Option[Long] = None,
    @JsonProperty("timed_out") timedOut: Option[Boolean] = None,
    @JsonProperty("_shards") shards: Option[Shards] = None,
    failures: Seq[ShardFailure] = Nil
)

case class Clusters(
    total: Int = 0,
    successful: Int = 0,
    skipped: Int = 0,
    running: Int = 0,
    partial: Int = 0,
    failed: Int = 0,
    details: Map[String, ClusterDetails] = Map.empty
)
