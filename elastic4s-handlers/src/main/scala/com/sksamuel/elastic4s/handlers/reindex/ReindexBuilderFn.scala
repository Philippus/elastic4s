package com.sksamuel.elastic4s.handlers.reindex

import com.sksamuel.elastic4s.handlers
import com.sksamuel.elastic4s.handlers.searches.queries
import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}
import com.sksamuel.elastic4s.requests.common.VersionType
import com.sksamuel.elastic4s.requests.reindex.ReindexRequest

object ReindexBuilderFn {

  def apply(request: ReindexRequest): XContentBuilder = {
    require(
      request.remoteApiKey.isEmpty || !request.remoteHeaders.keys.exists(_.equalsIgnoreCase("Authorization")),
      "remoteApiKey cannot be combined with an Authorization entry in remoteHeaders"
    )
    require(
      !request.createOnly.contains(true) || request.versionType.forall(_ == VersionType.Internal),
      "createOnly only supports the internal version type, use createOnly(false) for external versioning"
    )

    val builder = XContentFactory.obj()

    request.proceedOnConflicts.foreach {
      case true  => builder.field("conflicts", "proceed")
      case false => builder.field("conflicts", "abort")
    }

    request.maxDocs.foreach(builder.field("max_docs", _))

    request.script.foreach { script =>
      builder.rawField("script", handlers.script.ScriptBuilderFn(script))
    }

    builder.startObject("source")

    request.slice.foreach { slice =>
      builder.startObject("slice")
      builder.field("id", slice.id)
      builder.field("max", slice.max)
      builder.endObject()
    }

    request.size.foreach(builder.field("size", _))

    request.remoteHost.foreach { host =>
      builder.startObject("remote")
      builder.field("host", host)
      request.remoteUser.foreach(builder.field("username", _))
      request.remotePass.foreach(builder.field("password", _))
      request.remoteApiKey.foreach(builder.field("api_key", _))
      if (request.remoteHeaders.nonEmpty) {
        builder.startObject("headers")
        request.remoteHeaders.foreach { case (name, value) => builder.field(name, value) }
        builder.endObject()
      }
      request.remoteSocketTimeout.foreach(timeout => builder.field("socket_timeout", s"${timeout.toMillis}ms"))
      request.remoteConnectTimeout.foreach(timeout => builder.field("connect_timeout", s"${timeout.toMillis}ms"))
      builder.endObject()
    }

    builder.array("index", request.sourceIndexes.array)

    request.filter.foreach(q => builder.rawField("query", queries.QueryBuilderFn(q)))
    // end source
    builder.endObject()

    builder.startObject("dest")
    builder.field("index", request.targetIndex.name)

    request.versionType.foreach(versionType =>
      builder.field("version_type", handlers.VersionTypeHttpString(versionType))
    )

    request.createOnly.foreach {
      case true  => builder.field("op_type", "create")
      case false => builder.field("op_type", "index")
    }

    request.pipeline.foreach(builder.field("pipeline", _))

    // end dest
    builder.endObject()
  }
}
