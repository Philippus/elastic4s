package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

import com.sksamuel.elastic4s.ext.OptionImplicits.*
import scala.annotation.nowarn

object GeoPointField {
  val `type`: String = "geo_point"
}
@nowarn("cat=deprecation")
case class GeoPointField(
    name: String,
    @deprecated(
      "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
      "9.5.3"
    ) boost: Option[Double] = None,
    copyTo: Seq[String] = Nil,
    docValues: Option[Boolean] = None,
    ignoreMalformed: Option[Boolean] = None,
    ignoreZValue: Option[Boolean] = None,
    index: Option[Boolean] = None,
    @deprecated(
      "The geo_point mapper does not support this parameter and it is not sent",
      "9.5.3"
    ) norms: Option[Boolean] = None,
    nullValue: Option[String] = None,
    store: Option[Boolean] = None,
    meta: Map[String, Any] = Map.empty
) extends ElasticField {
  override def `type`: String = GeoPointField.`type`

  def docValues(docValues: Boolean): GeoPointField = copy(docValues = docValues.some)
}
