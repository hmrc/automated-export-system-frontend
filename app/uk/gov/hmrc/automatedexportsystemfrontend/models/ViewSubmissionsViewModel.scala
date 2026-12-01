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
import play.api.libs.json.{Format, Json}
import play.twirl.api.{Html, HtmlFormat}
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.submission.routes
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.HtmlContent
import uk.gov.hmrc.govukfrontend.views.viewmodels.pagination.Pagination
import uk.gov.hmrc.govukfrontend.views.viewmodels.table.{HeadCell, Table, TableRow}

case class ViewSubmissionsViewModel(summaries: Seq[SubmissionSummary], pagination: Option[Pagination]) {
  def table(implicit messages: Messages): Table =
    Table(
      head = Some(
        Seq(
          HeadCell(content = Text(messages("viewSubmissions.mrn"))),
          HeadCell(content = Text(messages("viewSubmissions.ducr"))),
          HeadCell(content = Text(messages("viewSubmissions.officeOfExit"))),
          HeadCell(content = Text(messages("site.submitted"))),
          HeadCell(content = Text(messages("site.status")))
        )
      ),
      rows = summaries.map { summary =>
        Seq(
          TableRow(content = HtmlContent(mrnLink(summary))),
          TableRow(content = Text(summary.ducr)),
          TableRow(content = Text(messages(s"officeOfExit.${summary.officeOfExit}"))),
          TableRow(content = Text(summary.submittedDate)),
          TableRow(content = HtmlContent(statusTag(summary)))
        )
      },
      caption = Some(messages("viewSubmissions.heading")),
      captionClasses = "govuk-visually-hidden",
      firstCellIsHeader = true
    )

  private def mrnLink(summary: SubmissionSummary): Html = {
    val url = routes.ViewSubmissionController.onPageLoad(summary.reference).url
    Html(s"""<a class="govuk-link" href="$url">${HtmlFormat.escape(summary.mrn)}</a>""")
  }

  private def statusTag(summary: SubmissionSummary)(implicit messages: Messages): Html =
    Html(s"""<strong class ="govuk-tag ${summary.submissionStatus.cssClass}">${HtmlFormat.escape(messages(summary.submissionStatus.key))}</strong>""")
}

case class SubmissionSummary(
  reference: String,
  mrn: String,
  ducr: String,
  officeOfExit: OfficeOfExit,
  submittedDate: String,
  submissionStatus: SubmissionStatus,
  errors: Seq[SubmissionErrorMessage] = Seq.empty
)

case class SubmissionStatus(key: String, cssClass: String)

object ViewSubmissionsViewModel {
  implicit val format: Format[ViewSubmissionsViewModel] = Json.format[ViewSubmissionsViewModel]
}

object SubmissionSummary {
  implicit val format: Format[SubmissionSummary] = Json.format[SubmissionSummary]
}

object SubmissionStatus {
  implicit val format: Format[SubmissionStatus] = Json.format[SubmissionStatus]
}

case class SingleSubmissionViewModel(submissionId: String, mrn: String)

object SingleSubmissionViewModel {
  def from(submission: SingleSubmissionResponse): SingleSubmissionViewModel =
    SingleSubmissionViewModel(submissionId = submission.submissionId, mrn = submission.exportOperation.mrn)

  implicit val format: Format[SingleSubmissionViewModel] = Json.format[SingleSubmissionViewModel]
}
