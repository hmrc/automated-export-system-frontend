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
import play.api.i18n.Messages
import play.api.test.Helpers
import uk.gov.hmrc.automatedexportsystemfrontend.models.OfficeOfExit
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.submission.routes

import java.time.LocalDateTime
import java.util.UUID

class SubmissionViewModelMapperSpec extends AnyWordSpec with Matchers {

  private implicit val messages: Messages = Helpers.stubMessages()

  private def response(n: Int): SubmissionSummaryResponseList =
    SubmissionSummaryResponseList(
      (1 to n).map(i =>
        SubmissionSummaryResponse(
          submissionId = UUID.randomUUID(),
          ducr = Some(s"GB1234567890$i"),
          mrn = s"26GB0000X12345A$i",
          officeOfExitCode = "XI000142",
          updatedAt = LocalDateTime.parse("2026-08-03T00:00:00"),
          status = 1
        )
      )
    )

  private def pageHref(page: Int): String =
    routes.ViewSubmissionsController.onPageLoad(Some(page)).url
  "SubmissionViewModelMapper" should {

    "map a submission correctly" in {

      val submissionId =
        UUID.fromString("6fb33641-6dc7-4a4f-adef-06238c13a317")

      val response = SubmissionSummaryResponseList(
        Seq(
          SubmissionSummaryResponse(
            submissionId = submissionId,
            mrn = "26GB0000X6524786A9",
            ducr = Some("GB123456789012"),
            officeOfExitCode = "XI000142",
            updatedAt = LocalDateTime.parse("2026-08-03T00:00:00"),
            status = 1
          )
        )
      )

      val result = SubmissionViewModelMapper.toViewModel(response, None)

      result.summaries should have size 1

      val summary = result.summaries.head

      summary.reference shouldBe submissionId.toString
      summary.mrn shouldBe "26GB0000X6524786A9"
      summary.ducr shouldBe "GB123456789012"
      summary.officeOfExit shouldBe OfficeOfExit.Belfast
      summary.submittedDate should not be empty
      summary.submissionStatus shouldBe SubmissionStatus("site.status.accepted", "govuk-tag--green")
    }

    "map all supported office of exit codes correctly" in {

      val submissions = SubmissionSummaryResponseList(
        Seq(
          SubmissionSummaryResponse(UUID.randomUUID(), "26GB0000X6524786A9", None, "XI000142", LocalDateTime.of(2026, 8, 17, 10, 30), 1),
          SubmissionSummaryResponse(UUID.randomUUID(), "26GB0000X6524786A9", None, "XI005220", LocalDateTime.of(2026, 8, 17, 10, 30), 1),
          SubmissionSummaryResponse(UUID.randomUUID(), "26GB0000X6524786A9", None, "XI005160", LocalDateTime.of(2026, 8, 17, 10, 30), 1)
        )
      )

      val result = SubmissionViewModelMapper.toViewModel(submissions, None)

      result.summaries.map(_.officeOfExit) shouldBe Seq(OfficeOfExit.Belfast, OfficeOfExit.Larne, OfficeOfExit.Warrenpoint)
    }

    "map all supported submission statuses correctly" in {

      val submissions = SubmissionSummaryResponseList(
        Seq(
          SubmissionSummaryResponse(UUID.randomUUID(), "A1B2C3D4E5F6G7H8I9J0", None, "XI000142", LocalDateTime.of(2026, 8, 17, 10, 30), 0),
          SubmissionSummaryResponse(UUID.randomUUID(), "A1B2C3D4E5F6G7H8I9J0", None, "XI000142", LocalDateTime.of(2026, 8, 17, 10, 30), 1),
          SubmissionSummaryResponse(UUID.randomUUID(), "A1B2C3D4E5F6G7H8I9J0", None, "XI000142", LocalDateTime.of(2026, 8, 17, 10, 30), 2),
          SubmissionSummaryResponse(UUID.randomUUID(), "A1B2C3D4E5F6G7H8I9J0", None, "XI000142", LocalDateTime.of(2026, 8, 17, 10, 30), 3),
          SubmissionSummaryResponse(UUID.randomUUID(), "A1B2C3D4E5F6G7H8I9J0", None, "XI000142", LocalDateTime.of(2026, 8, 17, 10, 30), 4)
        )
      )

      val result = SubmissionViewModelMapper.toViewModel(submissions, None)

      result.summaries.map(_.submissionStatus) shouldBe Seq(
        SubmissionStatus("site.status.awaitingDecision", "govuk-tag--blue"),
        SubmissionStatus("site.status.accepted", "govuk-tag--green"),
        SubmissionStatus("site.status.amended", "govuk-tag--yellow"),
        SubmissionStatus("site.status.cancelled", "govuk-tag--red"),
        SubmissionStatus("site.status.rejected", "govuk-tag--red")
      )
    }

    "should return the first 25 submissions on page 1" in {
      val viewModel = SubmissionViewModelMapper.toViewModel(response(30), Some(1))
      viewModel.summaries.size shouldBe 25
      viewModel.summaries.last.mrn shouldBe "26GB0000X12345A25"
    }

    "should default to page 1 when no page is given" in {
      val viewModel = SubmissionViewModelMapper.toViewModel(response(30), None)
      viewModel.summaries.size shouldBe 25
      viewModel.summaries.head.mrn shouldBe "26GB0000X12345A1"
    }

    "should return remaining submissions on last page" in {
      val viewModel = SubmissionViewModelMapper.toViewModel(response(30), Some(2))
      viewModel.summaries.size shouldBe 5
      viewModel.summaries.head.mrn shouldBe "26GB0000X12345A26"
      viewModel.summaries.last.mrn shouldBe "26GB0000X12345A30"
    }

    "should return no summaries for a page past the end" in {
      SubmissionViewModelMapper.toViewModel(response(30), Some(99)).summaries shouldBe empty
    }

    "should not paginate when everything fits on one page" in {
      SubmissionViewModelMapper.toViewModel(response(25), Some(1)).pagination shouldBe None
      SubmissionViewModelMapper.toViewModel(response(1), None).pagination shouldBe None
    }

    "should paginate when there are 26 submissions" in {
      SubmissionViewModelMapper.toViewModel(response(26), Some(1)).pagination.get.items.get.size // .value.size shouldBe 2
    }

    "should link Previous and Next to the adjacent pages" in {
      val pagination = SubmissionViewModelMapper.toViewModel(response(75), Some(2)).pagination.get
      pagination.previous.get.href shouldBe pageHref(1)
      pagination.next.get.href shouldBe pageHref(3)
    }
  }
}
