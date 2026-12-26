package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

object BooleanField {
  val `type`: String = "boolean"
}

@nowarn("cat=deprecation")
case class BooleanField(
    name: String,
    @deprecated(
      "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
      "9.5.3"
    ) boost: Option[Double] = None,
    copyTo: Seq[String] = Nil, // https://www.elastic.co/guide/en/elasticsearch/reference/current/copy-to.html
    docValues: Option[Boolean] = None,
    index: Option[Boolean] = None,
    nullValue: Option[Boolean] = None,
    store: Option[Boolean] = None,
    meta: Map[String, Any] = Map.empty,
    ignoreMalformed: Option[Boolean] = None,
    timeSeriesDimension: Option[Boolean] = None,
    fields: List[ElasticField] = Nil
) extends ElasticField {
  override def `type`: String = BooleanField.`type`
}
