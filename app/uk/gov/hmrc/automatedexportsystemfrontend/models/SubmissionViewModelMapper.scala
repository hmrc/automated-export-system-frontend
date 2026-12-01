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

import play.api.i18n.Messages
import uk.gov.hmrc.automatedexportsystemfrontend.utils.{DateTimeFormats, PaginationBuilder}
import uk.gov.hmrc.automatedexportsystemfrontend.views.submission.lookups.SubmissionLookups
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.submission.routes

object SubmissionViewModelMapper {

  def toViewModel(response: SubmissionSummaryResponseList, page: Option[Int])(implicit messages: Messages): ViewSubmissionsViewModel = {

    val currentPage: Int = page.getOrElse(1)
    val totalPages = PaginationBuilder.totalPages(response.submissions.size)
    val summaries = PaginationBuilder.slice(response.submissions, currentPage).map { submission =>
      SubmissionSummary(
        reference = submission.submissionId.toString,
        mrn = submission.mrn,
        ducr = submission.ducr.getOrElse(""),
        officeOfExit = SubmissionLookups.mapOfficeOfExit(submission.officeOfExitCode),
        submittedDate = submission.updatedAt.format(DateTimeFormats.shortDateFormat),
        submissionStatus = SubmissionLookups.mapStatus(submission.status),
        errors = SubmissionErrorMapper.toMessageKeys(
          submission.metadata
            .map(_.errors)
            .getOrElse(Seq.empty)
        )
      )
    }

    ViewSubmissionsViewModel(
      summaries = summaries,
      pagination = PaginationBuilder.pagination(currentPage, totalPages, page => routes.ViewSubmissionsController.onPageLoad(Some(page)).url)
    )
  }

  private def mapOfficeOfExit(code: String): OfficeOfExit =
    code match {
      case "XI000142" => OfficeOfExit.Belfast
      case "XI005220" => OfficeOfExit.Larne
      case "XI005160" => OfficeOfExit.Warrenpoint
      case _          => throw new IllegalArgumentException(s"Unknown office of exit code: $code")
    }

  private def mapStatus(status: Int): SubmissionStatus =
    status match {
      case 1 => SubmissionStatus("site.status.accepted", "govuk-tag--green")

      case 2 => SubmissionStatus("site.status.amended", "govuk-tag--yellow")

      case 3 => SubmissionStatus("site.status.cancelled", "govuk-tag--red")

      case 4 => SubmissionStatus("site.status.awaitingDecision", "govuk-tag--blue")

      case _ => throw new IllegalArgumentException(s"Unknown submission status: $status")
    }
}
