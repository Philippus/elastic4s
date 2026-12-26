package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

import com.sksamuel.elastic4s.ext.OptionImplicits.*

import scala.annotation.nowarn

object GeoShapeField {
  val `type`: String = "geo_shape"
}
@nowarn("cat=deprecation")
case class GeoShapeField(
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
      "Elasticsearch no longer accepts this geo_shape parameter and it is not sent",
      "9.5.3"
    ) norms: Option[Boolean] = None,
    @deprecated(
      "Elasticsearch no longer accepts this geo_shape parameter and it is not sent",
      "9.5.3"
    ) nullValue: Option[String] = None,
    store: Option[Boolean] = None,
    @deprecated(
      "Elasticsearch no longer accepts this geo_shape parameter and it is not sent",
      "9.5.3"
    ) tree: Option[String] = None,
    @deprecated(
      "Elasticsearch no longer accepts this geo_shape parameter and it is not sent",
      "9.5.3"
    ) precision: Option[String] = None,
    @deprecated(
      "Elasticsearch no longer accepts this geo_shape parameter and it is not sent",
      "9.5.3"
    ) strategy: Option[String] = None,
    @deprecated(
      "Elasticsearch no longer accepts this geo_shape parameter and it is not sent",
      "9.5.3"
    ) distanceErrorPct: Option[Double] = None,
    orientation: Option[String] = None,
    @deprecated(
      "Elasticsearch no longer accepts this geo_shape parameter and it is not sent",
      "9.5.3"
    ) pointsOnly: Option[Boolean] = None,
    @deprecated(
      "Elasticsearch no longer accepts this geo_shape parameter and it is not sent",
      "9.5.3"
    ) treeLevels: Option[String] = None,
    meta: Map[String, Any] = Map.empty
) extends ElasticField {
  override def `type`: String = GeoShapeField.`type`

  @deprecated("Elasticsearch no longer accepts this geo_shape parameter and it is not sent", "9.5.3")
  def tree(tree: String): GeoShapeField           = copy(tree = tree.some)
  @deprecated("Elasticsearch no longer accepts this geo_shape parameter and it is not sent", "9.5.3")
  def precision(precision: String): GeoShapeField = copy(precision = precision.some)
  @deprecated("Elasticsearch no longer accepts this geo_shape parameter and it is not sent", "9.5.3")
  def norms(norms: Boolean): GeoShapeField        = copy(norms = norms.some)
}
