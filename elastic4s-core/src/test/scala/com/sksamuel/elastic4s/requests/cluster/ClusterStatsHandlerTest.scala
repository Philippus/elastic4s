package com.sksamuel.elastic4s.requests.cluster

import com.sksamuel.elastic4s.handlers.cluster.ClusterHandlers
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import scala.concurrent.duration.*

class ClusterStatsHandlerTest extends AnyFlatSpec with Matchers with ClusterHandlers {

  "ClusterStatsHandler" should "send include_remotes and timeout" in {
    val request = ClusterStatsRequest().includeRemotes(true).timeout("10s")
    val built   = ClusterStatsHandler.build(request)
    built.endpoint shouldBe "/_cluster/stats"
    built.params should contain("include_remotes" -> "true")
    built.params should contain("timeout" -> "10s")
  }

  it should "convert a duration timeout" in {
    ClusterStatsHandler.build(ClusterStatsRequest().timeout(5.seconds)).params should contain(
      "timeout" -> "5000000000nanos"
    )
  }

  it should "keep human and pretty and not send options by default" in {
    val built = ClusterStatsHandler.build(ClusterStatsRequest())
    built.params shouldBe Map("human" -> "true", "pretty" -> "true")
  }
}
