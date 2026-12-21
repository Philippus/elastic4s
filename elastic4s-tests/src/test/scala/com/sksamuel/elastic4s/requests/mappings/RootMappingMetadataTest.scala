package com.sksamuel.elastic4s.requests.mappings

import com.sksamuel.elastic4s.ElasticApi
import com.sksamuel.elastic4s.handlers.index.mapping.MappingBuilderFn
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import scala.annotation.nowarn

@nowarn("cat=deprecation")
class RootMappingMetadataTest extends AnyWordSpec with Matchers with ElasticApi {

  "mapping builder" should {
    "not write the removed root level parameters" in {
      val mapping = MappingDefinition()
        .all(true)
        .analyzer("somefield")
        .boostName("myboost")
        .boostNullValue(1.2)
        .parent("parent")
        .size(true)
      MappingBuilderFn.build(mapping).string shouldBe """{"_size":{"enabled":true}}"""
    }
  }
}
