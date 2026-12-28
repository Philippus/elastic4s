package com.sksamuel.elastic4s.requests.cluster

import com.sksamuel.elastic4s.ElasticDsl.*
import com.sksamuel.elastic4s.HttpEntity.StringEntity
import com.sksamuel.elastic4s.HttpResponse
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class RemoteClusterInfoHandlerTest extends AnyWordSpec with Matchers {

  private def parse(json: String) =
    RemoteClusterInfoHandler.responseHandler.handle(HttpResponse(200, Some(StringEntity(json, None)), Map.empty))

  "RemoteClusterInfoHandler" should {
    "parse sniff mode info" in {
      val json =
        """{"cluster_one":{"connected":true,"mode":"sniff","seeds":["127.0.0.1:9300"],"num_nodes_connected":2,"max_connections_per_cluster":3,"initial_connect_timeout":"30s","skip_unavailable":false}}"""

      val info = parse(json).toOption.get("cluster_one")
      info.connected shouldBe true
      info.mode shouldBe Some("sniff")
      info.seeds shouldBe Some(Seq("127.0.0.1:9300"))
      info.numNodesConnected shouldBe Some(2)
      info.maxConnectionsPerCluster shouldBe Some(3)
      info.initialConnectTimeout shouldBe "30s"
      info.skipUnavailable shouldBe false
      info.proxyAddress shouldBe None
    }
    "parse proxy mode info" in {
      val json =
        """{"cluster_two":{"connected":true,"mode":"proxy","proxy_address":"127.0.0.1:9400","server_name":"remote.example.com","num_proxy_sockets_connected":18,"max_proxy_socket_connections":18,"initial_connect_timeout":"30s","skip_unavailable":true,"cluster_credentials":"::es_redacted::"}}"""

      val info = parse(json).toOption.get("cluster_two")
      info.connected shouldBe true
      info.mode shouldBe Some("proxy")
      info.proxyAddress shouldBe Some("127.0.0.1:9400")
      info.serverName shouldBe Some("remote.example.com")
      info.numProxySocketsConnected shouldBe Some(18)
      info.maxProxySocketConnections shouldBe Some(18)
      info.skipUnavailable shouldBe true
      info.seeds shouldBe None
      info.numNodesConnected shouldBe None
    }
  }
}
