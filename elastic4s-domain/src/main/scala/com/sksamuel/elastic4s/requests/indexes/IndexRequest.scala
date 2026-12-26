package com.sksamuel.elastic4s.requests.indexes

import com.sksamuel.elastic4s.ext.OptionImplicits.*
import com.sksamuel.elastic4s.requests.bulk.BulkCompatibleRequest
import com.sksamuel.elastic4s.requests.common.{RefreshPolicy, VersionType}
import com.sksamuel.elastic4s.{FieldValue, FieldsMapper, Index, Indexable}

import scala.annotation.nowarn
import scala.concurrent.duration.FiniteDuration

@nowarn("cat=deprecation")
case class IndexRequest(
    index: Index,
    id: Option[String] = None,
    createOnly: Option[Boolean] = None,
    refresh: Option[RefreshPolicy] = None,
    @deprecated(
      "Elasticsearch removed _parent in 7.0 and bulk action lines no longer write it. Use routing instead.",
      "9.5.3"
    )
    parent: Option[String] = None,
    pipeline: Option[String] = None,
    routing: Option[String] = None,
    timeout: Option[String] = None,
    version: Option[Long] = None,
    ifSeqNo: Option[Long] = None,
    ifPrimaryTerm: Option[Long] = None,
    versionType: Option[VersionType] = None,
    fields: Seq[FieldValue] = Nil,
    source: Option[String] = None,
    includeSourceOnError: Option[Boolean] = None
) extends BulkCompatibleRequest {
  require(index != null, "index must not be null or empty")

  def doc(json: String): IndexRequest       = source(json)
  def doc[T: Indexable](t: T): IndexRequest = source(t)

  def source(json: String): IndexRequest                              = copy(source = json.some)
  def source[T](t: T)(implicit indexable: Indexable[T]): IndexRequest = copy(source = indexable.json(t).some)

  def id(id: String): IndexRequest     = withId(id)
  def withId(id: String): IndexRequest = copy(id = id.some)

  def pipeline(pipeline: String): IndexRequest = copy(pipeline = pipeline.some)
  @deprecated(
    "Elasticsearch removed _parent in 7.0 and bulk action lines no longer write it. Use routing instead.",
    "9.5.3"
  )
  def parent(parent: String): IndexRequest     = copy(parent = parent.some)

  def refresh(refresh: RefreshPolicy): IndexRequest = copy(refresh = refresh.some)

  def refreshImmediately: IndexRequest = refresh(RefreshPolicy.IMMEDIATE)

  def routing(routing: String): IndexRequest = copy(routing = routing.some)

  def version(version: Long): IndexRequest                = copy(version = version.some)
  def versionType(versionType: VersionType): IndexRequest = copy(versionType = versionType.some)
  def ifSeqNo(ifSeqNo: Long): IndexRequest                = copy(ifSeqNo = ifSeqNo.some)
  def ifPrimaryTerm(ifPrimaryTerm: Long): IndexRequest    = copy(ifPrimaryTerm = ifPrimaryTerm.some)

  def timeout(timeout: String): IndexRequest          = copy(timeout = timeout.some)
  def timeout(duration: FiniteDuration): IndexRequest = copy(timeout = s"${duration.toSeconds}s".some)

  // if set to true then trying to update a document will fail
  def createOnly(createOnly: Boolean): IndexRequest = copy(createOnly = createOnly.some)

  def includeSourceOnError(includeSourceOnError: Boolean): IndexRequest =
    copy(includeSourceOnError = includeSourceOnError.some)

  def fields(_fields: (String, Any)*): IndexRequest          = fields(_fields.toMap)
  def fields(_fields: Iterable[(String, Any)]): IndexRequest = fields(_fields.toMap)
  def fields(fields: Map[String, Any]): IndexRequest         = copy(fields = FieldsMapper.mapFields(fields))
  def fieldValues(fields: FieldValue*): IndexRequest         = copy(fields = fields)
}
