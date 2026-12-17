package com.sksamuel.elastic4s.requests.index

import com.sksamuel.elastic4s.handlers.index.IndexHandlers
import com.sksamuel.elastic4s.handlers.update.UpdateHandlers
import com.sksamuel.elastic4s.requests.indexes.IndexRequest
import com.sksamuel.elastic4s.requests.update.UpdateRequest
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers.*

class IncludeSourceOnErrorHandlerTest extends AnyFlatSpec with IndexHandlers with UpdateHandlers {

  "an index request" should "send include_source_on_error when set" in {
    val request = IndexRequest("my_index", id = Some("1"), source = Some("""{"a":1}""")).includeSourceOnError(false)
    IndexHandler.build(request).params shouldBe Map("include_source_on_error" -> "false")
  }

  it should "not send include_source_on_error by default" in {
    IndexHandler.build(IndexRequest("my_index", source = Some("""{"a":1}"""))).params shouldBe empty
  }

  "an update request" should "send include_source_on_error when set" in {
    val request = UpdateRequest("my_index", "1").doc("a" -> 1).includeSourceOnError(true)
    UpdateHandler.build(request).params shouldBe Map("include_source_on_error" -> "true")
  }

  it should "not send include_source_on_error by default" in {
    UpdateHandler.build(UpdateRequest("my_index", "1").doc("a" -> 1)).params shouldBe empty
  }
}
