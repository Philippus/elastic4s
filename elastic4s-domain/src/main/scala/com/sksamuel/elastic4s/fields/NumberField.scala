package com.sksamuel.elastic4s.fields

trait NumberField[T] extends ElasticField {
  @deprecated(
    "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
    "9.5.3"
  ) def boost: Option[Double]
  def coerce: Option[Boolean]
  def ignoreMalformed: Option[Boolean]
  def index: Option[Boolean]
  def store: Option[Boolean]
  def docValues: Option[Boolean]
  def nullValue: Option[T]
  def copyTo: Seq[String]
  def meta: Map[String, String]
  def timeSeriesMetric: Option[String]
  def fields: List[ElasticField]
}
