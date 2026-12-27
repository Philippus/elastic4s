package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.ElasticDsl.scriptSort
import com.sksamuel.elastic4s.handlers.searches.queries.sort.SortBuilderFn
import com.sksamuel.elastic4s.requests.script.{Script, ScriptType}
import com.sksamuel.elastic4s.requests.searches.sort.ScriptSortType
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class ScriptSortBuilderFnTest extends AnyFunSuite with Matchers {

  test("script sort writes a stored script under the id key") {
    val request = scriptSort(Script("my-stored").scriptType(ScriptType.Stored)).typed(ScriptSortType.Number)
    SortBuilderFn(request).string shouldBe """{"_script":{"script":{"id":"my-stored"},"type":"number"}}"""
  }

  test("script sort writes raw params and options") {
    val script  = Script("doc['a'].value * params.f")
      .lang("painless")
      .params(Map("n" -> 2))
      .paramRaw("o", """{"x":1}""")
      .copy(options = Map("content_type" -> "application/json;charset=utf-8"))
    val request = scriptSort(script).typed(ScriptSortType.Number)
    SortBuilderFn(request).string shouldBe
      """{"_script":{"script":{"source":"doc['a'].value * params.f","lang":"painless","params":{"n":2,"o":{"x":1}},"options":{"content_type":"application/json;charset=utf-8"}},"type":"number"}}"""
  }
}
