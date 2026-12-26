package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.requests.script.Script
import com.sksamuel.elastic4s.requests.searches.aggs.{
  CompositeAggregation,
  DateHistogramValueSource,
  GeoBoundingBox,
  GeoTileGridValueSource,
  HistogramValueSource,
  TermsValueSource
}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class CompositeAggregationBuilderTest extends AnyFunSuite with Matchers {

  test("CompositeAggregationBuilder should build simple terms-valued composites") {
    val search = SearchRequest("myindex").aggs(
      CompositeAggregation(
        "comp",
        sources = Seq(
          TermsValueSource("s1", field = Some("f1"))
        )
      )
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"comp":{"composite":{"sources":[{"s1":{"terms":{"field":"f1"}}}]}}}}"""
  }

  test("CompositeAggregationBuilder should terms-valued composites with multiple terms") {
    val search = SearchRequest("myindex").aggs(
      CompositeAggregation(
        "comp",
        sources = Seq(
          TermsValueSource("s1", field = Some("f1")),
          TermsValueSource("s2", field = Some("f2"))
        )
      )
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"comp":{"composite":{"sources":[{"s1":{"terms":{"field":"f1"}}},{"s2":{"terms":{"field":"f2"}}}]}}}}"""
  }

  test("CompositeAggregationBuilder should build script-valued composites") {
    val search = SearchRequest("myindex").aggs(
      CompositeAggregation(
        "comp",
        sources = Seq(
          TermsValueSource("s1", script = Some(Script("doc['product'].value")))
        )
      )
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"comp":{"composite":{"sources":[{"s1":{"terms":{"script":{"source":"doc['product'].value"}}}}]}}}}"""
  }

  test("CompositeAggregationBuilder should respect all possible value types and attributes") {
    val search = SearchRequest("myindex").aggs(
      CompositeAggregation(
        "comp",
        sources = Seq(
          TermsValueSource("s1", field = Some("f1"), order = Some("desc"), missingBucket = true),
          HistogramValueSource("s2", 5, field = Some("f2"), order = Some("desc"), missingBucket = true),
          DateHistogramValueSource(
            "s3",
            interval = Some("5d"),
            field = Some("f3"),
            order = Some("desc"),
            timeZone = Some("+01:00"),
            missingBucket = true
          ),
          GeoTileGridValueSource(
            "s4",
            field = Some("f4"),
            precision = Some(10),
            bounds = Some(GeoBoundingBox(GeoPoint(1, 2), GeoPoint(3, 4))),
            order = Some("desc"),
            missingBucket = true
          )
        )
      )
    )

    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"comp":{"composite":{"sources":[{"s1":{"terms":{"field":"f1","order":"desc","missing_bucket":true}}},{"s2":{"histogram":{"field":"f2","order":"desc","missing_bucket":true,"interval":5}}},{"s3":{"date_histogram":{"field":"f3","order":"desc","missing_bucket":true,"time_zone":"+01:00"}}},{"s4":{"geotile_grid":{"field":"f4","order":"desc","missing_bucket":true,"precision":10,"bounds":{"top_left":[2.0,1.0],"bottom_right":[4.0,3.0]}}}}]}}}}"""
  }

  test("CompositeAggregationBuilder should build simple terms-valued composites with after parameters") {
    val search = SearchRequest("myindex").aggs(
      CompositeAggregation(
        "comp",
        sources = Seq(
          TermsValueSource("s1", field = Some("f1"))
        ),
        after = Some(Map("myafter1" -> 1, "myafter2" -> "2"))
      )
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"comp":{"composite":{"sources":[{"s1":{"terms":{"field":"f1"}}}],"after":{"myafter1":1,"myafter2":"2"}}}}}"""
  }

  test("CompositeAggregationBuilder should build date histogram with offset") {
    val search = SearchRequest("myindex").aggs(
      CompositeAggregation(
        "comp",
        sources = Seq(
          DateHistogramValueSource(
            "date",
            calendarInterval = Some("1w"),
            field = Some("timestamp"),
            offset = Some("-60h")
          )
        )
      )
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"comp":{"composite":{"sources":[{"date":{"date_histogram":{"field":"timestamp","calendar_interval":"1w","offset":"-60h"}}}]}}}}"""
  }

  test("CompositeAggregationBuilder should build date histogram with offset and timezone") {
    val search = SearchRequest("myindex").aggs(
      CompositeAggregation(
        "comp",
        sources = Seq(
          DateHistogramValueSource(
            "date",
            calendarInterval = Some("1w"),
            field = Some("timestamp"),
            timeZone = Some("UTC"),
            offset = Some("-60h")
          )
        )
      )
    )
    SearchBodyBuilderFn(search).string shouldBe
      """{"aggs":{"comp":{"composite":{"sources":[{"date":{"date_histogram":{"field":"timestamp","calendar_interval":"1w","time_zone":"UTC","offset":"-60h"}}}]}}}}"""
  }

  test("CompositeAggregationBuilder should not write the legacy date histogram interval") {
    val search = SearchRequest("myindex").aggs(
      CompositeAggregation(
        "comp",
        sources = Seq(DateHistogramValueSource("date", interval = Some("5d"), field = Some("timestamp")))
      )
    )
    SearchBodyBuilderFn(search).string should not include "\"interval\""
  }
}
