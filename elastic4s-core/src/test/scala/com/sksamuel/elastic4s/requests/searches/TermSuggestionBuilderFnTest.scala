package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.handlers.searches.suggestion.TermSuggestionBuilderFn
import com.sksamuel.elastic4s.requests.searches.suggestion.TermSuggestion
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.annotation.nowarn

@nowarn("cat=deprecation")
class TermSuggestionBuilderFnTest extends AnyFunSuite with Matchers {

  test("term suggestion does not write the deprecated lowercase_terms") {
    val suggestion = TermSuggestion("s", "names").text("culdpaly").lowercaseTerms(true).maxEdits(2)
    TermSuggestionBuilderFn(suggestion).string shouldBe
      """{"text":"culdpaly","term":{"field":"names","max_edits":2}}"""
  }

  test("term suggestion writes accuracy") {
    val suggestion = TermSuggestion("s", "names").text("culdpaly").accuracy(0.6)
    TermSuggestionBuilderFn(suggestion).string shouldBe
      """{"text":"culdpaly","term":{"field":"names","accuracy":0.6}}"""
  }

  test("term suggestion does not write accuracy when it is not set") {
    TermSuggestionBuilderFn(TermSuggestion("s", "names").text("culdpaly")).string shouldBe
      """{"text":"culdpaly","term":{"field":"names"}}"""
  }
}
