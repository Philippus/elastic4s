package com.sksamuel.elastic4s.requests.searches.queries

import com.sksamuel.elastic4s.handlers.searches.HighlightBuilderFn
import com.sksamuel.elastic4s.requests.searches.{Highlight, HighlightField, HighlightOptions}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class HighlightExplicitFieldOrderTest extends AnyFunSuite with Matchers {

  private val fields = Seq(HighlightField("b").fragmentSize(5), HighlightField("a"))

  test("fields are written as an array of single key objects in declared order when useExplicitFieldOrder is true") {
    HighlightBuilderFn(Highlight(HighlightOptions().useExplicitFieldOrder(true), fields)).string shouldBe
      """{"fields":[{"b":{"fragment_size":5}},{"a":{}}]}"""
  }

  test("fields are written as an object when useExplicitFieldOrder is false") {
    HighlightBuilderFn(Highlight(HighlightOptions().useExplicitFieldOrder(false), fields)).string shouldBe
      """{"fields":{"b":{"fragment_size":5},"a":{}}}"""
  }

  test("fields are written as an object when useExplicitFieldOrder is unset") {
    HighlightBuilderFn(Highlight(HighlightOptions(), fields)).string shouldBe
      """{"fields":{"b":{"fragment_size":5},"a":{}}}"""
  }
}
