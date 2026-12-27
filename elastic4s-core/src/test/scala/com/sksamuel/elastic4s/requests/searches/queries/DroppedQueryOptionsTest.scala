package com.sksamuel.elastic4s.requests.searches.queries

import com.sksamuel.elastic4s.handlers.searches.queries.QueryBuilderFn
import com.sksamuel.elastic4s.requests.searches.term.TermsSetQuery
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.annotation.nowarn

@nowarn("cat=deprecation")
class DroppedQueryOptionsTest extends AnyFunSuite with Matchers {

  private def build(q: Query): String = QueryBuilderFn(q).string

  test("fuzzy should write rewrite inside the field object") {
    build(FuzzyQuery("name", "foo").rewrite("constant_score")) shouldBe
      """{"fuzzy":{"name":{"value":"foo","rewrite":"constant_score"}}}"""
  }

  test("query_string should write fuzzy_rewrite") {
    build(QueryStringQuery("foo").fuzzyRewrite("constant_score")) shouldBe
      """{"query_string":{"fuzzy_rewrite":"constant_score","query":"foo"}}"""
  }

  test("query_string should no longer write split_on_whitespace") {
    build(QueryStringQuery("foo").splitOnWhitespace(true)) shouldBe
      """{"query_string":{"query":"foo"}}"""
  }

  test("more_like_this should write an explicit fail_on_unsupported_field false") {
    build(MoreLikeThisQuery(List("a"), likeTexts = List("foo")).failOnUnsupportedField(false)) shouldBe
      """{"more_like_this":{"fields":["a"],"like":["foo"],"fail_on_unsupported_field":false}}"""
  }

  test("terms_set should write _name inside the field object") {
    build(TermsSetQuery("tags", Set("a"), minimumShouldMatchField = Some("n")).queryName("q")) shouldBe
      """{"terms_set":{"tags":{"terms":["a"],"_name":"q","minimum_should_match_field":"n"}}}"""
  }
}
