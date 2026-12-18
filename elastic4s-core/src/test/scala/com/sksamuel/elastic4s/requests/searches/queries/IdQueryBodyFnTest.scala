package com.sksamuel.elastic4s.requests.searches.queries

import com.sksamuel.elastic4s.handlers.searches.queries.term.IdQueryBodyFn
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class IdQueryBodyFnTest extends AnyFunSuite with Matchers {

  test("ids query does not write type") {
    IdQueryBodyFn(IdQuery(Seq("1", "2"), Seq("a", "b"))).string shouldBe
      """{"ids":{"values":["1","2"]}}"""
  }
}
