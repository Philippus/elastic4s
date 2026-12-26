package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.requests.searches.aggs.{
  ExtendedStatsAggregation, PercentilesAggregation, ScriptedMetricAggregation
}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class MetricAggregationMetaPlacementTest extends AnyFunSuite with Matchers {

  test("extended_stats should write meta next to the aggregation") {
    val search = SearchRequest("myindex").aggs(
      ExtendedStatsAggregation("stats", field = Some("price")).metadata(Map("owner" -> "me"))
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"stats":{"extended_stats":{"field":"price"},"meta":{"owner":"me"}}}}"""
  }

  test("percentiles should write meta next to the aggregation") {
    val search = SearchRequest("myindex").aggs(
      PercentilesAggregation("p", field = Some("price")).percents(50, 99).metadata(Map("owner" -> "me"))
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"p":{"percentiles":{"field":"price","percents":[50.0,99.0]},"meta":{"owner":"me"}}}}"""
  }

  test("scripted_metric should write meta next to the aggregation") {
    val search = SearchRequest("myindex").aggs(
      ScriptedMetricAggregation("sm")
        .initScript("a")
        .mapScript("b")
        .combineScript("c")
        .reduceScript("d")
        .metadata(Map("owner" -> "me"))
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"sm":{"scripted_metric":{"init_script":"a","map_script":"b","combine_script":"c","reduce_script":"d"},"meta":{"owner":"me"}}}}"""
  }
}
