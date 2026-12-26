package com.sksamuel.elastic4s.requests.cat

import com.sksamuel.elastic4s.Indexes
import com.sksamuel.elastic4s.handlers.cat.CatHandlers
import com.sksamuel.elastic4s.requests.searches.aggs.responses.JacksonSupport
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class CatHandlersTest extends AnyFlatSpec with Matchers with CatHandlers {

  "CatSegmentsHandler" should "send the index options" in {
    val request = CatSegments(Indexes("a"))
      .allowClosed(true)
      .expandWildcards("open,hidden")
      .ignoreUnavailable(true)
      .allowNoIndices(false)
      .ignoreThrottled(true)
    val params  = CatSegmentsHandler.build(request).params
    params should contain("allow_closed" -> "true")
    params should contain("expand_wildcards" -> "open,hidden")
    params should contain("ignore_unavailable" -> "true")
    params should contain("allow_no_indices" -> "false")
    params should contain("ignore_throttled" -> "true")
  }

  it should "not send the index options by default" in {
    val params = CatSegmentsHandler.build(CatSegments(Indexes.All)).params
    params shouldBe Map("v" -> "", "format" -> "json", "bytes" -> "b")
  }

  "CatNodesHandler" should "request the available_processors column" in {
    CatNodesHandler.build(CatNodes()).params("h").split(",") should contain("available_processors")
  }

  "CatNodesResponse" should "parse available_processors" in {
    val json =
      """{"id":"a","ip":"1.2.3.4","pid":"1","cpu":"1","uptime":"1h","heap.percent":"1","ram.percent":"1","port":"9300",
        |"load_1m":"0.1","load_5m":"0.1","load_15m":"0.1","node.role":"cdfhilmrstw","master":"*","name":"n",
        |"available_processors":"8"}""".stripMargin
    JacksonSupport.mapper.readValue[CatNodesResponse](json).availableProcessors shouldBe Some(8)
  }

  it should "parse a response without available_processors" in {
    val json =
      """{"id":"a","ip":"1.2.3.4","pid":"1","cpu":"1","uptime":"1h","heap.percent":"1","ram.percent":"1","port":"9300",
        |"load_1m":"0.1","load_5m":"0.1","load_15m":"0.1","node.role":"cdfhilmrstw","master":"*","name":"n"}""".stripMargin
    JacksonSupport.mapper.readValue[CatNodesResponse](json).availableProcessors shouldBe None
  }
}
