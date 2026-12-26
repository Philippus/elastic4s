package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.ElasticApi.*
import com.sksamuel.elastic4s.requests.searches.aggs.{TopMetricsAggregation, WeightedAvgField}
import com.sksamuel.elastic4s.requests.searches.sort.FieldSort
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class SimpleMetricAggregationMetaPlacementTest extends AnyFunSuite with Matchers {

  private val meta = Map[String, AnyRef]("owner" -> "me")

  test("avg aggregation should write meta as a sibling of the avg object") {
    val search = SearchRequest("myindex").aggs(avgAgg("agg", "f").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"avg":{"field":"f"},"meta":{"owner":"me"}}}}"""
  }

  test("cardinality aggregation should write meta as a sibling of the cardinality object") {
    val search = SearchRequest("myindex").aggs(cardinalityAgg("agg", "f").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"cardinality":{"field":"f"},"meta":{"owner":"me"}}}}"""
  }

  test("max aggregation should write meta as a sibling of the max object") {
    val search = SearchRequest("myindex").aggs(maxAgg("agg", "f").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"max":{"field":"f"},"meta":{"owner":"me"}}}}"""
  }

  test("min aggregation should write meta as a sibling of the min object") {
    val search = SearchRequest("myindex").aggs(minAgg("agg", "f").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"min":{"field":"f"},"meta":{"owner":"me"}}}}"""
  }

  test("stats aggregation should write meta as a sibling of the stats object") {
    val search = SearchRequest("myindex").aggs(statsAggregation("agg").field("f").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"stats":{"field":"f"},"meta":{"owner":"me"}}}}"""
  }

  test("sum aggregation should write meta as a sibling of the sum object") {
    val search = SearchRequest("myindex").aggs(sumAgg("agg", "f").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"sum":{"field":"f"},"meta":{"owner":"me"}}}}"""
  }

  test("value_count aggregation should write meta as a sibling of the value_count object") {
    val search = SearchRequest("myindex").aggs(valueCountAgg("agg", "f").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"value_count":{"field":"f"},"meta":{"owner":"me"}}}}"""
  }

  test("weighted_avg aggregation should write meta as a sibling of the weighted_avg object") {
    val search = SearchRequest("myindex").aggs(
      weightedAvgAgg("agg", WeightedAvgField(field = Some("v")), WeightedAvgField(field = Some("w"))).metadata(meta)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"weighted_avg":{"weight":{"field":"w"},"value":{"field":"v"}},"meta":{"owner":"me"}}}}"""
  }

  test("top_hits aggregation should write meta as a sibling of the top_hits object") {
    val search = SearchRequest("myindex").aggs(topHitsAgg("agg").size(3).metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"top_hits":{"size":3},"meta":{"owner":"me"}}}}"""
  }

  test("top_metrics aggregation should write meta as a sibling of the top_metrics object") {
    val search = SearchRequest("myindex").aggs(
      TopMetricsAggregation("agg", metrics = List("m"), sort = Some(FieldSort("s"))).metadata(meta)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"top_metrics":{"metrics":{"field":"m"},"sort":{"s":{"order":"asc"}}},"meta":{"owner":"me"}}}}"""
  }
}
