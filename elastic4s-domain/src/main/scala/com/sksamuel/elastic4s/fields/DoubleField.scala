package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

import com.sksamuel.elastic4s.ext.OptionImplicits.*

object DoubleField {
  val `type`: String = "double"
}
@nowarn("cat=deprecation")
case class DoubleField(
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
    nullValue: Option[Double] = None,
    store: Option[Boolean] = None,
    meta: Map[String, String] = Map.empty,
    timeSeriesMetric: Option[String] = None,
    fields: List[ElasticField] = Nil
) extends NumberField[Double] {
  override def `type`: String = DoubleField.`type`

  def coerce(coerce: Boolean): DoubleField = copy(coerce = coerce.some)

  def stored(store: Boolean): DoubleField = copy(store = store.some)

  def ignoreMalformed(ignoreMalformed: Boolean): DoubleField = copy(ignoreMalformed = ignoreMalformed.some)

  @deprecated(
    "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
    "9.5.3"
  ) def boost(boost: Double): DoubleField = copy(boost = boost.some)
}
