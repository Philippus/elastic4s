package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.ElasticDsl.*
import com.sksamuel.elastic4s.requests.admin.IndicesOptionsRequest
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class MultiSearchBuilderFnTest extends AnyWordSpec with Matchers {

  private val searchRequest: SearchRequest = search("someIndex")

  "MultiSearchBuilderFn" should {
    "build multisearch request without indices options" in {
      val searchStr = MultiSearchBuilderFn(multi(searchRequest))
      searchStr.linesIterator.next() shouldBe """{"index":"someIndex"}"""
    }
    "build multisearch request with routing" in {
      val req = searchRequest.routing("someRouting")
      MultiSearchBuilderFn(multi(req)).linesIterator.next() shouldBe """{"index":"someIndex","routing":"someRouting"}"""
    }
    "build multisearch request with default ignore_unavailable indices option" in {
      val req = searchRequest.indicesOptions(IndicesOptionsRequest())
      MultiSearchBuilderFn(multi(req)).linesIterator.next() shouldBe """{"index":"someIndex"}"""
    }
    "build multisearch request with ignore_unavailable indices option" in {
      val req = searchRequest.indicesOptions(IndicesOptionsRequest(ignoreUnavailable = true))
      MultiSearchBuilderFn(
        multi(req)
      ).linesIterator.next() shouldBe """{"index":"someIndex","ignore_unavailable":"true"}"""

    }
    "build multisearch request with allow_no_indices indices option" in {
      val req = searchRequest.indicesOptions(IndicesOptionsRequest(allowNoIndices = true))
      MultiSearchBuilderFn(
        multi(req)
      ).linesIterator.next() shouldBe """{"index":"someIndex","allow_no_indices":"true"}"""
    }
    "build multisearch request with expand_wildcards indices option" in {
      val all    = searchRequest.indicesOptions(IndicesOptionsRequest(expandWildcardClosed = true))
      val closed =
        searchRequest.indicesOptions(IndicesOptionsRequest(expandWildcardsOpen = false, expandWildcardClosed = true))
      val none   = searchRequest.indicesOptions(IndicesOptionsRequest(expandWildcardsOpen = false))
      MultiSearchBuilderFn(multi(all)).linesIterator.next() shouldBe
        """{"index":"someIndex","expand_wildcards":"all"}"""
      MultiSearchBuilderFn(multi(closed)).linesIterator.next() shouldBe
        """{"index":"someIndex","expand_wildcards":"closed"}"""
      MultiSearchBuilderFn(multi(none)).linesIterator.next() shouldBe
        """{"index":"someIndex","expand_wildcards":"none"}"""
    }
    "build multisearch request with all indices options" in {
      val req = searchRequest.indicesOptions(
        IndicesOptionsRequest(allowNoIndices = true, ignoreUnavailable = true, expandWildcardClosed = true)
      )
      MultiSearchBuilderFn(multi(req)).linesIterator.next() shouldBe
        """{"index":"someIndex","ignore_unavailable":"true","allow_no_indices":"true","expand_wildcards":"all"}"""
    }
  }
}
