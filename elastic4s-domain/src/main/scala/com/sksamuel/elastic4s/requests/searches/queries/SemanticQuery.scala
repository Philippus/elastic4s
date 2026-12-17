package com.sksamuel.elastic4s.requests.searches.queries

case class SemanticQuery(
    field: String,
    query: String,
    boost: Option[Double] = None,
    queryName: Option[String] = None,
    lenient: Option[Boolean] = None
) extends Query {
  def boost(boost: Double): SemanticQuery         = copy(boost = Some(boost))
  def queryName(queryName: String): SemanticQuery = copy(queryName = Some(queryName))
  def lenient(lenient: Boolean): SemanticQuery    = copy(lenient = Some(lenient))
}
