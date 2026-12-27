package com.sksamuel.elastic4s.requests.update

import com.sksamuel.elastic4s.Index
import com.sksamuel.elastic4s.handlers.update.UpdateHandlers
import com.sksamuel.elastic4s.requests.searches.queries.matches.MatchAllQuery
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import scala.concurrent.duration.*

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

  "SyncUpdateByQueryHandler" should "send pipeline and map size to max_docs" in {
    val params = SyncUpdateByQueryHandler.build(
      UpdateByQueryRequest("idx", MatchAllQuery(), pipeline = Some("p1")).size(10)
    ).params
    params should contain("pipeline" -> "p1")
    params should contain("max_docs" -> "10")
    params should not contain key("size")
  }

  "AsyncUpdateByQueryHandler" should "send pipeline and map size to max_docs" in {
    val params = AsyncUpdateByQueryHandler.build(
      UpdateByQueryAsyncRequest("idx", MatchAllQuery(), pipeline = Some("p1")).size(10)
    ).params
    params should contain("pipeline" -> "p1")
    params should contain("max_docs" -> "10")
  }

  it should "not send pipeline or max_docs when unset" in {
    val params = AsyncUpdateByQueryHandler.build(UpdateByQueryAsyncRequest("idx", MatchAllQuery())).params
    params should not contain key("pipeline")
    params should not contain key("max_docs")
  }
}
