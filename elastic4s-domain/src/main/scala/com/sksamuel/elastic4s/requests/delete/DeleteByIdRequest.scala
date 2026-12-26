package com.sksamuel.elastic4s.requests.delete

import com.sksamuel.elastic4s.Index
import com.sksamuel.elastic4s.ext.OptionImplicits.*
import com.sksamuel.elastic4s.requests.bulk.BulkCompatibleRequest
import com.sksamuel.elastic4s.requests.common.{RefreshPolicy, VersionType}

import scala.annotation.nowarn

@nowarn("cat=deprecation")
case class DeleteByIdRequest(
    index: Index,
    id: String,
    @deprecated(
      "Elasticsearch removed _parent in 7.0 and bulk action lines no longer write it. Use routing instead.",
      "9.5.3"
    )
    parent: Option[String] = None,
    routing: Option[String] = None,
    refresh: Option[RefreshPolicy] = None,
    waitForActiveShards: Option[String] = None,
    version: Option[Long] = None,
    ifSeqNo: Option[Long] = None,
    ifPrimaryTerm: Option[Long] = None,
    versionType: Option[VersionType] = None
) extends BulkCompatibleRequest {

  def routing(routing: String): DeleteByIdRequest        = copy(routing = routing.some)
  @deprecated(
    "Elasticsearch removed _parent in 7.0 and bulk action lines no longer write it. Use routing instead.",
    "9.5.3"
  )
  def parent(parent: String): DeleteByIdRequest          = copy(parent = parent.some)
  def refresh(_refresh: String): DeleteByIdRequest       = refresh(RefreshPolicy.valueOf(_refresh))
  def refresh(refresh: RefreshPolicy): DeleteByIdRequest = copy(refresh = refresh.some)

  def refreshImmediately: DeleteByIdRequest = refresh(RefreshPolicy.IMMEDIATE)

  def waitForActiveShards(waitForActiveShards: Int): DeleteByIdRequest =
    copy(waitForActiveShards = waitForActiveShards.some.map(_.toString))
  def waitForAllActiveShards(): DeleteByIdRequest                      =
    copy(waitForActiveShards = Some("all"))
  def version(version: Long): DeleteByIdRequest                        = copy(version = version.some)
  def ifSeqNo(ifSeqNo: Long): DeleteByIdRequest                        = copy(ifSeqNo = ifSeqNo.some)
  def ifPrimaryTerm(ifPrimaryTerm: Long): DeleteByIdRequest            = copy(ifPrimaryTerm = ifPrimaryTerm.some)
  def versionType(versionType: String): DeleteByIdRequest              = copy(versionType = VersionType.valueOf(versionType).some)
  def versionType(versionType: VersionType): DeleteByIdRequest         = copy(versionType = versionType.some)
}
