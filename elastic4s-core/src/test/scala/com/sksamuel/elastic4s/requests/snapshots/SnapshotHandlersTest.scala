package com.sksamuel.elastic4s.requests.snapshots

import com.sksamuel.elastic4s.handlers.snapshot.SnapshotHandlers
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class SnapshotHandlersTest extends AnyFlatSpec with Matchers with SnapshotHandlers {

  "GetSnapshotHandler" should "send the state filter as a comma separated list" in {
    val request = GetSnapshotsRequest(Seq("snap1"), "repo").state("SUCCESS", "PARTIAL")
    GetSnapshotHandler.build(request).params should contain("state" -> "SUCCESS,PARTIAL")
  }

  it should "not send state by default" in {
    GetSnapshotHandler.build(GetSnapshotsRequest(Seq("snap1"), "repo")).params should not contain key("state")
  }

  "RestoreSnapshotHandler" should "write restore_over_existing in the body" in {
    val request = RestoreSnapshotRequest("snap1", "repo").restoreOverExisting(true)
    RestoreSnapshotHandler.build(request).entity.get.get should include("\"restore_over_existing\":true")
  }

  it should "not write restore_over_existing by default" in {
    RestoreSnapshotHandler.build(RestoreSnapshotRequest("snap1", "repo")).entity.get.get should not include
      "restore_over_existing"
  }
}
