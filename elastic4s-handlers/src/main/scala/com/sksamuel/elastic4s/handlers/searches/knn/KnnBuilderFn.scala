package com.sksamuel.elastic4s.handlers.searches.knn

import com.sksamuel.elastic4s.handlers.searches.queries.QueryBuilderFn
import com.sksamuel.elastic4s.handlers.searches.queries.nested.InnerHitQueryBodyBuilder
import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}
import com.sksamuel.elastic4s.requests.searches.knn.Knn

object KnnBuilderFn {
  def apply(knn: Knn): XContentBuilder = {
    val builder: XContentBuilder = XContentFactory.jsonBuilder()
    builder.field("field", knn.field)
    knn.filter.foreach(filter => builder.rawField("filter", QueryBuilderFn(filter)))
    knn.k.foreach(builder.field("k", _))
    knn.numCandidates.foreach(builder.field("num_candidates", _))
    (knn.queryVectorBuilder, knn.lookupQueryVectorBuilder) match {
      case (Some(qvb), _)     =>
        builder.startObject("query_vector_builder")
        builder.startObject("text_embedding")
        qvb.modelId.foreach(builder.field("model_id", _))
        builder.field("model_text", qvb.modelText)
        builder.endObject()
        builder.endObject()
      case (None, Some(lqvb)) =>
        builder.startObject("query_vector_builder")
        builder.startObject("lookup")
        builder.field("id", lqvb.id)
        builder.field("index", lqvb.index)
        builder.field("path", lqvb.path)
        lqvb.routing.foreach(builder.field("routing", _))
        builder.endObject()
        builder.endObject()
      case (None, None)       =>
        builder.array("query_vector", knn.queryVector.toArray)
    }
    knn.visitPercentage.foreach(builder.field("visit_percentage", _))
    knn.similarity.foreach(builder.field("similarity", _))
    knn.boost.foreach(builder.field("boost", _))
    knn.queryName.foreach(builder.field("_name", _))
    knn.inner.foreach(inner => builder.field("inner_hits", InnerHitQueryBodyBuilder.toJson(inner)))
    knn.rescoreVector.foreach { rescoreVector =>
      builder.startObject("rescore_vector")
      builder.field("oversample", rescoreVector.oversample)
      builder.endObject()
    }
    builder.endObject()
  }
}
