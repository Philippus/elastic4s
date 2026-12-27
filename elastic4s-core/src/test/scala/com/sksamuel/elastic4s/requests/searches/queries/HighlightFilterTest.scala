package com.sksamuel.elastic4s.requests.searches.queries

import com.sksamuel.elastic4s.handlers.searches.{HighlightBuilderFn, HighlightFieldBuilderFn}
import com.sksamuel.elastic4s.requests.searches.{Highlight, HighlightField, HighlightOptions}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class HighlightFilterTest extends AnyFunSuite with Matchers {

  test("highlight options should write highlight_filter") {
    HighlightBuilderFn(Highlight(HighlightOptions().highlightFilter(true), Nil)).string shouldBe
      """{"highlight_filter":true}"""
  }

  test("highlight field should write highlight_filter") {
    HighlightFieldBuilderFn(HighlightField("text").highlightFilter(false)).string shouldBe
      """{"highlight_filter":false}"""
  }

  test("highlight should write highlight_filter at the top level and per field") {
    HighlightBuilderFn(
      Highlight(HighlightOptions().highlightFilter(true), Seq(HighlightField("text").highlightFilter(false)))
    ).string shouldBe """{"highlight_filter":true,"fields":{"text":{"highlight_filter":false}}}"""
  }
}
