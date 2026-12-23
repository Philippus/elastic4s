package com.sksamuel.elastic4s.handlers.common

import com.sksamuel.elastic4s.requests.common.FetchSourceContext

object FetchSourceContextQueryParameterFn {
  def apply(context: FetchSourceContext): Map[String, String] = {
    val map = scala.collection.mutable.Map.empty[String, String]
    if (context.fetchSource) {
      map.put("_source", "true")
      if (context.includes.nonEmpty)
        map.put("_source_includes", context.includes.mkString(","))
      if (context.excludes.nonEmpty)
        map.put("_source_excludes", context.excludes.mkString(","))
      context.excludeVectors.foreach(v => map.put("_source_exclude_vectors", v.toString))
    } else
      map.put("_source", "false")
    map.toMap
  }
}
