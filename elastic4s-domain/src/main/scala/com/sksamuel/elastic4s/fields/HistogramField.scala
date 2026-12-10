package com.sksamuel.elastic4s.fields

object HistogramField {
  val `type`: String = "histogram"
}
case class HistogramField(name: String, ignoreMalformed: Option[Boolean] = None) extends ElasticField {
  override def `type`: String = HistogramField.`type`

  def ignoreMalformed(ignoreMalformed: Boolean): HistogramField = copy(ignoreMalformed = Some(ignoreMalformed))
}
