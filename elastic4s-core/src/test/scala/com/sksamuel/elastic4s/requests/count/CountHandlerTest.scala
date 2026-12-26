package com.sksamuel.elastic4s.requests.count

import com.sksamuel.elastic4s.ElasticDsl.*
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class CountHandlerTest extends AnyWordSpec with Matchers {

  "CountHandler" should {
    "send the routing parameter" in {
      CountHandler.build(count("someIndex").routing("a,b")).params.get("routing") shouldBe Some("a,b")
    }
    "not send routing when it is not set" in {
      CountHandler.build(count("someIndex")).params.get("routing") shouldBe None
    }
  }
}
