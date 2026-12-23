/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.automatedexportsystemfrontend.models

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import java.time.LocalDateTime
import java.util.UUID
import scala.xml.NodeSeq

class SubmissionSummaryResponseParserSpec extends AnyWordSpec with Matchers {

  private val submissionId =
    UUID.fromString("6fb33641-6dc7-4a4f-adef-06238c13a317")

  private def payload(location: NodeSeq): NodeSeq =
    <Submissions>
      <Submission>
        <submissionId>{submissionId.toString}</submissionId>
        <mrn>26GB0000X6524786A9</mrn>
        <ducr>GB123456789012</ducr>
        {location}
        <updatedAt>2026-08-03T00:00:00</updatedAt>
        <status>1</status>
      </Submission>
    </Submissions>

  "SubmissionSummaryResponseParser" should {

    "parse the location code alongside the existing submission fields" in {
      val result = SubmissionSummaryResponseParser
        .parse(payload(<glc>GBAUBELBELGVM</glc>))
        .submissions
        .head

      result.submissionId shouldBe submissionId
      result.mrn shouldBe "26GB0000X6524786A9"
      result.ducr shouldBe Some("GB123456789012")
      result.glc shouldBe Some("GBAUBELBELGVM")
      result.updatedAt shouldBe LocalDateTime.parse("2026-08-03T00:00:00")
      result.status shouldBe 1
    }

    "handle a missing location code" in {
      val result = SubmissionSummaryResponseParser.parse(payload(NodeSeq.Empty))

      result.submissions.head.glc shouldBe None
    }

    "handle a blank location code" in {
      val result = SubmissionSummaryResponseParser.parse(payload(<glc>   </glc>))

      result.submissions.head.glc shouldBe None
    }
  }
}
