package com.sksamuel.elastic4s.analysis

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class SynonymsSetsTokenFilterTest extends AnyWordSpec with Matchers {

  private val inline = Set("a => b")

  "SynonymTokenFilter" should {
    "write a single synonyms set as a string" in {
      SynonymTokenFilter("my_synonym", synonyms = inline).synonymsSet("a").build.string shouldBe
        """{"type":"synonym","synonyms_set":"a"}"""
    }
    "write a single entry of synonymsSets as a string" in {
      SynonymTokenFilter("my_synonym", synonyms = inline).synonymsSets(Seq("a")).build.string shouldBe
        """{"type":"synonym","synonyms_set":"a"}"""
    }
    "write several synonyms sets as an array" in {
      SynonymTokenFilter("my_synonym", synonyms = inline).synonymsSets(Seq("a", "b")).build.string shouldBe
        """{"type":"synonym","synonyms_set":["a","b"]}"""
    }
    "combine synonymsSet and synonymsSets" in {
      SynonymTokenFilter("my_synonym", synonymsSet = Some("a"), synonymsSets = Seq("b")).build.string shouldBe
        """{"type":"synonym","synonyms_set":["a","b"]}"""
    }
    "accept synonymsSets as the only source" in {
      SynonymTokenFilter("my_synonym", synonymsSets = Seq("a", "b")).build.string shouldBe
        """{"type":"synonym","synonyms_set":["a","b"]}"""
    }
  }

  "SynonymGraphTokenFilter" should {
    "write a single synonyms set as a string" in {
      SynonymGraphTokenFilter("my_synonym", synonyms = inline).synonymsSet("a").build.string shouldBe
        """{"type":"synonym_graph","synonyms_set":"a"}"""
    }
    "write several synonyms sets as an array" in {
      SynonymGraphTokenFilter("my_synonym", synonyms = inline).synonymsSets(Seq("a", "b")).build.string shouldBe
        """{"type":"synonym_graph","synonyms_set":["a","b"]}"""
    }
    "accept synonymsSets as the only source" in {
      SynonymGraphTokenFilter("my_synonym", synonymsSets = Seq("a", "b")).build.string shouldBe
        """{"type":"synonym_graph","synonyms_set":["a","b"]}"""
    }
  }
}
