package com.sksamuel.elastic4s.requests.update

import com.sksamuel.elastic4s.ElasticApi.*
import com.sksamuel.elastic4s.handlers.bulk.BulkBuilderFn
import com.sksamuel.elastic4s.handlers.update.UpdateHandlers
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.annotation.nowarn

@nowarn("cat=deprecation")
class UpdateVersionParamTest extends AnyFunSuite with Matchers with UpdateHandlers {

  test("update request should not send the version and version_type parameters") {
    val req    = updateById("chemistry", "8").doc("name" -> "oxygen").version(3).versionType("external")
    val params = UpdateHandler.build(req).params
    params should not contain key("version")
    params should not contain key("version_type")
  }

  test("bulk update action line should not contain version and version_type") {
    val req = bulk(updateById("chemistry", "8").doc("name" -> "oxygen").version(3).versionType("external"))
    BulkBuilderFn(req).mkString("\n") shouldBe
      """{"update":{"_index":"chemistry","_id":"8"}}
        |{"doc":{"name":"oxygen"}}""".stripMargin
  }

  test("update request should still send if_seq_no and if_primary_term") {
    val req = updateById("chemistry", "8").doc("name" -> "oxygen").ifSeqNo(1).ifPrimaryTerm(2)
    UpdateHandler.build(req).params should contain allOf ("if_seq_no" -> "1", "if_primary_term" -> "2")
  }
}
