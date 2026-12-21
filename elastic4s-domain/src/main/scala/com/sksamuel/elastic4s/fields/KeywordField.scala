package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

import com.sksamuel.elastic4s.ext.OptionImplicits.*

object KeywordField {
  val `type`: String = "keyword"
}
// https://www.elastic.co/guide/en/elasticsearch/reference/current/keyword.html#keyword-field-type
@nowarn("cat=deprecation")
case class KeywordField(
    name: String,
    @deprecated(
      "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
      "9.5.3"
    ) boost: Option[Double] = None,
    copyTo: Seq[String] = Nil,
    docValues: Option[Boolean] = None,
    eagerGlobalOrdinals: Option[Boolean] = None,
    fields: List[ElasticField] = Nil,
    ignoreAbove: Option[Int] = None,
    index: Option[Boolean] = None,
    indexOptions: Option[String] = None,
    norms: Option[Boolean] = None,
    normalizer: Option[String] = None,
    nullValue: Option[String] = None,
    similarity: Option[String] = None,
    splitQueriesOnWhitespace: Option[Boolean] = None,
    store: Option[Boolean] = None,
    termVector: Option[String] = None,
    meta: Map[String, String] = Map.empty,
    timeSeriesDimension: Option[Boolean] = None
) extends ElasticField {
  override def `type`: String = KeywordField.`type`

  def normalizer(normalizer: String): KeywordField = copy(normalizer = normalizer.some)
}
