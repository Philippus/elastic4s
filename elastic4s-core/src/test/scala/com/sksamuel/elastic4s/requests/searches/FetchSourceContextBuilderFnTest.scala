package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.handlers.common.{FetchSourceContextBuilderFn, FetchSourceContextQueryParameterFn}
import com.sksamuel.elastic4s.json.XContentFactory
import com.sksamuel.elastic4s.requests.common.FetchSourceContext
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class FetchSourceContextBuilderFnTest extends AnyFunSuite with Matchers {

  private def body(context: FetchSourceContext): String = {
    val builder = XContentFactory.jsonBuilder()
    FetchSourceContextBuilderFn(builder, context)
    builder.endObject().string
  }

  test("exclude_vectors is written inside the _source object") {
    body(FetchSourceContext(true).excludeVectors(true)) shouldBe """{"_source":{"exclude_vectors":true}}"""
  }

  test("exclude_vectors is written together with includes and excludes") {
    body(FetchSourceContext(true, Set("a"), Set("b")).excludeVectors(false)) shouldBe
      """{"_source":{"includes":["a"],"excludes":["b"],"exclude_vectors":false}}"""
  }

  test("exclude_vectors is not written when unset") {
    body(FetchSourceContext(true)) shouldBe """{"_source":true}"""
  }

  test("exclude_vectors is not written when source is disabled") {
    body(FetchSourceContext(false).excludeVectors(true)) shouldBe """{"_source":false}"""
  }

  test("exclude_vectors is sent as a query parameter") {
    FetchSourceContextQueryParameterFn(FetchSourceContext(true).excludeVectors(true)) shouldBe
      Map("_source" -> "true", "_source_exclude_vectors" -> "true")
  }

  test("search request carries exclude_vectors in the body") {
    val request = SearchRequest("idx").fetchContext(FetchSourceContext(true).excludeVectors(true))
    SearchBodyBuilderFn(request).string shouldBe """{"_source":{"exclude_vectors":true}}"""
  }
}
