package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

object ScaledFloatField {
  val `type`: String = "scaled_float"
}
@nowarn("cat=deprecation")
case class ScaledFloatField(
    name: String,
    @deprecated(
      "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
      "9.5.3"
    ) boost: Option[Double] = None,
    coerce: Option[Boolean] = None,
    copyTo: Seq[String] = Nil,
    docValues: Option[Boolean] = None,
    ignoreMalformed: Option[Boolean] = None,
    scalingFactor: Option[Int] = None,
    index: Option[Boolean] = None,
    nullValue: Option[Float] = None,
    store: Option[Boolean] = None,
    meta: Map[String, String] = Map.empty,
    timeSeriesMetric: Option[String] = None,
    fields: List[ElasticField] = Nil
) extends NumberField[Float] {
  override def `type`: String = "scaled_float"
}
