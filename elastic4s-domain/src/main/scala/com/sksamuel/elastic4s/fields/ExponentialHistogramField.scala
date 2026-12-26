package com.sksamuel.elastic4s.fields

object ExponentialHistogramField {
  val `type`: String = "exponential_histogram"
}
case class ExponentialHistogramField(
    name: String,
    ignoreMalformed: Option[Boolean] = None,
    coerce: Option[Boolean] = None,
    meta: Map[String, String] = Map.empty,
    timeSeriesMetric: Option[String] = None
) extends ElasticField {
  override def `type`: String = ExponentialHistogramField.`type`

  def ignoreMalformed(ignoreMalformed: Boolean): ExponentialHistogramField  =
    copy(ignoreMalformed = Some(ignoreMalformed))
  def coerce(coerce: Boolean): ExponentialHistogramField                    = copy(coerce = Some(coerce))
  def meta(meta: Map[String, String]): ExponentialHistogramField            = copy(meta = meta)
  def timeSeriesMetric(timeSeriesMetric: String): ExponentialHistogramField =
    copy(timeSeriesMetric = Some(timeSeriesMetric))
}
