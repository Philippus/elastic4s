package com.sksamuel.elastic4s.analysis.tokenizers

import com.sksamuel.elastic4s.analysis.{PathHierarchyTokenizer, PatternTokenizer}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class TokenizerOptionWritingTest extends AnyWordSpec with Matchers {

  "PathHierarchyTokenizer" should {
    "write buffer_size when smaller than the default" in {
      PathHierarchyTokenizer("t", bufferSize = 512).build.string shouldBe
        """{"type":"path_hierarchy","delimiter":"/","replacement":"/","buffer_size":512}"""
    }
    "omit buffer_size when equal to the default" in {
      PathHierarchyTokenizer("t").build.string shouldBe
        """{"type":"path_hierarchy","delimiter":"/","replacement":"/"}"""
    }
  }

  "PatternTokenizer" should {
    "write group 0" in {
      PatternTokenizer("t").group(0).build.string shouldBe """{"type":"pattern","pattern":"\\W+","group":0}"""
    }
    "omit group when equal to the default" in {
      PatternTokenizer("t").build.string shouldBe """{"type":"pattern","pattern":"\\W+"}"""
    }
  }
}
