package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

import com.sksamuel.elastic4s.ext.OptionImplicits.*

object IpField {
  val `type`: String = "ip"
}
@nowarn("cat=deprecation")
case class IpField(
    name: String,
    @deprecated(
      "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
      "9.5.3"
    ) boost: Option[Double] = None,
    docValues: Option[Boolean] = None,
    ignoreMalformed: Option[Boolean] = None,
    index: Option[Boolean] = None,
    nullValue: Option[String] = None,
    store: Option[Boolean] = None,
    timeSeriesDimension: Option[Boolean] = None
) extends ElasticField {
  override def `type`: String = IpField.`type`

  @deprecated(
    "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
    "9.5.3"
  ) def boost(boost: Double): IpField = copy(boost = boost.some)
}
