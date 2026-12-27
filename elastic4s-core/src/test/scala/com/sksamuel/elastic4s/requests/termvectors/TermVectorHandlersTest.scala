package com.sksamuel.elastic4s.requests.termvectors

import com.sksamuel.elastic4s.Index
import com.sksamuel.elastic4s.handlers.termvectors.TermVectorHandlers
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers.*

class TermVectorHandlersTest extends AnyFlatSpec with TermVectorHandlers {

  private val full = TermVectorsRequest(Index("idx"), "1")
    .routing("r1")
    .preference("_local")
    .version(5L)
    .versionType("external")
    .perFieldAnalyzer(Map("name" -> "keyword"))

  "TermVectorHandler" should "send routing, preference, version and version_type as URL params" in {
    TermVectorHandler.build(full).params shouldBe Map(
      "routing"      -> "r1",
      "preference"   -> "_local",
      "version"      -> "5",
      "version_type" -> "external"
    )
  }

  it should "send per_field_analyzer in the body" in {
    TermVectorHandler.build(full).entity.get.get should include(""""per_field_analyzer":{"name":"keyword"}""")
  }

  it should "not send the options when unset" in {
    val request = TermVectorHandler.build(TermVectorsRequest(Index("idx"), "1"))
    request.params shouldBe empty
    request.entity.get.get should not include "per_field_analyzer"
  }

  "MultiTermVectorsHttpExecutable" should "send routing, version, version_type and per_field_analyzer per document" in {
    val body = MultiTermVectorsHttpExecutable.build(MultiTermVectorsRequest(Seq(full))).entity.get.get
    body should include(""""per_field_analyzer":{"name":"keyword"}""")
    body should include(""""routing":"r1"""")
    body should include(""""version":5""")
    body should include(""""version_type":"external"""")
    body should not include "preference"
  }
}
