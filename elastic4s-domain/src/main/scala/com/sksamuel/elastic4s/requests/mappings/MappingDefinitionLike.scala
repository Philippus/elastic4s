package com.sksamuel.elastic4s.requests.mappings

import com.sksamuel.elastic4s.fields.ElasticField
import com.sksamuel.elastic4s.requests.mappings.dynamictemplate.{DynamicMapping, DynamicTemplateRequest}
import com.sksamuel.elastic4s.requests.searches.RuntimeMapping

trait MappingDefinitionLike {
  @deprecated("Elasticsearch no longer accepts the _all root mapping parameter and it is not sent", "9.5.3")
  def all: Option[Boolean]
  def source: Option[Boolean]
  def sourceExcludes: Seq[String]
  def dateDetection: Option[Boolean]
  def numericDetection: Option[Boolean]
  def size: Option[Boolean]
  def dynamicDateFormats: Seq[String]
  def properties: Seq[ElasticField]
  @deprecated("Elasticsearch no longer accepts the _analyzer root mapping parameter and it is not sent", "9.5.3")
  def analyzer: Option[String]
  @deprecated("Elasticsearch no longer accepts the _boost root mapping parameter and it is not sent", "9.5.3")
  def boostName: Option[String]
  @deprecated("Elasticsearch no longer accepts the _boost root mapping parameter and it is not sent", "9.5.3")
  def boostNullValue: Option[Double]
  @deprecated("Elasticsearch no longer accepts the _parent root mapping parameter and it is not sent", "9.5.3")
  def parent: Option[String]
  def dynamic: Option[DynamicMapping]
  def meta: Map[String, Any]
  def routing: Option[Routing]
  def templates: Seq[DynamicTemplateRequest]
  def rawSource: Option[String]
  def runtimes: Seq[RuntimeMapping]
}
