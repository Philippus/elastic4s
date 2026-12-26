package com.sksamuel.elastic4s.requests.index

import com.sksamuel.elastic4s.ElasticApi.*
import com.sksamuel.elastic4s.handlers.delete.DeleteHandlers
import com.sksamuel.elastic4s.handlers.get.GetHandlers
import com.sksamuel.elastic4s.handlers.index.IndexHandlers
import com.sksamuel.elastic4s.handlers.update.UpdateHandlers
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class DocumentParentParamTest
    extends AnyFunSuite
    with Matchers
    with IndexHandlers
    with GetHandlers
    with UpdateHandlers
    with DeleteHandlers {

  test("index request should not send the parent parameter") {
    val req = indexInto("chemistry").fields("name" -> "oxygen").withId("8").copy(parent = Some("p1"))
    IndexHandler.build(req).params should not contain key("parent")
  }

  test("get request should not send the parent parameter") {
    val req = get("chemistry", "8").copy(parent = Some("p1"))
    GetHandler.build(req).params should not contain key("parent")
  }

  test("update request should not send the parent parameter") {
    val req = updateById("chemistry", "8").doc("name" -> "oxygen").copy(parent = Some("p1"))
    UpdateHandler.build(req).params should not contain key("parent")
  }

  test("delete request should not send the parent parameter") {
    val req = deleteById("chemistry", "8").copy(parent = Some("p1"))
    DeleteByIdHandler.build(req).params should not contain key("parent")
  }
}
