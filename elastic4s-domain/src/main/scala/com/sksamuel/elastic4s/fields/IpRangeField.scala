package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

object IpRangeField {
  val `type`: String = "ip_range"
}
@nowarn("cat=deprecation")
case class IpRangeField(
    name: String,
    @deprecated(
      "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
      "9.5.3"
    ) boost: Option[Double] = None,
    coerce: Option[Boolean] = None,
    index: Option[Boolean] = None,
    @deprecated(
      "The ip_range mapper does not support this parameter and it is not sent",
      "9.5.3"
    ) format: Option[String] = None,
    store: Option[Boolean] = None
) extends RangeField {
  override def `type`: String = "ip_range"
}
