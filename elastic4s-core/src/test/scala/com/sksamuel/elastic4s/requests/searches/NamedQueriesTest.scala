package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.ElasticDsl.*
import com.sksamuel.elastic4s.handlers.searches.queries.{FunctionScoreQueryBuilderFn, ScoreFunctionBuilderFn}
import com.sksamuel.elastic4s.requests.script.Script
import com.sksamuel.elastic4s.requests.searches.aggs.responses.JacksonSupport
import com.sksamuel.elastic4s.requests.searches.queries.funcscorer.WeightScore
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class NamedQueriesTest extends AnyFunSuite with Matchers {

  test("score functions write _name") {
    ScoreFunctionBuilderFn(weightScore(2).name("w")).string shouldBe """{"weight":2.0,"_name":"w"}"""
    ScoreFunctionBuilderFn(randomScore(1).name("r")).string should include(""""_name":"r"""")
    ScoreFunctionBuilderFn(scriptScore(Script("1")).name("s")).string should include(""""_name":"s"""")
    ScoreFunctionBuilderFn(fieldFactorScore("f").name("ff")).string should include(""""_name":"ff"""")
    ScoreFunctionBuilderFn(gaussianScore("f", "1", "2").name("g")).string should include(""""_name":"g"""")
    ScoreFunctionBuilderFn(linearScore("f", "1", "2").name("l")).string should include(""""_name":"l"""")
    ScoreFunctionBuilderFn(exponentialScore("f", "1", "2").name("e")).string should include(""""_name":"e"""")
  }

  test("score functions without a name do not write _name") {
    ScoreFunctionBuilderFn(WeightScore(2)).string shouldBe """{"weight":2.0}"""
  }

  test("function_score query writes the function name next to the filter") {
    val q = functionScoreQuery().functions(weightScore(2).filter(termQuery("a", "b")).name("w"))
    FunctionScoreQueryBuilderFn(q).string shouldBe
      """{"function_score":{"functions":[{"weight":2.0,"filter":{"term":{"a":{"value":"b"}}},"_name":"w"}]}}"""
  }

  test("search request sends include_named_queries_score") {
    val request = search("idx").includeNamedQueriesScore(true)
    SearchHandlers.SearchHandler.build(request).params shouldBe Map("include_named_queries_score" -> "true")
  }

  private def hit(matched: String): SearchHit =
    JacksonSupport.mapper.readValue(
      s"""{"_id":"1","_index":"i","_score":1.0,"_source":{},"matched_queries":$matched}""",
      classOf[SearchHit]
    )

  test("matched_queries array is parsed") {
    val h = hit("""["a","b"]""")
    h.matchedQueries shouldBe Some(Set("a", "b"))
    h.matchedQueriesScores shouldBe Map.empty
  }

  test("matched_queries object is parsed with scores") {
    val h = hit("""{"a":1.5,"b":2.0}""")
    h.matchedQueries shouldBe Some(Set("a", "b"))
    h.matchedQueriesScores shouldBe Map("a" -> 1.5, "b" -> 2.0)
  }

  test("matched_queries absent is None") {
    val h =
      JacksonSupport.mapper.readValue("""{"_id":"1","_index":"i","_score":1.0,"_source":{}}""", classOf[SearchHit])
    h.matchedQueries shouldBe None
    h.matchedQueriesScores shouldBe Map.empty
  }
}
