package com.sksamuel.elastic4s.requests.update

import com.sksamuel.elastic4s.Index
import com.sksamuel.elastic4s.handlers.update.UpdateHandlers
import com.sksamuel.elastic4s.requests.searches.queries.matches.MatchAllQuery
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import scala.annotation.nowarn
import scala.concurrent.duration.*

@nowarn("cat=deprecation")
class UpdateRequestOptionsHandlerTest extends AnyFlatSpec with Matchers with UpdateHandlers {

  "UpdateHandler" should "send timeout in milliseconds" in {
    UpdateHandler.build(UpdateRequest(Index("idx"), "1").timeout(5.seconds)).params should
      contain("timeout" -> "5000ms")
  }

  it should "not send timeout when unset or infinite" in {
    UpdateHandler.build(UpdateRequest(Index("idx"), "1")).params should not contain key("timeout")
    UpdateHandler.build(UpdateRequest(Index("idx"), "1", timeout = Some(Duration.Inf))).params should not contain key(
      "timeout"
    )
  }

  "SyncUpdateByQueryHandler" should "send pipeline and max_docs" in {
    val params = SyncUpdateByQueryHandler.build(
      UpdateByQueryRequest("idx", MatchAllQuery(), pipeline = Some("p1")).maxDocs(10)
    ).params
    params should contain("pipeline" -> "p1")
    params should contain("max_docs" -> "10")
  }

  "AsyncUpdateByQueryHandler" should "send pipeline and max_docs" in {
    val params = AsyncUpdateByQueryHandler.build(
      UpdateByQueryAsyncRequest("idx", MatchAllQuery(), pipeline = Some("p1")).maxDocs(10)
    ).params
    params should contain("pipeline" -> "p1")
    params should contain("max_docs" -> "10")
  }

  it should "not send pipeline or max_docs when unset" in {
    val params = AsyncUpdateByQueryHandler.build(UpdateByQueryAsyncRequest("idx", MatchAllQuery())).params
    params should not contain key("pipeline")
    params should not contain key("max_docs")
  }

  it should "not send the deprecated size, which Elasticsearch rejects" in {
    val sync  = SyncUpdateByQueryHandler.build(UpdateByQueryRequest("idx", MatchAllQuery()).size(10)).params
    val async = AsyncUpdateByQueryHandler.build(UpdateByQueryAsyncRequest("idx", MatchAllQuery()).size(10)).params
    sync should not contain key("size")
    sync should not contain key("max_docs")
    async should not contain key("size")
    async should not contain key("max_docs")
  }
}
