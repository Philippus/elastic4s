package com.sksamuel.elastic4s.requests.searches.queries

import com.sksamuel.elastic4s.ElasticApi.*
import com.sksamuel.elastic4s.handlers.searches.queries.QueryBuilderFn
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class BoolQueryAdjustPureNegativeTest extends AnyFunSuite with Matchers {

  test("bool query should write adjust_pure_negative when it is set to false") {
    QueryBuilderFn(boolQuery().not(termQuery("a", "b")).adjustPureNegative(false)).string shouldBe
      """{"bool":{"must_not":[{"term":{"a":{"value":"b"}}}],"adjust_pure_negative":false}}"""
  }

  test("bool query should write adjust_pure_negative when it is set to true") {
    QueryBuilderFn(boolQuery().not(termQuery("a", "b")).adjustPureNegative(true)).string shouldBe
      """{"bool":{"must_not":[{"term":{"a":{"value":"b"}}}],"adjust_pure_negative":true}}"""
  }

  test("bool query should not write adjust_pure_negative when it is not set") {
    QueryBuilderFn(boolQuery().not(termQuery("a", "b"))).string shouldBe
      """{"bool":{"must_not":[{"term":{"a":{"value":"b"}}}]}}"""
  }
}
