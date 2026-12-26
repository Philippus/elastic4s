package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

object DateRangeField {
  val `type`: String = "date_range"
}
@nowarn("cat=deprecation")
case class DateRangeField(
    name: String,
    @deprecated(
      "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
      "9.5.3"
    ) boost: Option[Double] = None,
    coerce: Option[Boolean] = None,
    index: Option[Boolean] = None,
    format: Option[String] = None,
    store: Option[Boolean] = None
) extends RangeField {
  override def `type`: String = DateRangeField.`type`
}
