package com.sksamuel.elastic4s.requests.get

import com.sksamuel.elastic4s.ElasticDsl.*
import com.sksamuel.elastic4s.handlers.get.MultiGetBodyBuilder
import com.sksamuel.elastic4s.requests.common.VersionType
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class MultiGetVersionBodyBuilderTest extends AnyFunSuite with Matchers {

  test("multiget body builder should write version and version_type per document") {
    MultiGetBodyBuilder(multiget(get("coldplay", "3").version(7L).versionType(VersionType.External))).string shouldBe
      """{"docs":[{"_index":"coldplay","_id":"3","version":7,"version_type":"external"}]}"""
  }

  test("multiget body builder should write external_gte version type") {
    MultiGetBodyBuilder(multiget(get("coldplay", "3").versionType(VersionType.ExternalGte))).string shouldBe
      """{"docs":[{"_index":"coldplay","_id":"3","version_type":"external_gte"}]}"""
  }
}
