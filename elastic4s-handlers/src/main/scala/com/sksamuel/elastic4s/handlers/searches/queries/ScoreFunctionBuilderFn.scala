package com.sksamuel.elastic4s.handlers.searches.queries

import com.sksamuel.elastic4s.json.XContentBuilder
import com.sksamuel.elastic4s.requests.searches.queries.funcscorer.{
  ExponentialDecayScore,
  FieldValueFactor,
  GaussianDecayScore,
  LinearDecayScore,
  RandomScoreFunction,
  ScoreFunction,
  ScriptScore,
  WeightScore
}

object ScoreFunctionBuilderFn {
  def apply(func: ScoreFunction): XContentBuilder = {
    val builder = func match {
      case r: RandomScoreFunction   => RandomScoreFunctionBuilderFn(r)
      case g: GaussianDecayScore    => GaussianDecayScoreBuilderFn(g)
      case s: ScriptScore           => ScriptScoreBuilderFn(s)
      case f: FieldValueFactor      => FieldValueFactorBuilderFn(f)
      case e: ExponentialDecayScore => ExponentialDecayScoreBuilderFn(e)
      case w: WeightScore           => WeightBuilderFn(w)
      case l: LinearDecayScore      => LinearDecayScoreBuilderFn(l)
    }
    func.name.foreach(builder.field("_name", _))
    builder
  }
}
