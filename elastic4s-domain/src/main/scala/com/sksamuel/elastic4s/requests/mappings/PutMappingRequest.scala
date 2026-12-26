package com.sksamuel.elastic4s.requests.mappings

import com.sksamuel.elastic4s.Indexes
import com.sksamuel.elastic4s.ext.OptionImplicits.*
import com.sksamuel.elastic4s.fields.ElasticField
import com.sksamuel.elastic4s.requests.mappings.dynamictemplate.{DynamicMapping, DynamicTemplateRequest}
import com.sksamuel.elastic4s.requests.searches.RuntimeMapping

import scala.annotation.nowarn

@nowarn("cat=deprecation")
case class PutMappingRequest(
    indexes: Indexes,
    properties: Seq[ElasticField] = Nil,
    @deprecated(
      "Elasticsearch no longer accepts the update_all_types parameter (removed in 7.0); this value is ignored and not sent.",
      "9.5.3"
    )
    updateAllTypes: Option[Boolean] = None,
    ignoreUnavailable: Option[Boolean] = None,
    allowNoIndices: Option[Boolean] = None,
    expandWildcards: Option[Boolean] = None,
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
    @deprecated(
      "Elasticsearch no longer accepts the include_type_name parameter (removed in 8.0); this value is ignored and not sent.",
      "9.5.3"
    )
    includeTypeName: Option[Boolean] = None,
    runtimes: Seq[RuntimeMapping] = Nil
) extends MappingDefinitionLike {

  @deprecated("Elasticsearch no longer accepts the _all root mapping parameter and it is not sent", "9.5.3")
  def all(all: Boolean): PutMappingRequest       = copy(all = all.some)
  def source(source: Boolean): PutMappingRequest = copy(source = source.some)

  // the raw source should include properties but not the type
  def rawSource(rawSource: String): PutMappingRequest = copy(rawSource = rawSource.some)

  def sourceExcludes(sourceExcludes: String*): PutMappingRequest          = copy(sourceExcludes = sourceExcludes)
  def sourceExcludes(sourceExcludes: Iterable[String]): PutMappingRequest =
    copy(sourceExcludes = sourceExcludes.toSeq)

  @deprecated("Elasticsearch no longer accepts the _analyzer root mapping parameter and it is not sent", "9.5.3")
  def analyzer(analyzer: String): PutMappingRequest = copy(analyzer = analyzer.some)

  @deprecated("Elasticsearch no longer accepts the _boost root mapping parameter and it is not sent", "9.5.3")
  def boostName(boostName: String): PutMappingRequest = copy(boostName = boostName.some)

  @deprecated("Elasticsearch no longer accepts the _boost root mapping parameter and it is not sent", "9.5.3")
  def boostNullValue(boostNullValue: Double): PutMappingRequest      = copy(boostNullValue = boostNullValue.some)
  @deprecated("Elasticsearch no longer accepts the _parent root mapping parameter and it is not sent", "9.5.3")
  def parent(parent: String): PutMappingRequest                      = copy(parent = parent.some)
  def dynamic(dynamic: DynamicMapping): PutMappingRequest            = copy(dynamic = dynamic.some)
  def meta(map: Map[String, Any]): PutMappingRequest                 = copy(meta = map)
  def dateDetection(dateDetection: Boolean): PutMappingRequest       = copy(dateDetection = dateDetection.some)
  def numericDetection(numericDetection: Boolean): PutMappingRequest = copy(numericDetection = numericDetection.some)

  def properties(fields: Iterable[ElasticField]): PutMappingRequest = as(fields)
  def properties(fields: ElasticField*): PutMappingRequest          = as(fields*)

  def as(fields: ElasticField*): PutMappingRequest            = as(fields.toSeq)
  def as(iterable: Iterable[ElasticField]): PutMappingRequest = copy(properties = properties ++ iterable)

  def dynamicDateFormats(dynamic_date_formats: String*): PutMappingRequest =
    copy(dynamicDateFormats = dynamic_date_formats.toSeq)

  def dynamicDateFormats(dynamic_date_formats: Iterable[String]): PutMappingRequest =
    copy(dynamicDateFormats = dynamic_date_formats.toSeq)

  def routing(required: Boolean, path: Option[String] = None): PutMappingRequest =
    copy(routing = Some(Routing(required, path)))

  def size(size: Boolean): PutMappingRequest = copy(size = size.some)

  def dynamicTemplates(temps: Iterable[DynamicTemplateRequest]): PutMappingRequest = templates(temps)
  def dynamicTemplates(temps: DynamicTemplateRequest*): PutMappingRequest          = templates(temps)
  def templates(temps: Iterable[DynamicTemplateRequest]): PutMappingRequest        = copy(templates = temps.toSeq)
  def templates(temps: DynamicTemplateRequest*): PutMappingRequest                 = copy(templates = temps.toSeq)

  @deprecated(
    "Elasticsearch no longer accepts the include_type_name parameter (removed in 8.0); this value is ignored and not sent.",
    "9.5.3"
  )
  def includeTypeName(includeTypeName: Boolean): PutMappingRequest         = copy(includeTypeName = includeTypeName.some)
  @deprecated(
    "Elasticsearch no longer accepts the include_type_name parameter (removed in 8.0); this value is ignored and not sent.",
    "9.5.3"
  )
  def includeTypeName(includeTypeName: Option[Boolean]): PutMappingRequest = copy(includeTypeName = includeTypeName)

  def runtimes(runtimes: Iterable[RuntimeMapping]): PutMappingRequest = copy(runtimes = runtimes.toSeq)
  def runtimes(runtimes: RuntimeMapping*): PutMappingRequest          = copy(runtimes = runtimes)
}
