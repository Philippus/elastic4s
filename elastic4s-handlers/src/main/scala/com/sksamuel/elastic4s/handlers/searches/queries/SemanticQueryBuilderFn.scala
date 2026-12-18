package com.sksamuel.elastic4s.handlers.searches.queries

import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}
import com.sksamuel.elastic4s.requests.searches.queries.SemanticQuery

object SemanticQueryBuilderFn {
  def apply(q: SemanticQuery): XContentBuilder = {
    val builder = XContentFactory.jsonBuilder()
    builder.startObject("semantic")
    builder.field("field", q.field)
    builder.field("query", q.query)
    q.boost.foreach(builder.field("boost", _))
    q.queryName.foreach(builder.field("_name", _))
    q.lenient.foreach(builder.field("lenient", _))
    builder.endObject()
    builder
  }
}
