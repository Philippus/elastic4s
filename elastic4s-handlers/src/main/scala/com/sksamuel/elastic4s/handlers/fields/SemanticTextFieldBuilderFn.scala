package com.sksamuel.elastic4s.handlers.fields

import com.sksamuel.elastic4s.fields.{ChunkingSettings, SemanticTextField, SemanticTextIndexOptions}
import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}

object SemanticTextFieldBuilderFn {
  private def getInt(values: Map[String, Any], key: String): Option[Int] =
    values.get(key).map(_.asInstanceOf[Number].intValue)

  private def getChunkingSettings(values: Map[String, Any]): ChunkingSettings = {
    val strategy = values("strategy").asInstanceOf[String]
    strategy match {
      case "none" => ChunkingSettings.none()
      case _      =>
        ChunkingSettings(
          strategy,
          getInt(values, "max_chunk_size"),
          getInt(values, "overlap"),
          getInt(values, "sentence_overlap"),
          values.get("separator_group").map(_.asInstanceOf[String]),
          values.get("separators").map(_.asInstanceOf[Iterable[Any]].map(_.toString).toList)
        )
    }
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
        case "none" =>
          ()
        case _      =>
          chunkingSettings.maxChunkSize.foreach(builder.field("max_chunk_size", _))
          chunkingSettings.overlap.foreach(builder.field("overlap", _))
          chunkingSettings.sentenceOverlap.foreach(builder.field("sentence_overlap", _))
          chunkingSettings.separatorGroup.foreach(builder.field("separator_group", _))
          chunkingSettings.separators.foreach(builder.array("separators", _))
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
    if (field.meta.nonEmpty) {
      builder.startObject("meta")
      field.meta.foreach { case (key, value) => builder.field(key, value) }
      builder.endObject()
    }
    builder.endObject()
  }
}
