package com.sksamuel.elastic4s.requests.cat

import com.sksamuel.elastic4s.Indexes
import com.sksamuel.elastic4s.ext.OptionImplicits.*

case class CatSegments(
    indices: Indexes,
    allowClosed: Option[Boolean] = None,
    expandWildcards: Option[String] = None,
    ignoreUnavailable: Option[Boolean] = None,
    allowNoIndices: Option[Boolean] = None,
    ignoreThrottled: Option[Boolean] = None
) {
  def allowClosed(allow: Boolean): CatSegments        = copy(allowClosed = allow.some)
  def expandWildcards(expand: String): CatSegments    = copy(expandWildcards = expand.some)
  def ignoreUnavailable(ignore: Boolean): CatSegments = copy(ignoreUnavailable = ignore.some)
  def allowNoIndices(allow: Boolean): CatSegments     = copy(allowNoIndices = allow.some)
  def ignoreThrottled(ignore: Boolean): CatSegments   = copy(ignoreThrottled = ignore.some)
}
