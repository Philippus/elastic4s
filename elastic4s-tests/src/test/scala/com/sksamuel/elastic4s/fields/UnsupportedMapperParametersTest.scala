package com.sksamuel.elastic4s.fields

import com.sksamuel.elastic4s.handlers.fields.{CompletionFieldBuilderFn, GeoPointFieldBuilderFn, IpRangeFieldBuilderFn}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class UnsupportedMapperParametersTest extends AnyWordSpec with Matchers {

  "CompletionFieldBuilderFn" should {
    "not write parameters the completion mapper does not declare" in {
      val field = CompletionField(
        "theField",
        analyzer = Some("simple"),
        copyTo = Seq("a"),
        index = Some(true),
        indexOptions = Some("freqs"),
        ignoreAbove = Some(10),
        ignoreMalformed = Some(true),
        maxInputLength = Some(13),
        norms = Some(true),
        preserveSeparators = Some(false),
        preservePositionIncrements = Some(true),
        similarity = Some("classic"),
        searchAnalyzer = Some("simple"),
        store = Some(true),
        termVector = Some("yes")
      )

      CompletionFieldBuilderFn.build(field).string shouldBe
        """{"type":"completion","analyzer":"simple","copy_to":["a"],"preserve_position_increments":true,"preserve_separators":false,"max_input_length":13,"search_analyzer":"simple"}"""
    }
  }

  "GeoPointFieldBuilderFn" should {
    "not write norms" in {
      val field = GeoPointField("theField", norms = Some(true), docValues = Some(true))

      GeoPointFieldBuilderFn.build(field).string shouldBe """{"type":"geo_point","doc_values":true}"""
    }
  }

  "IpRangeFieldBuilderFn" should {
    "not write format" in {
      val field = IpRangeField("theField", coerce = Some(true), format = Some("yyyy"), store = Some(true))

      IpRangeFieldBuilderFn.build(field).string shouldBe """{"type":"ip_range","coerce":true,"store":true}"""
    }
  }
}
