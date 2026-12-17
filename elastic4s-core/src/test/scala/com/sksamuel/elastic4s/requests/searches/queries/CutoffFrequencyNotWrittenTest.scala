package com.sksamuel.elastic4s.requests.searches.queries

import com.sksamuel.elastic4s.handlers.searches.queries.text.{MatchQueryBuilderFn, MultiMatchBodyFn}
import com.sksamuel.elastic4s.requests.searches.queries.matches.{FieldWithOptionalBoost, MatchQuery, MultiMatchQuery}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class CutoffFrequencyNotWrittenTest extends AnyFunSuite with Matchers {

  test("match query does not write cutoff_frequency") {
    MatchQueryBuilderFn(MatchQuery("f", "v", cutoffFrequency = Some(0.2D))).string shouldBe
      """{"match":{"f":{"query":"v"}}}"""
  }

  test("multi_match query does not write cutoff_frequency") {
    MultiMatchBodyFn(
      MultiMatchQuery("v", cutoffFrequency = Some(0.2D), fields = Seq(FieldWithOptionalBoost("f", None)))
    ).string should not include "cutoff_frequency"
  }
}
