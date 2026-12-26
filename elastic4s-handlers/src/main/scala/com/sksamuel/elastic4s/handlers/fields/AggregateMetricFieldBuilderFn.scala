package com.sksamuel.elastic4s.handlers.fields

import com.sksamuel.elastic4s.fields.AggregateMetricField
import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}

object AggregateMetricFieldBuilderFn {
  def toField(name: String, values: Map[String, Any]): AggregateMetricField = {
    val metrics = values.get("metrics").map(_.asInstanceOf[Seq[String]]).getOrElse(Seq.empty)
    AggregateMetricField(
      name,
      metrics,
      values.get("default_metric").map(_.asInstanceOf[String]).orElse(metrics.headOption).getOrElse(""),
      values.get("ignore_malformed").map(_.asInstanceOf[Boolean]),
      values.get("meta").map(_.asInstanceOf[Map[String, String]]).getOrElse(Map.empty),
      values.get("time_series_metric").map(_.asInstanceOf[String])
    )
  }

  def build(field: AggregateMetricField): XContentBuilder = {
    val builder = XContentFactory.jsonBuilder()
    builder.field("type", field.`type`)
    field.ignoreMalformed.foreach(builder.field("ignore_malformed", _))
    if (field.metrics.nonEmpty) builder.array("metrics", field.metrics.toArray)
    builder.field("default_metric", field.defaultMetric)
    if (field.meta.nonEmpty) {
      builder.startObject("meta")
      field.meta.foreach { case (key, value) => builder.autofield(key, value) }
      builder.endObject()
    }
    field.timeSeriesMetric.foreach(builder.field("time_series_metric", _))
    builder.endObject()
  }
}
