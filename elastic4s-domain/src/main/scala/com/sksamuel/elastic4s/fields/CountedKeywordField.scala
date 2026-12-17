package com.sksamuel.elastic4s.fields

object CountedKeywordField {
  val `type`: String = "counted_keyword"
}
// https://www.elastic.co/docs/reference/elasticsearch/mapping-reference/counted-keyword
case class CountedKeywordField(
    name: String,
    index: Option[Boolean] = None,
    store: Option[Boolean] = None
) extends ElasticField {
  override def `type`: String = CountedKeywordField.`type`

  def index(index: Boolean): CountedKeywordField = copy(index = Some(index))
  def store(store: Boolean): CountedKeywordField = copy(store = Some(store))
}
