package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

object IntegerRangeField {
  val `type`: String = "integer_range"
}
@nowarn("cat=deprecation")
case class IntegerRangeField(
    name: String,
    @deprecated(
      "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
      "9.5.3"
    ) boost: Option[Double] = None,
    coerce: Option[Boolean] = None,
    index: Option[Boolean] = None,
    store: Option[Boolean] = None
) extends RangeField {
  override def `type`: String = IntegerRangeField.`type`
}
