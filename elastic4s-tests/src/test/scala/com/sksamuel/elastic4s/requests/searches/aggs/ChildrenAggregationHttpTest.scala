package com.sksamuel.elastic4s.requests.searches.aggs

import com.sksamuel.elastic4s.requests.searches.DateHistogramInterval
import com.sksamuel.elastic4s.requests.searches.aggs.responses.bucket.{DateHistogram, Terms}
import com.sksamuel.elastic4s.testkit.DockerTests
import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.should.Matchers

class ChildrenAggregationHttpTest extends AnyFreeSpec with DockerTests with Matchers {

  private val indexName = "childrenaggs"

  deleteIdx(indexName)

  client.execute {
    createIndex(indexName).mapping {
      properties(
        textField("question"),
        dateField("date").format("dd/MM/yyyy"),
        textField("text").fielddata(true),
        joinField("relation").relation("question", "answer")
      )
    }
  }.await

  private def question(id: String, text: String, date: String) =
    indexInto(indexName)
      .fields(Map("question" -> text, "date" -> date, "relation" -> "question"))
      .id(id)
      .routing(id)

  private def answer(parentId: String, text: String) =
    indexInto(indexName)
      .fields(Map("text" -> text, "relation" -> Map("name" -> "answer", "parent" -> parentId)))
      .routing(parentId)

  client.execute {
    bulk(
      question("1", "in quantum leap, why is sam leaping", "10/09/2017"),
      question("2", "who is the best star trek character", "28/11/2017"),
      question("3", "will GRRRRMartin ever finish book 6?", "05/12/2017"),
      answer("1", "in the last episode he meets God"),
      answer("1", "God indicates he's doing the leaping himself"),
      answer("1", "It's clear that God is involved somehow"),
      answer("2", "Obviously it's commander riker"),
      answer("2", "Some would say Worf is better than even Riker"),
      answer("2", "commander riker sits on chairs like a boss")
    ).refreshImmediately
  }.await

  "child aggs" - {
    "should support sub aggs" in {
      // find the questions per month, then for each question link to the children, then find the top term in those children
      // so we're finding the top term per month
      val resp = client.execute {
        search(indexName).matchAllQuery().aggs(
          dateHistogramAgg("agg1", "date").calendarInterval(DateHistogramInterval.Month).addSubagg(
            childrenAggregation("agg2", "answer").addSubagg(
              termsAgg("agg3", "text").size(1)
            )
          )
        )
      }.await.result

      val buckets = resp.aggs.result[DateHistogram]("agg1").buckets

      val september        = buckets.find(_.date == "01/09/2017").get
      val septemberAnswers = september.children("agg2")
      septemberAnswers.docCount shouldBe 3
      septemberAnswers.result[Terms]("agg3").buckets.head.key shouldBe "god"

      val november        = buckets.find(_.date == "01/11/2017").get
      val novemberAnswers = november.children("agg2")
      novemberAnswers.docCount shouldBe 3
      novemberAnswers.result[Terms]("agg3").buckets.head.key shouldBe "riker"

      val december = buckets.find(_.date == "01/12/2017").get
      december.children("agg2").docCount shouldBe 0
    }
  }
}
