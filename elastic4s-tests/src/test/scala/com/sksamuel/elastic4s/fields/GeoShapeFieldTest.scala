package com.sksamuel.elastic4s.fields

import com.sksamuel.elastic4s.handlers.fields.ElasticFieldBuilderFn
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class GeoShapeFieldTest extends AnyFunSuite with Matchers {
  test("geo_shape fields do not write legacy parameters") {
    val field = GeoShapeField(
      name = "myfield",
      docValues = Some(true),
      ignoreMalformed = Some(true),
      ignoreZValue = Some(false),
      index = Some(true),
      norms = Some(false),
      nullValue = Some("x"),
      store = Some(true),
      tree = Some("quadtree"),
      precision = Some("1m"),
      strategy = Some("recursive"),
      distanceErrorPct = Some(0.025),
      orientation = Some("ccw"),
      pointsOnly = Some(true),
      treeLevels = Some("5")
    )
    ElasticFieldBuilderFn(field).string shouldBe
      """{"type":"geo_shape","doc_values":true,"ignore_malformed":true,"ignore_z_value":false,"index":true,"orientation":"ccw","store":true}"""
  }
}
