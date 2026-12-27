package com.sksamuel.elastic4s.requests.searches.queries.geo

import com.sksamuel.elastic4s.handlers.searches.queries.geo.{GeoBoundingBoxQueryBodyFn, GeoShapeQueryBodyFn}
import com.sksamuel.elastic4s.handlers.searches.queries.sort.GeoDistanceSortBuilderFn
import com.sksamuel.elastic4s.requests.searches.GeoPoint
import com.sksamuel.elastic4s.requests.searches.sort.GeoDistanceSort
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class DroppedGeoOptionsTest extends AnyFunSuite with Matchers {

  private val shape = InlineShape(PointShape(GeoPoint(1.0, 2.0)))

  test("geo_shape should write strategy inside the field object") {
    GeoShapeQueryBodyFn(GeoShapeQuery("loc", shape).strategy(SpatialStrategy.Recursive)).string shouldBe
      """{"geo_shape":{"loc":{"shape":{"type":"point","coordinates":[2.0,1.0]},"strategy":"recursive"}}}"""
    GeoShapeQueryBodyFn(GeoShapeQuery("loc", shape).strategy(SpatialStrategy.Term)).string shouldBe
      """{"geo_shape":{"loc":{"shape":{"type":"point","coordinates":[2.0,1.0]},"strategy":"term"}}}"""
  }

  test("geo_bounding_box should write cornersOGC as bottom_left and top_right") {
    val query = GeoBoundingBoxQuery("loc").withCornersOGC(GeoPoint(1.0, 2.0), GeoPoint(3.0, 4.0))
    GeoBoundingBoxQueryBodyFn(query).string shouldBe
      """{"geo_bounding_box":{"loc":{"bottom_left":{"lat":1.0,"lon":2.0},"top_right":{"lat":3.0,"lon":4.0}}}}"""
  }

  test("_geo_distance sort should write validation_method") {
    val sort = GeoDistanceSort("loc", points = Seq(GeoPoint(40.0, -70.0))).validation(GeoValidationMethod.Strict)
    GeoDistanceSortBuilderFn(sort).string should endWith("""],"validation_method":"STRICT"}}""")
  }
}
