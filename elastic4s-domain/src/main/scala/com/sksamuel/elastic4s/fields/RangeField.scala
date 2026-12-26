package com.sksamuel.elastic4s.fields

trait RangeField extends ElasticField {
  @deprecated(
    "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
    "9.5.3"
  ) def boost: Option[Double]
  def coerce: Option[Boolean]
  def index: Option[Boolean]
  def store: Option[Boolean]
}
