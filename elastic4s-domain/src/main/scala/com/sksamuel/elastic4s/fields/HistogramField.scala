package com.sksamuel.elastic4s.fields

object HistogramField {
  val `type`: String = "histogram"
}
case class HistogramField(
    name: String,
    ignoreMalformed: Option[Boolean] = None,
    coerce: Option[Boolean] = None,
    meta: Map[String, String] = Map.empty,
    timeSeriesMetric: Option[String] = None
) extends ElasticField {
  override def `type`: String = HistogramField.`type`

  def ignoreMalformed(ignoreMalformed: Boolean): HistogramField  = copy(ignoreMalformed = Some(ignoreMalformed))
  def coerce(coerce: Boolean): HistogramField                    = copy(coerce = Some(coerce))
  def meta(meta: Map[String, String]): HistogramField            = copy(meta = meta)
  def timeSeriesMetric(timeSeriesMetric: String): HistogramField =
    copy(timeSeriesMetric = Some(timeSeriesMetric))
}
