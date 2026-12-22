package com.sksamuel.elastic4s.requests.nodes

import com.sksamuel.elastic4s.{HttpEntity, ResponseHandler}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers.*

class NodesStatsResponseTest extends AnyFlatSpec {

  private def parse(os: String): OsStats = {
    val json     =
      s"""{
         |  "cluster_name": "docker-cluster",
         |  "nodes": {
         |    "abc": {
         |      "name": "node-1",
         |      "transport_address": "127.0.0.1:9300",
         |      "host": "127.0.0.1",
         |      "ip": "127.0.0.1:9300",
         |      "roles": ["data", "master"],
         |      "indices": { "docs": { "count": 5, "deleted": 0 } },
         |      "os": $os,
         |      "jvm": { "uptime_in_millis": 1000 }
         |    }
         |  }
         |}""".stripMargin
    val response = ResponseHandler.fromEntity[NodesStatsResponse](HttpEntity.StringEntity(json, None))
    response.nodes("abc").os.get
  }

  "NodesStatsResponse" should "parse cpu percent and load average nested under cpu" in {
    val os = parse(
      """{
        |  "timestamp": 1700000000000,
        |  "cpu": { "percent": 12, "load_average": { "1m": 1.5, "5m": 1.25, "15m": 0.75 }, "available_processors": 8 },
        |  "mem": { "total_in_bytes": 100, "adjusted_total_in_bytes": 100, "free_in_bytes": 40, "used_in_bytes": 60, "free_percent": 40, "used_percent": 60 },
        |  "swap": { "total_in_bytes": 10, "free_in_bytes": 10, "used_in_bytes": 0 }
        |}""".stripMargin
    )
    os.cpuPercent shouldBe 12
    os.cpu.percent shouldBe 12
    os.cpu.loadAverage shouldBe Some(LoadAverage(Some(1.5), Some(1.25), Some(0.75)))
    os.loadAverage shouldBe Some(1.5)
    os.mem.usedPercent shouldBe 60
    os.swap.totalInBytes shouldBe 10
  }

  it should "parse an os section without load average" in {
    val os = parse(
      """{
        |  "cpu": { "percent": 3, "available_processors": 4 },
        |  "mem": { "total_in_bytes": 100, "free_in_bytes": 40, "used_in_bytes": 60, "free_percent": 40, "used_percent": 60 },
        |  "swap": { "total_in_bytes": 0, "free_in_bytes": 0, "used_in_bytes": 0 }
        |}""".stripMargin
    )
    os.cpuPercent shouldBe 3
    os.cpu.loadAverage shouldBe None
    os.loadAverage shouldBe None
  }
}
