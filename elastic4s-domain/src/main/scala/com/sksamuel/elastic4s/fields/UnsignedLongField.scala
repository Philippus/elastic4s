package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

object UnsignedLongField {
  val `type`: String = "unsigned_long"
}
@nowarn("cat=deprecation")
case class UnsignedLongField(
    name: String,
    @deprecated(
      "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
      "9.5.3"
    ) boost: Option[Double] = None,
    coerce: Option[Boolean] = None,
    copyTo: Seq[String] = Nil,
    docValues: Option[Boolean] = None,
    ignoreMalformed: Option[Boolean] = None,
    index: Option[Boolean] = None,
    store: Option[Boolean] = None,
    nullValue: Option[Long] = None,
    meta: Map[String, String] = Map.empty,
    timeSeriesDimension: Option[Boolean] = None,
    timeSeriesMetric: Option[String] = None,
    fields: List[ElasticField] = Nil
) extends NumberField[Long] {
  override def `type`: String = UnsignedLongField.`type`
}
