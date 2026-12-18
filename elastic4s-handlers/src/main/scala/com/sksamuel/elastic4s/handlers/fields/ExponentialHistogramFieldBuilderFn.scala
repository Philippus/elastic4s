package com.sksamuel.elastic4s.handlers.fields

import com.sksamuel.elastic4s.fields.ExponentialHistogramField
import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}

object ExponentialHistogramFieldBuilderFn {
  def toField(name: String, values: Map[String, Any]): ExponentialHistogramField = ExponentialHistogramField(
    name,
    values.get("ignore_malformed").map(_.asInstanceOf[Boolean]),
    values.get("coerce").map(_.asInstanceOf[Boolean]),
    values.get("meta").map(_.asInstanceOf[Map[String, String]]).getOrElse(Map.empty),
    values.get("time_series_metric").map(_.asInstanceOf[String])
  )

  def build(field: ExponentialHistogramField): XContentBuilder = {
    val builder = XContentFactory.jsonBuilder()
    builder.field("type", field.`type`)
    field.ignoreMalformed.foreach(builder.field("ignore_malformed", _))
    field.coerce.foreach(builder.field("coerce", _))
    if (field.meta.nonEmpty) {
      builder.startObject("meta")
      field.meta.foreach { case (key, value) => builder.autofield(key, value) }
      builder.endObject()
    }
    field.timeSeriesMetric.foreach(builder.field("time_series_metric", _))
    builder.endObject()
  }
}
