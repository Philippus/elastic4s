package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

object TokenCountField {
  val `type`: String = "token_count"
}
@nowarn("cat=deprecation")
case class TokenCountField(
    name: String,
    analyzer: Option[String] = None,
    @deprecated(
      "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
      "9.5.3"
    ) boost: Option[Double] = None,
    copyTo: Seq[String] = Nil,
    docValues: Option[Boolean] = None,
    enablePositionIncrements: Option[Boolean] = None,
    index: Option[Boolean] = None,
    nullValue: Option[String] = None,
    store: Option[Boolean] = None,
    meta: Map[String, Any] = Map.empty
) extends ElasticField {
  override def `type`: String = TokenCountField.`type`
}
