package com.sksamuel.elastic4s.requests.searches.queries.matches

import com.sksamuel.elastic4s.requests.common.Operator
import com.sksamuel.elastic4s.requests.searches.queries.Query
import com.sksamuel.elastic4s.ext.OptionImplicits.*

import scala.annotation.nowarn

@nowarn("cat=deprecation")
case class MatchQuery(
    field: String,
    value: Any,
    analyzer: Option[String] = None,
    boost: Option[Double] = None,
    @deprecated("cutoff_frequency is no longer supported by Elasticsearch and is no longer sent", "9.5.3")
    cutoffFrequency: Option[Double] = None,
    fuzziness: Option[String] = None,
    fuzzyRewrite: Option[String] = None,
    fuzzyTranspositions: Option[Boolean] = None,
    lenient: Option[Boolean] = None,
    maxExpansions: Option[Int] = None,
    minimumShouldMatch: Option[String] = None,
    operator: Option[Operator] = None,
    prefixLength: Option[Int] = None,
    queryName: Option[String] = None,
    autoGenerateSynonymsPhraseQuery: Option[Boolean] = None,
    zeroTermsQuery: Option[ZeroTermsQuery] = None
) extends Query {
  def analyzer(an: String): MatchQuery = copy(analyzer = an.some)

  def autoGenerateSynonymsPhraseQuery(autoGenerate: Boolean): MatchQuery =
    copy(autoGenerateSynonymsPhraseQuery = autoGenerate.some)

  def boost(boost: Double): MatchQuery               = copy(boost = boost.some)
  @deprecated("cutoff_frequency is no longer supported by Elasticsearch and is no longer sent", "9.5.3")
  def cutoffFrequency(f: Double): MatchQuery         = copy(cutoffFrequency = f.some)
  def lenient(lenient: Boolean): MatchQuery          = copy(lenient = lenient.some)
  def fuzziness(fuzziness: String): MatchQuery       = copy(fuzziness = fuzziness.some)
  def fuzzyRewrite(fuzzyRewrite: String): MatchQuery = copy(fuzzyRewrite = fuzzyRewrite.some)
  def prefixLength(prefixLength: Int): MatchQuery    = copy(prefixLength = prefixLength.some)

  def fuzzyTranspositions(f: Boolean): MatchQuery =
    copy(fuzzyTranspositions = f.some)

  def maxExpansions(max: Int): MatchQuery = copy(maxExpansions = max.some)

  def minimumShouldMatch(min: String): MatchQuery = copy(minimumShouldMatch = min.some)

  def withAndOperator(): MatchQuery      = operator("AND")
  def withOrOperator(): MatchQuery       = operator("OR")
  def operator(op: String): MatchQuery   = copy(operator = Operator.valueOf(op.toUpperCase).some)
  def operator(op: Operator): MatchQuery = copy(operator = op.some)

  def queryName(queryName: String): MatchQuery = copy(queryName = queryName.some)

  def zeroTermsQuery(zeroTermsQuery: String): MatchQuery         =
    copy(zeroTermsQuery = ZeroTermsQuery.valueOf(zeroTermsQuery).some)
  def zeroTermsQuery(zeroTermsQuery: ZeroTermsQuery): MatchQuery =
    copy(zeroTermsQuery = zeroTermsQuery.some)
}
