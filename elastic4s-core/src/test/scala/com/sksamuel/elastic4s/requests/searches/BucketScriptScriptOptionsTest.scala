package com.sksamuel.elastic4s.requests.searches

import com.sksamuel.elastic4s.ElasticApi.*
import com.sksamuel.elastic4s.requests.script.{Script, ScriptType}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class BucketScriptScriptOptionsTest extends AnyFunSuite with Matchers {

  private def build(script: Script): String =
    SearchBodyBuilderFn(SearchRequest("myindex").aggs(bucketScriptAggregation(
      "agg",
      script,
      Map("a" -> "total")
    ))).string

  test("bucket_script should keep writing a plain source script as a string") {
    build(Script("params.a * 2")) shouldBe
      """{"aggs":{"agg":{"bucket_script":{"buckets_path":{"a":"total"},"script":"params.a * 2"}}}}"""
  }

  test("bucket_script should write the language and params of a script") {
    build(Script("params.a * params.factor").lang("painless").param("factor", 3)) shouldBe
      """{"aggs":{"agg":{"bucket_script":{"buckets_path":{"a":"total"},"script":{"lang":"painless","source":"params.a * params.factor","params":{"factor":3}}}}}}"""
  }

  test("bucket_script should write a stored script by id") {
    build(Script("my-stored-script", scriptType = ScriptType.Stored)) shouldBe
      """{"aggs":{"agg":{"bucket_script":{"buckets_path":{"a":"total"},"script":{"id":"my-stored-script"}}}}}"""
  }
}
