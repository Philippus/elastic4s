package com.sksamuel.elastic4s.requests.mappings

import scala.annotation.nowarn

@nowarn("cat=deprecation")
case class Routing(
    required: Boolean,
    @deprecated(
      "Elasticsearch no longer accepts the path parameter of the _routing mapping and it is not sent",
      "9.5.3"
    )
    path: Option[String]
)
