package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.requests.searches.aggs.PercentileRanksAggregation
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class PercentileRanksAggregationBuilderTest extends AnyFunSuite with Matchers {

  test("PercentileRanksAggregationBuilder should build values and tdigest compression") {
    val search = SearchRequest("myindex").aggs(
      PercentileRanksAggregation("ranks").field("grade").values(95, 99, 99.9).compression(200)
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"ranks":{"percentile_ranks":{"field":"grade","values":[95.0,99.0,99.9],"tdigest":{"compression":200.0}}}}}"""
  }

  test("PercentileRanksAggregationBuilder should build keyed, hdr digits, format and missing") {
    val search = SearchRequest("myindex").aggs(
      PercentileRanksAggregation("ranks")
        .field("grade")
        .values(50, 75)
        .keyed(false)
        .format("0.00")
        .numberOfSignificantValueDigits(3)
        .missing("0")
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"ranks":{"percentile_ranks":{"field":"grade","format":"0.00","keyed":false,"values":[50.0,75.0],"hdr":{"number_of_significant_value_digits":3},"missing":"0"}}}}"""
  }

  test("PercentileRanksAggregationBuilder should write metadata next to the aggregation") {
    val search = SearchRequest("myindex").aggs(
      PercentileRanksAggregation("ranks").field("grade").values(95, 99).metadata(Map("owner" -> "me"))
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"ranks":{"percentile_ranks":{"field":"grade","values":[95.0,99.0]},"meta":{"owner":"me"}}}}"""
  }
}
