package com.sksamuel.elastic4s.requests.searches.aggs.builders

import com.sksamuel.elastic4s.handlers
import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}
import com.sksamuel.elastic4s.requests.searches.aggs.{AggMetaDataFn, ValueCountAggregation}

object ValueCountAggregationBuilder {
  def apply(agg: ValueCountAggregation): XContentBuilder = {
    val builder = XContentFactory.obj()
    builder.startObject("value_count")
    agg.field.foreach(builder.field("field", _))
    agg.script.foreach { script =>
      builder.rawField("script", handlers.script.ScriptBuilderFn(script))
    }
    builder.endObject()
    AggMetaDataFn(agg, builder)
    builder.endObject()
  }
}
