package com.sksamuel.elastic4s.requests.mappings

import com.sksamuel.elastic4s.handlers.index.mapping.MappingHandlers
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers.*

class PutMappingHandlerTest extends AnyFlatSpec with MappingHandlers {

  it should "not send the removed update_all_types parameter" in {
    val request = PutMappingRequest("my_index", updateAllTypes = Some(true))

    PutMappingHandler.build(request).params should not contain key("update_all_types")
  }

  it should "send expand_wildcards using the values Elasticsearch accepts" in {
    PutMappingHandler.build(PutMappingRequest("my_index", expandWildcards = Some(true))).params shouldBe
      Map("expand_wildcards" -> "open")
    PutMappingHandler.build(PutMappingRequest("my_index", expandWildcards = Some(false))).params shouldBe
      Map("expand_wildcards" -> "none")
  }
}
