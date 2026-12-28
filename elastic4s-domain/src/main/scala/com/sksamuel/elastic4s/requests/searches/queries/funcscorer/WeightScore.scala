package com.sksamuel.elastic4s.requests.searches.queries.funcscorer

import com.sksamuel.elastic4s.requests.searches.queries.Query
import com.sksamuel.elastic4s.ext.OptionImplicits.*

case class WeightScore(
    weight: Double,
    override val filter: Option[Query] = None,
    override val name: Option[String] = None
) extends ScoreFunction {
  def filter(filter: Query): WeightScore = copy(filter = filter.some)
  def name(name: String): WeightScore    = copy(name = name.some)
}
