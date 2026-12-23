package com.sksamuel.elastic4s.fields

import scala.annotation.nowarn

import com.sksamuel.elastic4s.ext.OptionImplicits.*
import scala.annotation.nowarn

object CompletionField {
  val `type`: String = "completion"
}
@nowarn("cat=deprecation")
case class CompletionField(
    name: String,
    analyzer: Option[String] = None,
    @deprecated(
      "Elasticsearch no longer accepts boost on field mappings; use the query-level boost instead",
      "9.5.3"
    ) boost: Option[Double] = None,
    copyTo: Seq[String] = Nil,
    @deprecated(
      "The completion mapper does not support this parameter and it is not sent",
      "9.5.3"
    ) index: Option[Boolean] = None,
    @deprecated(
      "The completion mapper does not support this parameter and it is not sent",
      "9.5.3"
    ) indexOptions: Option[String] = None,
    @deprecated(
      "The completion mapper does not support this parameter and it is not sent",
      "9.5.3"
    ) ignoreAbove: Option[Int] = None,
    @deprecated(
      "The completion mapper does not support this parameter and it is not sent",
      "9.5.3"
    ) ignoreMalformed: Option[Boolean] = None,
    maxInputLength: Option[Int] = None,
    @deprecated(
      "The completion mapper does not support this parameter and it is not sent",
      "9.5.3"
    ) norms: Option[Boolean] = None,
    nullValue: Option[String] = None,
    preserveSeparators: Option[Boolean] = None,
    preservePositionIncrements: Option[Boolean] = None,
    @deprecated(
      "The completion mapper does not support this parameter and it is not sent",
      "9.5.3"
    ) similarity: Option[String] = None,
    searchAnalyzer: Option[String] = None,
    @deprecated(
      "The completion mapper does not support this parameter and it is not sent",
      "9.5.3"
    ) store: Option[Boolean] = None,
    @deprecated(
      "The completion mapper does not support this parameter and it is not sent",
      "9.5.3"
    ) termVector: Option[String] = None,
    contexts: Seq[ContextField] = Nil,
    meta: Map[String, Any] = Map.empty
) extends ElasticField {
  override def `type`: String = CompletionField.`type`

  def analyzer(name: String): CompletionField                                          = copy(analyzer = name.some)
  def searchAnalyzer(name: String): CompletionField                                    = copy(searchAnalyzer = name.some)
  def preserveSeparators(preserveSeparators: Boolean): CompletionField                 =
    copy(preserveSeparators = preserveSeparators.some)
  def preservePositionIncrements(preservePositionIncrements: Boolean): CompletionField =
    copy(preservePositionIncrements = preservePositionIncrements.some)
  def maxInputLength(maxInputLength: Int): CompletionField                             = copy(maxInputLength = maxInputLength.some)
}
