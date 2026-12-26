package com.sksamuel.elastic4s.fields

import com.sksamuel.elastic4s.handlers.fields.ElasticFieldBuilderFn
import com.sksamuel.elastic4s.fields.DenseVectorField.BbqDisk
import com.sksamuel.elastic4s.jackson.JacksonSupport
import com.sksamuel.elastic4s.requests.searches.queries.PruningConfig
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class ElasticFieldBuilderFnTest extends AnyWordSpec with Matchers {

  "ElasticFieldBuilderFn" should {

    "support CompletionField without contexts" in {
      val field = CompletionField(
        "theField",
        copyTo = Seq("a", "bc"),
        maxInputLength = Some(13),
        preservePositionIncrements = Some(true)
      )

      val jsonString =
        """{"type":"completion","copy_to":["a","bc"],"preserve_position_increments":true,"max_input_length":13}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }

    "support CompletionField with contexts" in {
      val field = CompletionField(
        "theField",
        copyTo = Seq("a", "bc"),
        maxInputLength = Some(13),
        preservePositionIncrements = Some(true),
        contexts = Seq(ContextField("location", "geo", precision = Some(4), path = Some("loc")))
      )

      val jsonString =
        """{"type":"completion","copy_to":["a","bc"],"preserve_position_increments":true,"max_input_length":13,"contexts":[{"name":"location","type":"geo","path":"loc","precision":4}]}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }

    "support KeywordField without subfields" in {
      val field      = KeywordField(
        "keyField",
        splitQueriesOnWhitespace = Some(true),
        ignoreAbove = Some(13),
        norms = Some(true),
        normalizer = Some("uppercase")
      )
      val jsonString =
        """{"type":"keyword","ignore_above":13,"norms":true,"normalizer":"uppercase","split_queries_on_whitespace":true}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support KeywordField with subfields" in {
      val field      = KeywordField(
        "keyField",
        fields = List(
          TextField("fullText", eagerGlobalOrdinals = Some(true)),
          KeywordField("lower_keys", normalizer = Some("lowercase"))
        )
      )
      val jsonString =
        """{"type":"keyword","fields":{"fullText":{"type":"text","eager_global_ordinals":true},"lower_keys":{"type":"keyword","normalizer":"lowercase"}}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }

    "support ObjectField with subfields" in {
      val field      = ObjectField(
        "obj",
        properties = Seq(
          TextField("fullName", eagerGlobalOrdinals = Some(true)),
          KeywordField("lastName", normalizer = Some("lowercase"))
        )
      )
      val jsonString =
        """{"type":"object","properties":{"fullName":{"type":"text","eager_global_ordinals":true},"lastName":{"type":"keyword","normalizer":"lowercase"}}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }

    "support FloatRangeField" in {
      val field      = FloatRangeField("floatRange", index = Some(true))
      val jsonString = """{"type":"float_range","index":true}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }

    "support DateRangeField" in {
      val field      = DateRangeField("time_range", format = Some("yyyy-MM-dd HH:mm:ss||yyyy-MM-dd||epoch_millis"))
      val jsonString = """{"type":"date_range","format":"yyyy-MM-dd HH:mm:ss||yyyy-MM-dd||epoch_millis"}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "Support ScaledFloat" in {
      val field      = ScaledFloatField("scaled_floating_field", scalingFactor = Some(100), nullValue = Some(13.6F))
      val jsonString = """{"type":"scaled_float","null_value":13.600000381469727,"scaling_factor":100}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }

    "Support UnsignedLong" in {
      val field      = UnsignedLongField("unsigned_long_field", nullValue = Some(1647995L))
      val jsonString = """{"type":"unsigned_long","null_value":1647995}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }

    "construct a field without type but with properties" in {
      val jsonString =
        """{"properties":{"fullName":{"type":"text","eager_global_ordinals":true},"lastName":{"type":"keyword","normalizer":"lowercase"}}}"""
      ElasticFieldBuilderFn.construct(
        "test",
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe ObjectField(
        "test",
        properties = Seq(
          TextField("fullName", eagerGlobalOrdinals = Some(true)),
          KeywordField("lastName", normalizer = Some("lowercase"))
        )
      )
    }

    "throw a RuntimeException if a field cannot be constructed" in {
      val jsonString =
        """{"properties":{"fullName":{"type":"text","eager_global_ordinals":true},"lastName":{"type":"dynamic","normalizer":"lowercase"}}}"""
      val ex         = intercept[RuntimeException] {
        ElasticFieldBuilderFn.construct("test", JacksonSupport.mapper.readValue[Map[String, Any]](jsonString))
      }
      ex.getMessage shouldBe "Could not convert mapping for 'lastName' to an ElasticField"

    }

    "support AnnotatedTextField" in {
      val field      = AnnotatedTextField("annotatedText", copyTo = Seq("a", "bc"))
      val jsonString = """{"type":"annotated_text","copy_to":["a","bc"]}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field

    }

    "support AnnotatedTextField analyzers" in {
      val field      = AnnotatedTextField(
        "annotatedText",
        analyzer = Some("standard"),
        searchAnalyzer = Some("standard"),
        searchQuoteAnalyzer = Some("standard")
      )
      val jsonString =
        """{"type":"annotated_text","analyzer":"standard","search_analyzer":"standard","search_quote_analyzer":"standard"}"""

      ElasticFieldBuilderFn(field).string shouldBe (jsonString)
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe (field)

      val fieldSet =
        AnnotatedTextField("annotatedText").analyzer("standard").searchAnalyzer("standard").searchQuoteAnalyzer(
          "standard"
        )
      ElasticFieldBuilderFn(fieldSet).string shouldBe (jsonString)
      ElasticFieldBuilderFn.construct(
        fieldSet.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe (fieldSet)
    }

    "support DenseVectorField" in {
      val field      = DenseVectorField(
        "dense_vector_field",
        elementType = Some("byte"),
        dims = Some(3),
        index = Some(true),
        indexOptions = Some(DenseVectorIndexOptions(DenseVectorField.Flat))
      )
      val jsonString =
        """{"type":"dense_vector","element_type":"byte","dims":3,"index":true,"index_options":{"type":"flat"}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }

    "support DenseVectorField with bfloat16 element type" in {
      val field      = DenseVectorField(
        "dense_vector_field",
        elementType = Some(DenseVectorField.ElementType.BFloat16),
        dims = Some(3)
      )
      val jsonString = """{"type":"dense_vector","element_type":"bfloat16","dims":3}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
    }
    "support DenseVectorField with similarity" in {
      val field      = DenseVectorField(
        "dense_vector_field",
        elementType = Some("byte"),
        dims = Some(3),
        index = Some(true),
        similarity = Some(MaxInnerProduct)
      )
      val jsonString =
        """{"type":"dense_vector","element_type":"byte","dims":3,"index":true,"similarity":"max_inner_product"}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }

    "support DenseVectorField with all index options" in {
      val field      = DenseVectorField(
        "dense_vector_field",
        elementType = Some("byte"),
        dims = Some(3),
        index = Some(true),
        indexOptions = Some(DenseVectorIndexOptions(DenseVectorField.Int8Hnsw, Some(100), Some(200), Some(0.5F)))
      )
      val jsonString =
        """{"type":"dense_vector","element_type":"byte","dims":3,"index":true,"index_options":{"type":"int8_hnsw","m":100,"ef_construction":200,"confidence_interval":0.5}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support DenseVectorField with on_disk_rescore, flat_index_threshold and on_disk_merge index options" in {
      val field      = DenseVectorField(
        "dense_vector_field",
        dims = Some(3),
        indexOptions = Some(DenseVectorIndexOptions(
          DenseVectorField.BbqDisk,
          onDiskRescore = Some(true),
          flatIndexThreshold = Some(1000),
          onDiskMerge = Some(true)
        ))
      )
      val jsonString =
        """{"type":"dense_vector","dims":3,"index_options":{"type":"bbq_disk","on_disk_rescore":true,"flat_index_threshold":1000,"on_disk_merge":true}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "ignore flat_index_threshold in index options for types that do not support it" in {
      val field = DenseVectorField(
        "dense_vector_field",
        indexOptions = Some(DenseVectorIndexOptions(DenseVectorField.Flat, flatIndexThreshold = Some(1000)))
      )
      ElasticFieldBuilderFn(field).string shouldBe """{"type":"dense_vector","index_options":{"type":"flat"}}"""
    }
    "support RankFeaturesField with positive_score_impact" in {
      val field      = RankFeaturesField("rank_features_field", positiveScoreImpact = Some(false))
      val jsonString = """{"type":"rank_features","positive_score_impact":false}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support RankVectorsField" in {
      val field      = RankVectorsField("rank_vectors_field", elementType = Some("byte"), dims = Some(3))
      val jsonString = """{"type":"rank_vectors","element_type":"byte","dims":3}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support SemanticTextField" in {
      val field      = SemanticTextField("semantic_text_field", "my-elser-endpoint")
      val jsonString = """{"type":"semantic_text","inference_id":"my-elser-endpoint"}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support SemanticTextField with search_inference_id" in {
      val field      = SemanticTextField("semantic_text_field", "my-elser-endpoint", Some("my-elser-endpoint-for-search"))
      val jsonString =
        """{"type":"semantic_text","inference_id":"my-elser-endpoint","search_inference_id":"my-elser-endpoint-for-search"}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support SemanticTextField with `none` strategy chunking settings" in {
      val field      =
        SemanticTextField("semantic_text_field", "my-elser-endpoint").chunkingSettings(ChunkingSettings.none())
      val jsonString =
        """{"type":"semantic_text","inference_id":"my-elser-endpoint","chunking_settings":{"strategy":"none"}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support SemanticTextField with `word` strategy chunking settings" in {
      val field      =
        SemanticTextField("semantic_text_field", "my-elser-endpoint").chunkingSettings(ChunkingSettings.word(3, 1))
      val jsonString =
        """{"type":"semantic_text","inference_id":"my-elser-endpoint","chunking_settings":{"strategy":"word","max_chunk_size":3,"overlap":1}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support SemanticTextField with `sentence` strategy chunking settings" in {
      val field      =
        SemanticTextField("semantic_text_field", "my-elser-endpoint").chunkingSettings(ChunkingSettings.sentence(3, 1))
      val jsonString =
        """{"type":"semantic_text","inference_id":"my-elser-endpoint","chunking_settings":{"strategy":"sentence","max_chunk_size":3,"sentence_overlap":1}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support SemanticTextField with `recursive` strategy chunking settings using separator_group" in {
      val field      =
        SemanticTextField("semantic_text_field", "my-elser-endpoint")
          .chunkingSettings(ChunkingSettings.recursive(100, "markdown"))
      val jsonString =
        """{"type":"semantic_text","inference_id":"my-elser-endpoint","chunking_settings":{"strategy":"recursive","max_chunk_size":100,"separator_group":"markdown"}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support SemanticTextField with `recursive` strategy chunking settings using separators" in {
      val field      =
        SemanticTextField("semantic_text_field", "my-elser-endpoint")
          .chunkingSettings(ChunkingSettings.recursive(100, List("\n\n", "\n")))
      val jsonString =
        """{"type":"semantic_text","inference_id":"my-elser-endpoint","chunking_settings":{"strategy":"recursive","max_chunk_size":100,"separators":["\n\n","\n"]}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support SemanticTextField with an unknown chunking strategy" in {
      val field      =
        SemanticTextField("semantic_text_field", "my-elser-endpoint")
          .chunkingSettings(ChunkingSettings(strategy = "future", maxChunkSize = Some(5)))
      val jsonString =
        """{"type":"semantic_text","inference_id":"my-elser-endpoint","chunking_settings":{"strategy":"future","max_chunk_size":5}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support KeywordField with time_series_dimension and meta" in {
      val field      = KeywordField("keyword_field", timeSeriesDimension = Some(true), meta = Map("unit" -> "ms"))
      val jsonString = """{"type":"keyword","time_series_dimension":true,"meta":{"unit":"ms"}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support SemanticTextField with dense_vector index options" in {
      val field      = SemanticTextField("semantic_text_field", "my-embedding-endpoint").indexOptions(
        SemanticTextIndexOptions(denseVector =
          Some(DenseVectorIndexOptions(DenseVectorField.Int8Hnsw, m = Some(16), efConstruction = Some(100)))
        )
      )
      val jsonString =
        """{"type":"semantic_text","inference_id":"my-embedding-endpoint","index_options":{"dense_vector":{"type":"int8_hnsw","m":16,"ef_construction":100}}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "not write term_vector for KeywordField" in {
      val field = KeywordField("keyword_field", termVector = Some("yes"))
      ElasticFieldBuilderFn(field).string shouldBe """{"type":"keyword"}"""
    }
    "support IpField with time_series_dimension" in {
      val field      = IpField("ip_field", timeSeriesDimension = Some(true))
      val jsonString = """{"type":"ip","time_series_dimension":true}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support HistogramField with ignore_malformed" in {
      val field      = HistogramField("histogram_field").ignoreMalformed(true)
      val jsonString = """{"type":"histogram","ignore_malformed":true}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support CountedKeywordField" in {
      val field      = CountedKeywordField("counted_keyword_field").index(false)
      val jsonString = """{"type":"counted_keyword","index":false}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support SemanticTextField with sparse_vector index options" in {
      val field      = SemanticTextField("semantic_text_field", "my-elser-endpoint").indexOptions(
        SemanticTextIndexOptions(sparseVector = Some(SparseVectorIndexOptions(prune = true, pruningConfig = None)))
      )
      val jsonString =
        """{"type":"semantic_text","inference_id":"my-elser-endpoint","index_options":{"sparse_vector":{"prune":true}}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support AggregateMetricField with ignore_malformed, meta and time_series_metric" in {
      val field      = AggregateMetricField("aggregate_metric_field", Seq("min", "max"), "max")
        .ignoreMalformed(true)
        .meta(Map("unit" -> "ms"))
        .timeSeriesMetric("gauge")
      val jsonString =
        """{"type":"aggregate_metric_double","ignore_malformed":true,"metrics":["min","max"],"default_metric":"max","meta":{"unit":"ms"},"time_series_metric":"gauge"}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "default AggregateMetricField default_metric while preserving optional parameters" in {
      val jsonString =
        """{"type":"aggregate_metric_double","ignore_malformed":true,"metrics":["min","max"],"meta":{"unit":"ms"},"time_series_metric":"gauge"}"""
      ElasticFieldBuilderFn.construct(
        "aggregate_metric_field",
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe AggregateMetricField("aggregate_metric_field", Seq("min", "max"), "min")
        .ignoreMalformed(true)
        .meta(Map("unit" -> "ms"))
        .timeSeriesMetric("gauge")
    }
    "support MatchOnlyTextField with doc_values" in {
      val field      = MatchOnlyTextField("match_only_text_field", docValues = Some(true))
      val jsonString = """{"type":"match_only_text","doc_values":true}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support ExponentialHistogramField" in {
      val field      = ExponentialHistogramField("exponential_histogram_field")
      val jsonString = """{"type":"exponential_histogram"}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support SemanticTextField with dense_vector element_type only" in {
      val field      = SemanticTextField("semantic_text_field", "my-embedding-endpoint").indexOptions(
        SemanticTextIndexOptions(denseVectorElementType = Some("bfloat16"))
      )
      val jsonString =
        """{"type":"semantic_text","inference_id":"my-embedding-endpoint","index_options":{"dense_vector":{"element_type":"bfloat16"}}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support DenseVectorField with int8_hnsw on_disk_rescore" in {
      val field      = DenseVectorField("dense_vector_field", dims = Some(128)).indexOptions(
        DenseVectorIndexOptions(DenseVectorField.Int8Hnsw, m = Some(16), onDiskRescore = Some(true))
      )
      val jsonString =
        """{"type":"dense_vector","dims":128,"index_options":{"type":"int8_hnsw","m":16,"on_disk_rescore":true}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support SemanticTextField with dense_vector type and element_type" in {
      val field      = SemanticTextField("semantic_text_field", "my-embedding-endpoint").indexOptions(
        SemanticTextIndexOptions(
          denseVector = Some(DenseVectorIndexOptions(DenseVectorField.BbqHnsw, m = Some(16))),
          denseVectorElementType = Some("float")
        )
      )
      val jsonString =
        """{"type":"semantic_text","inference_id":"my-embedding-endpoint","index_options":{"dense_vector":{"type":"bbq_hnsw","m":16,"element_type":"float"}}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support HistogramField with coerce, meta and time_series_metric" in {
      val field      = HistogramField("histogram_field")
        .ignoreMalformed(true)
        .coerce(false)
        .meta(Map("unit" -> "ms"))
        .timeSeriesMetric("histogram")
      val jsonString =
        """{"type":"histogram","ignore_malformed":true,"coerce":false,"meta":{"unit":"ms"},"time_series_metric":"histogram"}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support DenseVectorField with int4_hnsw on_disk_rescore" in {
      val field      = DenseVectorField("dense_vector_field", dims = Some(128)).indexOptions(
        DenseVectorIndexOptions(DenseVectorField.Int4Hnsw, m = Some(16), onDiskRescore = Some(true))
      )
      val jsonString =
        """{"type":"dense_vector","dims":128,"index_options":{"type":"int4_hnsw","m":16,"on_disk_rescore":true}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "parse ES-shaped mappings with omitted or differently typed values" in {
      def parse(json: String) =
        ElasticFieldBuilderFn.construct("f", JacksonSupport.mapper.readValue[Map[String, Any]](json))
      parse("""{"type":"sparse_vector"}""") shouldBe SparseVectorField("f")
      parse(
        """{"type":"sparse_vector","index_options":{"pruning_config":{"tokens_freq_ratio_threshold":5.0,"tokens_weight_threshold":0.4}}}"""
      ) shouldBe
        SparseVectorField(
          "f",
          indexOptions = Some(SparseVectorIndexOptions(false, Some(PruningConfig(Some(5), Some(0.4F)))))
        )
      parse("""{"type":"constant_keyword"}""") shouldBe ConstantKeywordField("f", "")
      parse("""{"type":"aggregate_metric_double","metrics":["min","max"]}""") shouldBe
        AggregateMetricField("f", Seq("min", "max"), "min")
      parse(
        """{"type":"dense_vector","dims":3,"index_options":{"type":"bbq_disk","default_visit_percentage":2.5}}"""
      ) shouldBe
        DenseVectorField(
          "f",
          dims = Some(3),
          indexOptions = Some(DenseVectorIndexOptions(BbqDisk, defaultVisitPercentage = Some(2)))
        )
      parse("""{"type":"token_count","analyzer":"standard","null_value":0}""") shouldBe
        TokenCountField("f", analyzer = Some("standard"), nullValue = Some("0"))
      parse("""{"type":"geo_point","null_value":{"lat":41.12,"lon":-71.34}}""") shouldBe
        GeoPointField("f", nullValue = Some("41.12,-71.34"))
    }
    "support RankFeatureField with null_value" in {
      val field      = RankFeatureField("rank_feature_field", positiveScoreImpact = Some(false), nullValue = Some(1.5F))
      val jsonString = """{"type":"rank_feature","positive_score_impact":false,"null_value":1.5}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support DenseVectorField with bbq_hnsw on_disk_rescore" in {
      val field      = DenseVectorField("dense_vector_field", dims = Some(128)).indexOptions(
        DenseVectorIndexOptions(DenseVectorField.BbqHnsw, m = Some(16), onDiskRescore = Some(true))
      )
      val jsonString =
        """{"type":"dense_vector","dims":128,"index_options":{"type":"bbq_hnsw","m":16,"on_disk_rescore":true}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support ExponentialHistogramField with ignore_malformed, coerce, meta and time_series_metric" in {
      val field      = ExponentialHistogramField("exponential_histogram_field")
        .ignoreMalformed(true)
        .coerce(false)
        .meta(Map("unit" -> "ms"))
        .timeSeriesMetric("histogram")
      val jsonString =
        """{"type":"exponential_histogram","ignore_malformed":true,"coerce":false,"meta":{"unit":"ms"},"time_series_metric":"histogram"}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "not write on_disk_rescore for dense_vector index types that only accept false" in {
      val field = DenseVectorField("dense_vector_field").indexOptions(
        DenseVectorIndexOptions(DenseVectorField.Int8Flat, onDiskRescore = Some(true))
      )
      ElasticFieldBuilderFn(field).string shouldBe """{"type":"dense_vector","index_options":{"type":"int8_flat"}}"""
    }
    "support SearchAsYouTypeField with doc_values" in {
      val field      = SearchAsYouTypeField("search_as_you_type_field", docValues = Some(false))
      val jsonString = """{"type":"search_as_you_type","doc_values":false}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
    "support FlattenedField with mapped sub-fields, passthrough, preserve_leaf_arrays and time_series_dimensions" in {
      val field      = FlattenedField(
        "flattened_field",
        preserveLeafArrays = Some("exact"),
        passthroughPriority = Some(10),
        timeSeriesDimensions = Seq("host", "region"),
        properties = Seq(KeywordField("host"), IpField("addr"))
      )
      val jsonString =
        """{"type":"flattened","preserve_leaf_arrays":"exact","passthrough":{"priority":10},"time_series_dimensions":["host","region"],"properties":{"host":{"type":"keyword"},"addr":{"type":"ip"}}}"""
      ElasticFieldBuilderFn(field).string shouldBe jsonString
      ElasticFieldBuilderFn.construct(
        field.name,
        JacksonSupport.mapper.readValue[Map[String, Any]](jsonString)
      ) shouldBe field
    }
  }
}
