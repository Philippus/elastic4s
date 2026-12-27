package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

import com.sksamuel.elastic4s.ext.OptionImplicits.*

object IntegerField {
  val `type`: String = "integer"
}
@nowarn("cat=deprecation")
case class IntegerField(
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
    nullValue: Option[Int] = None,
    store: Option[Boolean] = None,
    meta: Map[String, String] = Map.empty,
    timeSeriesDimension: Option[Boolean] = None,
    timeSeriesMetric: Option[String] = None,
    fields: List[ElasticField] = Nil,
    indexTerms: Option[Boolean] = None
) extends NumberField[Int] {
  override def `type`: String = IntegerField.`type`

  def coerce(coerce: Boolean): IntegerField = copy(coerce = coerce.some)

  def stored(store: Boolean): IntegerField = copy(store = store.some)

  def nullValue(nullValue: Int): IntegerField = copy(nullValue = nullValue.some)
}
