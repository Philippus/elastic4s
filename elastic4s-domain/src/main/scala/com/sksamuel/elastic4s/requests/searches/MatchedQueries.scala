package com.sksamuel.elastic4s.requests.searches

import tools.jackson.core.JsonParser
import tools.jackson.databind.{DeserializationContext, ValueDeserializer}

import scala.jdk.CollectionConverters.*

final class ScoredMatchedQueries(val scores: Map[String, Double])
    extends scala.collection.immutable.AbstractSet[String] {
  override def contains(elem: String): Boolean = scores.contains(elem)

  override def iterator: Iterator[String] = scores.keysIterator

  override def incl(elem: String): Set[String] = scores.keySet + elem

  override def excl(elem: String): Set[String] = scores.keySet - elem
}

class MatchedQueriesDeserializer extends ValueDeserializer[Set[String]] {
  override def deserialize(p: JsonParser, ctxt: DeserializationContext): Set[String] = {
    val node = ctxt.readTree(p)
    if (node.isObject)
      new ScoredMatchedQueries(
        node.properties().asScala.map(entry => entry.getKey -> entry.getValue.asDouble()).toMap
      )
    else
      node.values().asScala.map(_.asString()).toSet
  }
}
