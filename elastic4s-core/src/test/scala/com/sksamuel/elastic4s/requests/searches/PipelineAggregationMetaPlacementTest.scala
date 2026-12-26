package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.ElasticApi.*
import com.sksamuel.elastic4s.requests.script.Script
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class PipelineAggregationMetaPlacementTest extends AnyFunSuite with Matchers {

  private val meta = Map[String, AnyRef]("owner" -> "me")

  test("max_bucket aggregation should write meta as a sibling of the max_bucket object") {
    val search = SearchRequest("myindex").aggs(maxBucketAgg("agg", "sales>total").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"max_bucket":{"buckets_path":"sales>total"},"meta":{"owner":"me"}}}}"""
  }

  test("sum_bucket aggregation should write meta as a sibling of the sum_bucket object") {
    val search = SearchRequest("myindex").aggs(sumBucketAggregation("agg", "sales>total").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"sum_bucket":{"buckets_path":"sales>total"},"meta":{"owner":"me"}}}}"""
  }

  test("bucket_script aggregation should write meta as a sibling of the bucket_script object") {
    val search = SearchRequest("myindex").aggs(
      bucketScriptAggregation("agg", Script("params.a * 2"), Map("a" -> "total")).metadata(meta)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"bucket_script":{"buckets_path":{"a":"total"},"script":"params.a * 2"},"meta":{"owner":"me"}}}}"""
  }

  test("bucket_selector aggregation should write meta as a sibling of the bucket_selector object") {
    val search = SearchRequest("myindex").aggs(
      bucketSelectorAggregation("agg", Script("params.a > 2"), Map("a" -> "total")).metadata(meta)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"bucket_selector":{"buckets_path":{"a":"total"},"script":{"source":"params.a > 2"}},"meta":{"owner":"me"}}}}"""
  }
}
