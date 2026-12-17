package com.sksamuel.elastic4s.fields

import com.sksamuel.elastic4s.handlers.fields.ElasticFieldBuilderFn
import com.sksamuel.elastic4s.jackson.JacksonSupport
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class FieldOptionsRoundTripTest extends AnyWordSpec with Matchers {

  private def roundTrip(field: ElasticField, jsonString: String): Unit = {
    ElasticFieldBuilderFn(field).string shouldBe jsonString
    ElasticFieldBuilderFn.construct(
      field.name,
      JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
    ) shouldBe field
  }

  "ElasticFieldBuilderFn" should {

    "support KeywordField with normalizer_skip_store_original_value" in {
      roundTrip(
        KeywordField("keyword_field", normalizer = Some("lowercase"), normalizerSkipStoreOriginalValue = Some(true)),
        """{"type":"keyword","normalizer":"lowercase","normalizer_skip_store_original_value":true}"""
      )
    }

    "support IntegerField with index_terms" in {
      roundTrip(IntegerField("integer_field", indexTerms = Some(true)), """{"type":"integer","index_terms":true}""")
    }

    "support LongField with index_terms" in {
      roundTrip(LongField("long_field", indexTerms = Some(true)), """{"type":"long","index_terms":true}""")
    }

    "not write index_terms by default" in {
      ElasticFieldBuilderFn(IntegerField("integer_field")).string shouldBe """{"type":"integer"}"""
      ElasticFieldBuilderFn(LongField("long_field")).string shouldBe """{"type":"long"}"""
    }

    "support SemanticTextField without inference_id" in {
      roundTrip(SemanticTextField("semantic_text_field"), """{"type":"semantic_text"}""")
    }

    "support SemanticTextField with inference_id and meta" in {
      roundTrip(
        SemanticTextField("semantic_text_field", "my-elser-endpoint").copy(meta = Map("unit" -> "ms")),
        """{"type":"semantic_text","inference_id":"my-elser-endpoint","meta":{"unit":"ms"}}"""
      )
    }

    "keep the String based SemanticTextField constructors" in {
      SemanticTextField("f", "id").inferenceId shouldBe Some("id")
      SemanticTextField("f", "id", Some("search")).searchInferenceId shouldBe Some("search")
      SemanticTextField("f", "id", None, Some(ChunkingSettings.none())).chunkingSettings shouldBe
        Some(ChunkingSettings.none())
    }
  }
}
