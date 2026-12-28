package com.sksamuel.elastic4s.requests.searches.queries.funcscorer

import com.sksamuel.elastic4s.requests.script.Script
import com.sksamuel.elastic4s.requests.searches.queries.Query
import com.sksamuel.elastic4s.ext.OptionImplicits.*

case class ScriptScore(
    script: Script,
    weight: Option[Double] = None,
    override val filter: Option[Query] = None,
    override val name: Option[String] = None
) extends ScoreFunction {
  def weight(weight: Double): ScriptScore = copy(weight = weight.some)
  def filter(filter: Query): ScriptScore  = copy(filter = filter.some)
  def name(name: String): ScriptScore     = copy(name = name.some)
}
