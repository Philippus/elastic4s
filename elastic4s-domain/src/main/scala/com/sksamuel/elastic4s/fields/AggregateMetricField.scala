package com.sksamuel.elastic4s.fields

object AggregateMetricField {
  val `type` = "aggregate_metric_double"
}
case class AggregateMetricField(
    name: String,
    metrics: Seq[String],
    defaultMetric: String,
    ignoreMalformed: Option[Boolean] = None,
    meta: Map[String, String] = Map.empty,
    timeSeriesMetric: Option[String] = None
) extends ElasticField {
  override def `type`: String = AggregateMetricField.`type`

  def ignoreMalformed(ignoreMalformed: Boolean): AggregateMetricField  = copy(ignoreMalformed = Some(ignoreMalformed))
  def meta(meta: Map[String, String]): AggregateMetricField            = copy(meta = meta)
  def timeSeriesMetric(timeSeriesMetric: String): AggregateMetricField =
    copy(timeSeriesMetric = Some(timeSeriesMetric))
}
