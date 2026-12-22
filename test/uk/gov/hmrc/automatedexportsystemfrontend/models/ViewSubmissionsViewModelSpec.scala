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
import play.api.test.Helpers
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.HtmlContent
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.submission.routes
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.Text

class ViewSubmissionsViewModelSpec extends SpecBase {

  private implicit val messages: Messages = Helpers.stubMessages()

  private def summary(i: Int, mrn: String = "26GB0000X123"): SubmissionSummary =
    SubmissionSummary(
      reference = s"ref-$i",
      mrn = mrn,
      ducr = s"DUCR$i",
      locationOfGoods = s"GLC$i",
      submittedDate = "1 Jan 2026",
      submissionStatus = SubmissionStatus("site.status.accepted", "govuk-tag--green")
    )

  "ViewSubmissionsViewModel.table" - {

    "should have five headings in prototype order" in {
      val headings = ViewSubmissionsViewModel(Seq(summary(1)), None).table.head.value

      headings.map(_.content) shouldBe Seq(
        Text(messages("viewSubmissions.mrn")),
        Text(messages("viewSubmissions.ducr")),
        Text(messages("viewSubmissions.locationOfGoods")),
        Text(messages("site.submitted")),
        Text(messages("site.status"))
      )
    }

    "should have one row per summary with five cells" in {
      val rows = ViewSubmissionsViewModel(Seq(summary(1), summary(2)), None).table.rows
      rows.size shouldBe 2
      rows.foreach(_.size shouldBe 5)
    }

    "should display the location of goods in the third column" in {
      val rows = ViewSubmissionsViewModel(Seq(summary(1), summary(2)), None).table.rows
      rows.head(2).content shouldBe Text("GLC1")
      rows(1)(2).content shouldBe Text("GLC2")
    }

    "should link the MRN to the submission" in {
      val cell = ViewSubmissionsViewModel(Seq(summary(1)), None).table.rows.head.head
      val html =
        cell.content.asInstanceOf[HtmlContent].value.body
      html should include(routes.ViewSubmissionController.onPageLoad("ref-1").url)
      html should include("26GB0000X123")
    }

    "should show the status tag with its css class" in {
      val cell = ViewSubmissionsViewModel(Seq(summary(1)), None).table.rows.head.last
      cell.content.asInstanceOf[HtmlContent].value.body should include("govuk-tag--green")
    }

    "should have no rows for no summaries" in {
      ViewSubmissionsViewModel(Seq.empty, None).table.rows shouldBe empty
    }
  }
}
