package com.sksamuel.elastic4s.requests.mappings

import com.sksamuel.elastic4s.fields.ElasticField
import com.sksamuel.elastic4s.requests.mappings.dynamictemplate.{DynamicMapping, DynamicTemplateRequest}
import com.sksamuel.elastic4s.requests.searches.RuntimeMapping

import scala.annotation.nowarn

@nowarn("cat=deprecation")
case class MappingDefinition(
    properties: Seq[ElasticField] = Nil,
    @deprecated("Elasticsearch no longer accepts the _all root mapping parameter and it is not sent", "9.5.3")
    all: Option[Boolean] = None,
    source: Option[Boolean] = None,
    sourceExcludes: Seq[String] = Nil,
    dateDetection: Option[Boolean] = None,
    numericDetection: Option[Boolean] = None,
    size: Option[Boolean] = None,
    dynamicDateFormats: Seq[String] = Nil,
    @deprecated("Elasticsearch no longer accepts the _analyzer root mapping parameter and it is not sent", "9.5.3")
    analyzer: Option[String] = None,
    @deprecated("Elasticsearch no longer accepts the _boost root mapping parameter and it is not sent", "9.5.3")
    boostName: Option[String] = None,
    @deprecated("Elasticsearch no longer accepts the _boost root mapping parameter and it is not sent", "9.5.3")
    boostNullValue: Option[Double] = None,
    @deprecated("Elasticsearch no longer accepts the _parent root mapping parameter and it is not sent", "9.5.3")
    parent: Option[String] = None,
    dynamic: Option[DynamicMapping] = None,
    meta: Map[String, Any] = Map.empty,
    routing: Option[Routing] = None,
    templates: Seq[DynamicTemplateRequest] = Nil,
    rawSource: Option[String] = None,
    runtimes: Seq[RuntimeMapping] = Nil
) extends MappingDefinitionLike {

  import com.sksamuel.elastic4s.ext.OptionImplicits.*

  @deprecated("Elasticsearch no longer accepts the _all root mapping parameter and it is not sent", "9.5.3")
  def all(all: Boolean): MappingDefinition                                = copy(all = all.some)
  def source(source: Boolean): MappingDefinition                          = copy(source = source.some)
  def sourceExcludes(sourceExcludes: String*): MappingDefinition          = copy(sourceExcludes = sourceExcludes)
  def sourceExcludes(sourceExcludes: Iterable[String]): MappingDefinition = copy(sourceExcludes = sourceExcludes.toSeq)
  @deprecated("Elasticsearch no longer accepts the _analyzer root mapping parameter and it is not sent", "9.5.3")
  def analyzer(analyzer: String): MappingDefinition                       = copy(analyzer = analyzer.some)

  @deprecated("Elasticsearch no longer accepts the _boost root mapping parameter and it is not sent", "9.5.3")
  def boostName(boostName: String): MappingDefinition           = copy(boostName = boostName.some)
  @deprecated("Elasticsearch no longer accepts the _boost root mapping parameter and it is not sent", "9.5.3")
  def boostNullValue(boostNullValue: Double): MappingDefinition = copy(boostNullValue = boostNullValue.some)

  @deprecated("Elasticsearch no longer accepts the _parent root mapping parameter and it is not sent", "9.5.3")
  def parent(parent: String): MappingDefinition = copy(parent = parent.some)

  def dynamic(dynamic: DynamicMapping): MappingDefinition            = copy(dynamic = dynamic.some)
  def dateDetection(dateDetection: Boolean): MappingDefinition       = copy(dateDetection = dateDetection.some)
  def numericDetection(numericDetection: Boolean): MappingDefinition = copy(numericDetection = numericDetection.some)

  def meta(map: Map[String, Any]): MappingDefinition = copy(meta = map)

  def properties(fields: Iterable[ElasticField]): MappingDefinition = as(fields)
  def properties(fields: ElasticField*): MappingDefinition          = as(fields)

  def as(fields: ElasticField*): MappingDefinition            = as(fields.toSeq)
  def as(iterable: Iterable[ElasticField]): MappingDefinition = copy(properties = properties ++ iterable)

  def dynamicDateFormats(dynamic_date_formats: String*): MappingDefinition =
    copy(dynamicDateFormats = dynamic_date_formats.toSeq)

  def dynamicDateFormats(dynamic_date_formats: Iterable[String]): MappingDefinition =
    copy(dynamicDateFormats = dynamic_date_formats.toSeq)

  def routing(required: Boolean, path: Option[String] = None): MappingDefinition =
    copy(routing = Some(Routing(required, path)))

  def size(size: Boolean): MappingDefinition = copy(size = size.some)

  def rawSource(source: String): MappingDefinition = copy(rawSource = source.some)

  def dynamicTemplates(temps: Iterable[DynamicTemplateRequest]): MappingDefinition = templates(temps)
  def dynamicTemplates(temps: DynamicTemplateRequest*): MappingDefinition          = templates(temps)
  def templates(temps: Iterable[DynamicTemplateRequest]): MappingDefinition        = copy(templates = temps.toSeq)
  def templates(temps: DynamicTemplateRequest*): MappingDefinition                 = copy(templates = temps.toSeq)
  def runtimes(runtimes: Iterable[RuntimeMapping]): MappingDefinition              = copy(runtimes = runtimes.toSeq)
  def runtimes(runtimes: RuntimeMapping*): MappingDefinition                       = copy(runtimes = runtimes)
}
