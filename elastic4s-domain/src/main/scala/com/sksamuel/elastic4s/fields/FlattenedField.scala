package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

object FlattenedField {
  val `type`: String = "flattened"
}
@nowarn("cat=deprecation")
case class FlattenedField(
    name: String,
    @deprecated(
      "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
      "9.5.3"
    ) boost: Option[Double] = None,
    docValues: Option[Boolean] = None,
    depthLimit: Option[Int] = None,
    eagerGlobalOrdinals: Option[Boolean] = None,
    ignoreAbove: Option[Int] = None,
    index: Option[Boolean] = None,
    indexOptions: Option[String] = None,
    nullValue: Option[String] = None,
    similarity: Option[String] = None,
    splitQueriesOnWhitespace: Option[Boolean] = None,
    meta: Map[String, String] = Map.empty,
    preserveLeafArrays: Option[String] = None,
    passthroughPriority: Option[Int] = None,
    timeSeriesDimensions: Seq[String] = Nil,
    properties: Seq[ElasticField] = Nil
) extends ElasticField {
  override def `type`: String = FlattenedField.`type`
}
