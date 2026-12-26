package com.sksamuel.elastic4s.requests.reindex

import com.sksamuel.elastic4s.handlers.reindex.ReindexBuilderFn
import com.sksamuel.elastic4s.requests.common.VersionType
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.concurrent.duration.*

class ReindexRemoteOptionsTest extends AnyFunSuite with Matchers {
  import com.sksamuel.elastic4s.ElasticApi.*

  test("reindex content builder should support remote api key, headers and timeouts") {
    val req = reindex("source", "target")
      .remote("https://remote:9200")
      .remoteApiKey("my-key")
      .remoteHeaders(Map("X-Opaque-Id" -> "abc"))
      .remoteSocketTimeout(90.seconds)
      .remoteConnectTimeout(500.millis)

    ReindexBuilderFn(req).string shouldBe
      """{"source":{"remote":{"host":"https://remote:9200","api_key":"my-key","headers":{"X-Opaque-Id":"abc"},"socket_timeout":"90000ms","connect_timeout":"500ms"},"index":["source"]},"dest":{"index":"target"}}"""
  }

  test("reindex content builder should reject an api key combined with an Authorization header") {
    val req = reindex("source", "target")
      .remote("https://remote:9200")
      .remoteApiKey("my-key")
      .remoteHeaders(Map("authorization" -> "Basic abc"))

    an[IllegalArgumentException] should be thrownBy ReindexBuilderFn(req)
  }

  test("reindex content builder should reject createOnly with a non-internal version type") {
    val req = reindex("source", "target").createOnly(true).versionType(VersionType.ExternalGte)

    val e = the[IllegalArgumentException] thrownBy ReindexBuilderFn(req)
    e.getMessage should include("createOnly only supports the internal version type")
  }

  test("reindex content builder should allow createOnly with the internal version type") {
    val req = reindex("source", "target").createOnly(true).versionType(VersionType.Internal)

    ReindexBuilderFn(req).string shouldBe
      """{"source":{"index":["source"]},"dest":{"index":"target","version_type":"internal","op_type":"create"}}"""
  }

  test("reindex content builder should allow index op type with an external version type") {
    val req = reindex("source", "target").createOnly(false).versionType(VersionType.External)

    ReindexBuilderFn(req).string shouldBe
      """{"source":{"index":["source"]},"dest":{"index":"target","version_type":"external","op_type":"index"}}"""
  }
}
