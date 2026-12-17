package com.sksamuel.elastic4s.handlers.fields

import com.sksamuel.elastic4s.fields.FlattenedField
import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}

object FlattenedFieldBuilderFn {
  def toField(name: String, values: Map[String, Any]): FlattenedField = FlattenedField(
    name,
    values.get("boost").map(_.asInstanceOf[Double]),
    values.get("doc_values").map(_.asInstanceOf[Boolean]),
    values.get("depth_limit").map(_.asInstanceOf[Int]),
    values.get("eager_global_ordinals").map(_.asInstanceOf[Boolean]),
    values.get("ignore_above").map(_.asInstanceOf[Int]),
    values.get("index").map(_.asInstanceOf[Boolean]),
    values.get("index_options").map(_.asInstanceOf[String]),
    values.get("null_value").map(_.asInstanceOf[String]),
    values.get("similarity").map(_.asInstanceOf[String]),
    values.get("split_queries_on_whitespace").map(_.asInstanceOf[Boolean]),
    preserveLeafArrays = values.get("preserve_leaf_arrays").map(_.asInstanceOf[String]),
    passthroughPriority = values.get("passthrough").map(_.asInstanceOf[Map[String, Any]]("priority").asInstanceOf[Int]),
    timeSeriesDimensions = values.get("time_series_dimensions").map(_.asInstanceOf[Seq[String]]).getOrElse(Seq.empty),
    properties = values
      .get("properties")
      .map(_.asInstanceOf[Map[String, Map[String, Any]]].map { case (key, value) =>
        ElasticFieldBuilderFn.construct(key, value)
      }.toSeq)
      .getOrElse(Seq.empty)
  )

  def build(field: FlattenedField): XContentBuilder = {
    val builder = XContentFactory.jsonBuilder()
    builder.field("type", field.`type`)

    field.boost.foreach(builder.field("boost", _))
    field.depthLimit.foreach(builder.field("depth_limit", _))
    field.docValues.foreach(builder.field("doc_values", _))
    field.eagerGlobalOrdinals.foreach(builder.field("eager_global_ordinals", _))
    field.ignoreAbove.foreach(builder.field("ignore_above", _))
    field.index.foreach(builder.field("index", _))
    field.indexOptions.foreach(builder.field("index_options", _))
    field.nullValue.foreach(builder.field("null_value", _))
    field.similarity.foreach(builder.field("similarity", _))
    field.splitQueriesOnWhitespace.foreach(builder.field("split_queries_on_whitespace", _))
    field.preserveLeafArrays.foreach(builder.field("preserve_leaf_arrays", _))
    field.passthroughPriority.foreach { priority =>
      builder.startObject("passthrough")
      builder.field("priority", priority)
      builder.endObject()
    }
    if (field.timeSeriesDimensions.nonEmpty) builder.array("time_series_dimensions", field.timeSeriesDimensions.toList)
    if (field.properties.nonEmpty) {
      builder.startObject("properties")
      field.properties.foreach { property =>
        builder.rawField(property.name, ElasticFieldBuilderFn(property))
      }
      builder.endObject()
    }

    builder.endObject()
  }
}
