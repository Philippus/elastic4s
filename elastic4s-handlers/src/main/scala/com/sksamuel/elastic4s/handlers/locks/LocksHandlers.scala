package com.sksamuel.elastic4s.handlers.locks

import com.sksamuel.elastic4s.requests.locks.{AcquireGlobalLock, ReleaseGlobalLock}
import com.sksamuel.elastic4s.{ElasticRequest, Handler, HttpEntity, HttpResponse, ResponseHandler}

trait LocksHandlers {

  implicit object AcquireGlobalLockHandler extends Handler[AcquireGlobalLock, Boolean] {

    val endpoint = "/fs/_create/global"

    override def responseHandler: ResponseHandler[Boolean] =
      (response: HttpResponse) => Right(response.statusCode == 201)

    override def build(request: AcquireGlobalLock): ElasticRequest =
      ElasticRequest("PUT", endpoint, HttpEntity("{}", "application/json"))
  }

  implicit object ReleaseGlobalLockHandler extends Handler[ReleaseGlobalLock, Boolean] {

    override def responseHandler: ResponseHandler[Boolean] =
      (response: HttpResponse) => Right(response.statusCode == 200)

    override def build(request: ReleaseGlobalLock): ElasticRequest =
      ElasticRequest("DELETE", "/fs/_doc/global")
  }
}
