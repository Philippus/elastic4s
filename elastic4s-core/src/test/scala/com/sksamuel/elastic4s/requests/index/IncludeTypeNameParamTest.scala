package com.sksamuel.elastic4s.requests.index

import com.sksamuel.elastic4s.ElasticApi.*
import com.sksamuel.elastic4s.handlers.index.IndexAdminHandlers
import com.sksamuel.elastic4s.handlers.index.mapping.MappingHandlers
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.annotation.nowarn

@nowarn("cat=deprecation")
class IncludeTypeNameParamTest extends AnyFunSuite with Matchers with IndexAdminHandlers with MappingHandlers {

  test("create index request should not send the include_type_name parameter") {
    val req = createIndex("chemistry").copy(includeTypeName = Some(true))
    CreateIndexHandler.build(req).params should not contain key("include_type_name")
  }

  test("put mapping request should not send the include_type_name parameter") {
    val req = putMapping("chemistry").includeTypeName(true)
    PutMappingHandler.build(req).params should not contain key("include_type_name")
  }
}
