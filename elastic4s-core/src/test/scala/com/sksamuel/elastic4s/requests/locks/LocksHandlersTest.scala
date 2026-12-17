package com.sksamuel.elastic4s.requests.locks

import com.sksamuel.elastic4s.HttpEntity
import com.sksamuel.elastic4s.handlers.locks.LocksHandlers
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers.*

class LocksHandlersTest extends AnyFlatSpec with LocksHandlers {

  "AcquireGlobalLockHandler" should "create the lock document with the typeless create endpoint" in {
    val request = AcquireGlobalLockHandler.build(AcquireGlobalLock())
    request.method shouldBe "PUT"
    request.endpoint shouldBe "/fs/_create/global"
    request.entity shouldBe Some(HttpEntity("{}", "application/json"))
  }

  "ReleaseGlobalLockHandler" should "delete the lock document with the typeless doc endpoint" in {
    val request = ReleaseGlobalLockHandler.build(ReleaseGlobalLock())
    request.method shouldBe "DELETE"
    request.endpoint shouldBe "/fs/_doc/global"
  }
}
