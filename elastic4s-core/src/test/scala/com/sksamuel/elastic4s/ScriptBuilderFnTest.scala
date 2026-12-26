package com.sksamuel.elastic4s

import com.sksamuel.elastic4s.handlers.script
import com.sksamuel.elastic4s.handlers.script.ScriptBuilderFn
import com.sksamuel.elastic4s.requests.script.{Script, ScriptType}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class ScriptBuilderFnTest extends AnyFunSuite with Matchers {

  test("should handle recursive maps") {
    ScriptBuilderFn(Script(
      "myscript",
      params = Map("a" -> 1.2, "b" -> Map("c" -> true, "d" -> List(Map("e" -> 3))))
    )).string shouldBe
      """{"source":"myscript","params":{"a":1.2,"b":{"c":true,"d":[{"e":3}]}}}"""
  }

  test("should handle lists of maps") {
    script.ScriptBuilderFn(Script(
      "myscript",
      params = Map("a" -> 1.2, "b" -> Map("c" -> true, "d" -> List(Map("e" -> 3))))
    )).string shouldBe
      """{"source":"myscript","params":{"a":1.2,"b":{"c":true,"d":[{"e":3}]}}}"""
  }

  test("should handle recursive lists") {
    script.ScriptBuilderFn(Script("myscript", params = Map("a" -> List(List(List("foo")))))).string shouldBe
      """{"source":"myscript","params":{"a":[[["foo"]]]}}"""
  }

  test("should handle maps of lists") {
    script.ScriptBuilderFn(Script("myscript", params = Map("a" -> List(3, 2, 1)))).string shouldBe
      """{"source":"myscript","params":{"a":[3,2,1]}}"""
  }

  test("should handle mixed lists") {
    script.ScriptBuilderFn(Script(
      "myscript",
      params = Map("a" -> List(List(true, 1.2, List("foo"), Map("w" -> "wibble"))))
    )).string shouldBe
      """{"source":"myscript","params":{"a":[[true,1.2,["foo"],{"w":"wibble"}]]}}"""
  }

  test("should handle stored scripts") {
    script.ScriptBuilderFn(Script(
      "convert_currency",
      scriptType = ScriptType.Stored,
      params = Map("field" -> "price", "conversion_rate" -> 0.835526591)
    )).string shouldBe
      """{"id":"convert_currency","params":{"field":"price","conversion_rate":0.835526591}}"""
  }

  test("should handle a mix of parameters and raw parameters") {

    case class TestParam(x: Double)
    implicit object TestParamSerializer extends ParamSerializer[TestParam] {
      override def json(t: TestParam): String = s"""{"x":${t.x}}"""
    }

    script.ScriptBuilderFn(
      Script("mix_script")
        .params("testParam" -> 100)
        .paramsRaw("testRawParam" -> """{"abc":"def"}""")
        .paramsObject("testObjectParam" -> TestParam(4.5D))
    ).string shouldBe
      """{"source":"mix_script","params":{"testParam":100,"testRawParam":{"abc":"def"},"testObjectParam":{"x":4.5}}}"""
  }

  test("should write the options of a script") {
    ScriptBuilderFn(Script("myscript", options = Map("content_type" -> "application/json"))).string shouldBe
      """{"source":"myscript","options":{"content_type":"application/json"}}"""
  }

  test("should not write params as options") {
    ScriptBuilderFn(Script(
      "myscript",
      params = Map("a" -> 1),
      options = Map("content_type" -> "text/plain")
    )).string shouldBe
      """{"source":"myscript","params":{"a":1},"options":{"content_type":"text/plain"}}"""
  }
}
