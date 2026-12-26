package com.sksamuel.elastic4s.requests.searches.queries

import com.sksamuel.elastic4s.handlers.searches.queries.text.QueryStringBodyFn
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.annotation.nowarn

@nowarn("cat=deprecation")
class QueryStringBodyFnTest extends AnyFunSuite with Matchers {

  test("query_string does not write auto_generate_phrase_queries") {
    QueryStringBodyFn(QueryStringQuery("abc").autoGeneratePhraseQueries(true)).string shouldBe
      """{"query_string":{"query":"abc"}}"""
  }
}
