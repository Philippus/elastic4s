package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.ElasticApi.*
import com.sksamuel.elastic4s.requests.script.Script
import com.sksamuel.elastic4s.requests.searches.aggs.pipeline.GapPolicy
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class PipelineAggregationOptionsTest extends AnyFunSuite with Matchers {

  test("max_bucket aggregation should write format and gap_policy") {
    val search = SearchRequest("myindex").aggs(
      maxBucketAgg("agg", "sales>total").format("0.00").gapPolicy(GapPolicy.INSERT_ZEROS)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"max_bucket":{"buckets_path":"sales>total","format":"0.00","gap_policy":"insert_zeros"}}}}"""
  }

  test("sum_bucket aggregation should write format and gap_policy") {
    val search = SearchRequest("myindex").aggs(
      sumBucketAggregation("agg", "sales>total").format("0.00").gapPolicy(GapPolicy.SKIP)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"sum_bucket":{"buckets_path":"sales>total","format":"0.00","gap_policy":"skip"}}}}"""
  }

  test("bucket_script aggregation should write gap_policy") {
    val search = SearchRequest("myindex").aggs(
      bucketScriptAggregation("agg", Script("params.a * 2"), Map("a" -> "total"))
        .format("0.00")
        .gapPolicy(GapPolicy.SKIP)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"bucket_script":{"buckets_path":{"a":"total"},"format":"0.00","gap_policy":"skip","script":"params.a * 2"}}}}"""
  }

  test("bucket_selector aggregation should write gap_policy") {
    val search = SearchRequest("myindex").aggs(
      bucketSelectorAggregation("agg", Script("params.a > 2"), Map("a" -> "total")).gapPolicy(GapPolicy.INSERT_ZEROS)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"bucket_selector":{"buckets_path":{"a":"total"},"gap_policy":"insert_zeros","script":{"source":"params.a > 2"}}}}}"""
  }

  test("max_bucket aggregation without options should only write buckets_path") {
    val search = SearchRequest("myindex").aggs(maxBucketAgg("agg", "sales>total"))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"max_bucket":{"buckets_path":"sales>total"}}}}"""
  }
}
