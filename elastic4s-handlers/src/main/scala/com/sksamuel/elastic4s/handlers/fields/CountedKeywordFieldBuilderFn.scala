package com.sksamuel.elastic4s.handlers.fields

import com.sksamuel.elastic4s.fields.CountedKeywordField
import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}

object CountedKeywordFieldBuilderFn {
  def toField(name: String, values: Map[String, Any]): CountedKeywordField = CountedKeywordField(
    name,
    values.get("index").map(_.asInstanceOf[Boolean]),
    values.get("store").map(_.asInstanceOf[Boolean])
  )

  def build(field: CountedKeywordField): XContentBuilder = {
    val builder = XContentFactory.jsonBuilder()
    builder.field("type", field.`type`)
    field.index.foreach(builder.field("index", _))
    field.store.foreach(builder.field("store", _))
    builder.endObject()
  }
}
