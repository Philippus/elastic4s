package com.sksamuel.elastic4s.handlers.searches.queries

import com.sksamuel.elastic4s.handlers.searches.queries.nested.InnerHitQueryBodyBuilder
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
    q.inner.foreach(inner => builder.field("inner_hits", InnerHitQueryBodyBuilder.toJson(inner)))
    builder.endObject()
    builder
  }
}
