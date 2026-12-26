package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.ElasticApi.*
import com.sksamuel.elastic4s.requests.searches.aggs.{
  ChildrenAggregation,
  CompositeAggregation,
  MultiTermsAggregation,
  SamplerAggregation,
  SigTextAggregation,
  TermsValueSource
}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class BucketAggregationMetaPlacementTest extends AnyFunSuite with Matchers {

  private val meta = Map[String, AnyRef]("owner" -> "me")

  test("children aggregation should write meta as a sibling of the children object") {
    val search = SearchRequest("myindex").aggs(ChildrenAggregation("agg", "answer").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"children":{"type":"answer"},"meta":{"owner":"me"}}}}"""
  }

  test("children aggregation should write meta after the sub aggregations") {
    val search = SearchRequest("myindex").aggs(
      ChildrenAggregation("agg", "answer").subAggregations(termsAgg("sub", "f")).metadata(meta)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"children":{"type":"answer"},"aggs":{"sub":{"terms":{"field":"f"}}},"meta":{"owner":"me"}}}}"""
  }

  test("composite aggregation should write meta as a sibling of the composite object") {
    val search = SearchRequest("myindex").aggs(
      CompositeAggregation("agg", sources = Seq(TermsValueSource("s1", field = Some("f1")))).metadata(meta)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"composite":{"sources":[{"s1":{"terms":{"field":"f1"}}}]},"meta":{"owner":"me"}}}}"""
  }

  test("composite aggregation should write meta after the sub aggregations") {
    val search = SearchRequest("myindex").aggs(
      CompositeAggregation("agg", sources = Seq(TermsValueSource("s1", field = Some("f1"))))
        .subAggregations(termsAgg("sub", "f"))
        .metadata(meta)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"composite":{"sources":[{"s1":{"terms":{"field":"f1"}}}]},"aggs":{"sub":{"terms":{"field":"f"}}},"meta":{"owner":"me"}}}}"""
  }

  test("multi_terms aggregation should write meta as a sibling of the multi_terms object") {
    val search = SearchRequest("myindex").aggs(
      MultiTermsAggregation("agg").terms(
        MultiTermsAggregation.Term(Some("f1")),
        MultiTermsAggregation.Term(Some("f2"))
      ).metadata(meta)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"multi_terms":{"terms":[{"field":"f1"},{"field":"f2"}]},"meta":{"owner":"me"}}}}"""
  }

  test("multi_terms aggregation should write meta after the sub aggregations") {
    val search = SearchRequest("myindex").aggs(
      MultiTermsAggregation("agg")
        .terms(MultiTermsAggregation.Term(Some("f1")), MultiTermsAggregation.Term(Some("f2")))
        .subAggregations(termsAgg("sub", "f"))
        .metadata(meta)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"multi_terms":{"terms":[{"field":"f1"},{"field":"f2"}]},"aggs":{"sub":{"terms":{"field":"f"}}},"meta":{"owner":"me"}}}}"""
  }

  test("sampler aggregation should write meta as a sibling of the sampler object") {
    val search = SearchRequest("myindex").aggs(SamplerAggregation("agg", shardSize = Some(100)).metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"sampler":{"shard_size":100},"meta":{"owner":"me"}}}}"""
  }

  test("sampler aggregation should write meta after the sub aggregations") {
    val search = SearchRequest("myindex").aggs(
      SamplerAggregation("agg", shardSize = Some(100)).subAggregations(termsAgg("sub", "f")).metadata(meta)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"sampler":{"shard_size":100},"aggs":{"sub":{"terms":{"field":"f"}}},"meta":{"owner":"me"}}}}"""
  }

  test("significant_terms aggregation should write meta as a sibling of the significant_terms object") {
    val search = SearchRequest("myindex").aggs(sigTermsAggregation("agg").field("f").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"significant_terms":{"field":"f"},"meta":{"owner":"me"}}}}"""
  }

  test("significant_terms aggregation should write meta after the sub aggregations") {
    val search = SearchRequest("myindex").aggs(
      sigTermsAggregation("agg").field("f").subAggregations(termsAgg("sub", "g")).metadata(meta)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"significant_terms":{"field":"f"},"aggs":{"sub":{"terms":{"field":"g"}}},"meta":{"owner":"me"}}}}"""
  }

  test("significant_text aggregation should write meta as a sibling of the significant_text object") {
    val search = SearchRequest("myindex").aggs(SigTextAggregation("agg").field("f").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"significant_text":{"field":"f"},"meta":{"owner":"me"}}}}"""
  }

  test("significant_text aggregation should write meta after the sub aggregations") {
    val search = SearchRequest("myindex").aggs(
      SigTextAggregation("agg").field("f").subAggregations(termsAgg("sub", "g")).metadata(meta)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"significant_text":{"field":"f"},"aggs":{"sub":{"terms":{"field":"g"}}},"meta":{"owner":"me"}}}}"""
  }

  test("terms aggregation should write meta as a sibling of the terms object") {
    val search = SearchRequest("myindex").aggs(termsAgg("agg", "f").metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"terms":{"field":"f"},"meta":{"owner":"me"}}}}"""
  }

  test("terms aggregation should write meta after the sub aggregations") {
    val search =
      SearchRequest("myindex").aggs(termsAgg("agg", "f").subAggregations(termsAgg("sub", "g")).metadata(meta))
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"agg":{"terms":{"field":"f"},"aggs":{"sub":{"terms":{"field":"g"}}},"meta":{"owner":"me"}}}}"""
  }
}
