package com.sksamuel.elastic4s.handlers.fields

import com.sksamuel.elastic4s.fields.{ChunkingSettings, SemanticTextField, SemanticTextIndexOptions}
import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}

object SemanticTextFieldBuilderFn {
  private def getChunkingSettings(values: Map[String, Any]): ChunkingSettings =
    values("strategy").asInstanceOf[String] match {
      case "none"     => ChunkingSettings.none()
      case "word"     => ChunkingSettings.word(
          values.get("max_chunk_size").map(_.asInstanceOf[Int]).get,
          values.get("overlap").map(_.asInstanceOf[Int]).get
        )
      case "sentence" => ChunkingSettings.sentence(
          values.get("max_chunk_size").map(_.asInstanceOf[Int]).get,
          values.get("sentence_overlap").map(_.asInstanceOf[Int]).get
        )
    }

  private def getIndexOptions(values: Map[String, Any]): SemanticTextIndexOptions = SemanticTextIndexOptions(
    values.get("dense_vector").map(_.asInstanceOf[Map[String, Any]]).map(DenseVectorFieldBuilderFn.getIndexOptions),
    values.get("sparse_vector").map(_.asInstanceOf[Map[String, Any]]).map(SparseVectorFieldBuilderFn.getIndexOptions)
  )

  def toField(name: String, values: Map[String, Any]): SemanticTextField = SemanticTextField(
    name,
    values.get("inference_id").map(_.asInstanceOf[String]),
    values.get("search_inference_id").map(_.asInstanceOf[String]),
    values.get("chunking_settings").map(_.asInstanceOf[Map[String, Any]]).map(getChunkingSettings),
    values.get("index_options").map(_.asInstanceOf[Map[String, Any]]).map(getIndexOptions),
    values.get("meta").map(_.asInstanceOf[Map[String, String]]).getOrElse(Map.empty)
  )

  def build(field: SemanticTextField): XContentBuilder = {
    val builder = XContentFactory.jsonBuilder()
    builder.field("type", field.`type`)
    field.inferenceId.foreach(builder.field("inference_id", _))
    field.searchInferenceId.foreach(builder.field("search_inference_id", _))
    field.chunkingSettings.foreach { chunkingSettings =>
      builder.startObject("chunking_settings")
      builder.field("strategy", chunkingSettings.strategy)
      chunkingSettings.strategy match {
        case "none"     =>
          ()
        case "word"     =>
          chunkingSettings.maxChunkSize.foreach(builder.field("max_chunk_size", _))
          chunkingSettings.overlap.foreach(builder.field("overlap", _))
        case "sentence" =>
          chunkingSettings.maxChunkSize.foreach(builder.field("max_chunk_size", _))
          chunkingSettings.sentenceOverlap.foreach(builder.field("sentence_overlap", _))
      }
      builder.endObject()
    }
    field.indexOptions.foreach { indexOptions =>
      builder.startObject("index_options")
      indexOptions.denseVector.foreach { options =>
        builder.startObject("dense_vector")
        DenseVectorFieldBuilderFn.writeIndexOptions(builder, options)
        builder.endObject()
      }
      indexOptions.sparseVector.foreach { options =>
        builder.startObject("sparse_vector")
        SparseVectorFieldBuilderFn.writeIndexOptions(builder, options)
        builder.endObject()
      }
      builder.endObject()
    }
    if (field.meta.nonEmpty) {
      builder.startObject("meta")
      field.meta.foreach { case (key, value) => builder.field(key, value) }
      builder.endObject()
    }
    builder.endObject()
  }
}
