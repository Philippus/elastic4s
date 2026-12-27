package com.sksamuel.elastic4s.handlers.searches.queries.sort

import com.sksamuel.elastic4s.EnumConversions
import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}
import com.sksamuel.elastic4s.requests.script.ScriptType
import com.sksamuel.elastic4s.requests.searches.sort.ScriptSort

object ScriptSortBuilderFn {

  def apply(scriptSort: ScriptSort): XContentBuilder = {

    val builder = XContentFactory.jsonBuilder().startObject("_script")

    val script = scriptSort.script
    builder.startObject("script")
    script.scriptType match {
      case ScriptType.Source => builder.field("source", script.script)
      case ScriptType.Stored => builder.field("id", script.script)
    }
    script.lang.foreach(builder.field("lang", _))
    if (script.params.nonEmpty || script.paramsRaw.nonEmpty) {
      builder.startObject("params")
      script.params.foreach { case (k, v) => builder.autofield(k, v) }
      script.paramsRaw.foreach { case (k, v) => builder.rawField(k, v) }
      builder.endObject()
    }
    if (script.options.nonEmpty) {
      builder.startObject("options")
      script.options.foreach { case (key, value) => builder.field(key, value) }
      builder.endObject()
    }
    builder.endObject()

    builder.field("type", scriptSort.scriptSortType.toString.toLowerCase)

    scriptSort.order.map(a => builder.field("order", EnumConversions.order(a)))
    scriptSort.sortMode.map(a => builder.field("mode", EnumConversions.sortMode(a)))
    scriptSort.nested.foreach(n => builder.rawField("nested", NestedSortBuilderFn(n)))

    builder.endObject()
  }
}
