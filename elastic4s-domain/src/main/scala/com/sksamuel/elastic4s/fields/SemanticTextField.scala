package com.sksamuel.elastic4s.fields

case class ChunkingSettings(
    strategy: String,
    maxChunkSize: Option[Int] = None,
    overlap: Option[Int] = None,
    sentenceOverlap: Option[Int] = None,
    separatorGroup: Option[String] = None,
    separators: Option[List[String]] = None
)

object ChunkingSettings {
  def none(): ChunkingSettings                                                 = ChunkingSettings(strategy = "none")
  def sentence(maxChunkSize: Int, sentenceOverlap: Int): ChunkingSettings      =
    ChunkingSettings(strategy = "sentence", maxChunkSize = Some(maxChunkSize), sentenceOverlap = Some(sentenceOverlap))
  def word(maxChunkSize: Int, overlap: Int): ChunkingSettings                  =
    ChunkingSettings(strategy = "word", maxChunkSize = Some(maxChunkSize), overlap = Some(overlap))
  def recursive(maxChunkSize: Int, separatorGroup: String): ChunkingSettings   =
    ChunkingSettings(strategy = "recursive", maxChunkSize = Some(maxChunkSize), separatorGroup = Some(separatorGroup))
  def recursive(maxChunkSize: Int, separators: List[String]): ChunkingSettings =
    ChunkingSettings(strategy = "recursive", maxChunkSize = Some(maxChunkSize), separators = Some(separators))
}

object SemanticTextField {
  val `type`: String = "semantic_text"

  def apply(name: String, inferenceId: String): SemanticTextField =
    SemanticTextField(name, Some(inferenceId))

  def apply(name: String, inferenceId: String, searchInferenceId: Option[String]): SemanticTextField =
    SemanticTextField(name, Some(inferenceId), searchInferenceId)

  def apply(
      name: String,
      inferenceId: String,
      searchInferenceId: Option[String],
      chunkingSettings: Option[ChunkingSettings]
  ): SemanticTextField =
    SemanticTextField(name, Some(inferenceId), searchInferenceId, chunkingSettings)

  def apply(
      name: String,
      inferenceId: String,
      searchInferenceId: Option[String],
      chunkingSettings: Option[ChunkingSettings],
      indexOptions: Option[SemanticTextIndexOptions]
  ): SemanticTextField =
    SemanticTextField(name, Some(inferenceId), searchInferenceId, chunkingSettings, indexOptions)
}

/** Index options for the underlying vector field of a `semantic_text` field. Set the variant that matches the model's
  * embedding type, either dense or sparse.
  */
case class SemanticTextIndexOptions(
    denseVector: Option[DenseVectorIndexOptions] = None,
    sparseVector: Option[SparseVectorIndexOptions] = None,
    denseVectorElementType: Option[String] = None
)

case class SemanticTextField(
    override val name: String,
    inferenceId: Option[String] = None,
    searchInferenceId: Option[String] = None,
    chunkingSettings: Option[ChunkingSettings] = None,
    indexOptions: Option[SemanticTextIndexOptions] = None,
    meta: Map[String, String] = Map.empty
) extends ElasticField {
  override def `type`: String = SemanticTextField.`type`

  def chunkingSettings(chunkingSettings: ChunkingSettings): SemanticTextField =
    copy(chunkingSettings = Some(chunkingSettings))
  def indexOptions(indexOptions: SemanticTextIndexOptions): SemanticTextField =
    copy(indexOptions = Some(indexOptions))
}
