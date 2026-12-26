package com.sksamuel.elastic4s.requests.searches.queries

import scala.annotation.nowarn

@nowarn("cat=deprecation")
case class IdQuery(
    ids: Seq[Any],
    @deprecated("types are no longer supported by the ids query and are no longer sent", "9.5.3")
    types: Seq[String] = Nil,
    boost: Option[Double] = None,
    queryName: Option[String] = None
) extends Query {

  @deprecated("types are no longer supported by the ids query and are no longer sent", "9.5.3")
  def types(types: Iterable[String]): IdQuery      = copy(types = types.toSeq)
  @deprecated("types are no longer supported by the ids query and are no longer sent", "9.5.3")
  def types(first: String, rest: String*): IdQuery = copy(types = first +: rest)

  def queryName(name: String): IdQuery = copy(queryName = Option(name))
  def boost(boost: Double): IdQuery    = copy(boost = Option(boost))
}
