package com.sksamuel.elastic4s.fields

import com.sksamuel.elastic4s.ElasticDsl.*
import com.sksamuel.elastic4s.handlers.fields.ElasticFieldBuilderFn
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.annotation.nowarn

@nowarn("cat=deprecation")
class FieldBoostNotWrittenTest extends AnyFunSuite with Matchers {
  test("field mappings do not contain boost") {
    val fields = Seq(
      textField("a").boost(2.0),
      keywordField("b").copy(boost = Some(2.0)),
      booleanField("c").copy(boost = Some(2.0)),
      dateField("d").boost(2.0),
      ipField("e").boost(2.0),
      longField("f").copy(boost = Some(2.0)),
      geopointField("g").copy(boost = Some(2.0)),
      geoshapeField("h").copy(boost = Some(2.0))
    )
    fields.foreach { field =>
      ElasticFieldBuilderFn(field).string should not include "boost"
    }
  }
}
