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
    values.get("dense_vector").map(_.asInstanceOf[Map[String, Any]]).filter(_.contains("type")).map(
      DenseVectorFieldBuilderFn.getIndexOptions
    ),
    values.get("sparse_vector").map(_.asInstanceOf[Map[String, Any]]).map(SparseVectorFieldBuilderFn.getIndexOptions),
    values.get("dense_vector").map(_.asInstanceOf[Map[String, Any]]).flatMap(_.get("element_type")).map(
      _.asInstanceOf[String]
    )
  )

  def toField(name: String, values: Map[String, Any]): SemanticTextField = SemanticTextField(
    name,
    values.get("inference_id").map(_.asInstanceOf[String]).get,
    values.get("search_inference_id").map(_.asInstanceOf[String]),
    values.get("chunking_settings").map(_.asInstanceOf[Map[String, Any]]).map(getChunkingSettings),
    values.get("index_options").map(_.asInstanceOf[Map[String, Any]]).map(getIndexOptions)
  )

  def build(field: SemanticTextField): XContentBuilder = {
    val builder = XContentFactory.jsonBuilder()
    builder.field("type", field.`type`)
    builder.field("inference_id", field.inferenceId)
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
      if (indexOptions.denseVector.isDefined || indexOptions.denseVectorElementType.isDefined) {
        builder.startObject("dense_vector")
        indexOptions.denseVector.foreach(DenseVectorFieldBuilderFn.writeIndexOptions(builder, _))
        indexOptions.denseVectorElementType.foreach(builder.field("element_type", _))
        builder.endObject()
      }
      indexOptions.sparseVector.foreach { options =>
        builder.startObject("sparse_vector")
        SparseVectorFieldBuilderFn.writeIndexOptions(builder, options)
        builder.endObject()
      }
      builder.endObject()
    }
    builder.endObject()
  }
}
