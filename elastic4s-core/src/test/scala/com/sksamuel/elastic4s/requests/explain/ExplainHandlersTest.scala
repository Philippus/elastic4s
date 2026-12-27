package com.sksamuel.elastic4s.requests.explain

import com.sksamuel.elastic4s.Index
import com.sksamuel.elastic4s.handlers.explain.ExplainHandlers
import com.sksamuel.elastic4s.requests.searches.queries.matches.MatchAllQuery
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import scala.annotation.nowarn

@nowarn("cat=deprecation")
class ExplainHandlersTest extends AnyFlatSpec with Matchers with ExplainHandlers {

  private val base = ExplainRequest(Index("idx"), "1", query = Some(MatchAllQuery()))

  "ExplainHandler" should "send _source when fetchSource is set" in {
    ExplainHandler.build(base.fetchSource(false)).params shouldBe Map("_source" -> "false")
  }

  it should "not send _source when fetchSource is unset" in {
    ExplainHandler.build(base).params shouldBe empty
  }

  it should "not send lenient" in {
    ExplainHandler.build(base.lenient(true)).params should not contain key("lenient")
  }
}
