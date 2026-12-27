package com.sksamuel.elastic4s.requests.explain

import com.sksamuel.elastic4s.Index
import com.sksamuel.elastic4s.requests.searches.queries.{Query, QueryStringQuery}

import scala.annotation.nowarn

@nowarn("cat=deprecation")
case class ExplainRequest(
    index: Index,
    id: String,
    query: Option[Query] = None,
    fetchSource: Option[Boolean] = None,
    parent: Option[String] = None,
    @deprecated(
      "Elasticsearch rejects the lenient URL parameter on explain requests that have a body; this value is ignored and not sent",
      "9.5.3"
    )
    lenient: Option[Boolean] = None,
    preference: Option[String] = None,
    routing: Option[String] = None
) extends Serializable {

  def query(string: String): ExplainRequest             = query(QueryStringQuery(string))
  def query(block: => Query): ExplainRequest            = copy(query = Option(block))
  def fetchSource(fetchSource: Boolean): ExplainRequest = copy(fetchSource = Option(fetchSource))
  @deprecated(
    "Elasticsearch rejects the lenient URL parameter on explain requests that have a body; this value is ignored and not sent",
    "9.5.3"
  )
  def lenient(lenient: Boolean): ExplainRequest         = copy(lenient = Option(lenient))
  def parent(parent: String): ExplainRequest            = copy(parent = Option(parent))
  def preference(preference: String): ExplainRequest    = copy(preference = Option(preference))
  def routing(routing: String): ExplainRequest          = copy(routing = Option(routing))
}
