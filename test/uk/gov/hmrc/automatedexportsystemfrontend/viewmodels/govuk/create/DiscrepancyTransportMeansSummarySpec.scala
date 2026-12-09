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

package uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.govuk.create

import generators.Generators
import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.should.Matchers
import play.api.i18n.Messages
import play.api.test.Helpers
import uk.gov.hmrc.automatedexportsystemfrontend.models.{CheckMode, TransportAcrossBorderDetails, UserAnswers}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.DiscrepancyTransportMeansPage
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.checkAnswers.Create.DiscrepancyTransportMeansSummary
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.govuk.all.*
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.HtmlContent

class DiscrepancyTransportMeansSummarySpec extends AnyFreeSpec with Matchers with Generators {

  private implicit val messages: Messages = Helpers.stubMessages()

  "rows" - {
    "when answered, return the summary rows" in {
      val transportAcrossBorderDetails = TransportAcrossBorderDetails(Some("10"), Some("transportIdNumber"), Some("countryOfRegistration"))
      val userAnswers = UserAnswers("id")
        .set(DiscrepancyTransportMeansPage, transportAcrossBorderDetails)
        .get

      DiscrepancyTransportMeansSummary.rows(userAnswers, Some("IMO Ship Identification Number"), None) shouldBe Some(
        Seq(
          SummaryListRowViewModel(
            key = "discrepancyTransportMeans.transportType.checkYourAnswersLabel",
            value = ValueViewModel(HtmlContent("IMO Ship Identification Number")),
            actions = Seq(
              ActionItemViewModel(
                "site.change",
                uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyTransportMeansController.onPageLoad(CheckMode).url
              )
                .withVisuallyHiddenText("discrepancyTransportMeans.transportType.change.hidden")
            )
          ),
          SummaryListRowViewModel(
            key = "discrepancyTransportMeans.transportIdNumber.checkYourAnswersLabel",
            value = ValueViewModel(HtmlContent("transportIdNumber")),
            actions = Seq(
              ActionItemViewModel(
                "site.change",
                uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyTransportMeansController.onPageLoad(CheckMode).url
              )
                .withVisuallyHiddenText("discrepancyTransportMeans.transportIdNumber.change.hidden")
            )
          ),
          SummaryListRowViewModel(
            key = "discrepancyTransportMeans.countryOfRegistration.checkYourAnswersLabel",
            value = ValueViewModel(HtmlContent("countryOfRegistration")),
            actions = Seq(
              ActionItemViewModel(
                "site.change",
                uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyTransportMeansController.onPageLoad(CheckMode).url
              )
                .withVisuallyHiddenText("discrepancyTransportMeans.countryOfRegistration.change.hidden")
            )
          )
        )
      )
    }

    "when answer unavailable, return empty" in {
      val userAnswers = UserAnswers("id")
      DiscrepancyTransportMeansSummary.rows(userAnswers, None, None) shouldBe None
    }

    "when all fields are blank, return no summary rows" in {
      val userAnswers = UserAnswers("id")
        .set(DiscrepancyTransportMeansPage, TransportAcrossBorderDetails(None, None, None))
        .get

      DiscrepancyTransportMeansSummary.rows(userAnswers, None, None) shouldBe Some(Seq.empty)
    }

    "when only one field is entered, return only its summary row" in {
      val userAnswers = UserAnswers("id")
        .set(DiscrepancyTransportMeansPage, TransportAcrossBorderDetails(None, None, Some("GB")))
        .get

      val rows =
        DiscrepancyTransportMeansSummary.rows(userAnswers, None, None).get

      rows.size shouldBe 1
      rows.head.value.content shouldBe HtmlContent("GB")
    }

    "when the description is unavailable, display the saved code" in {
      val userAnswers = UserAnswers("id")
        .set(DiscrepancyTransportMeansPage, TransportAcrossBorderDetails(Some("99"), None, None))
        .get

      val rows =
        DiscrepancyTransportMeansSummary.rows(userAnswers, None, None).get

      rows should have size 1
      rows.head.value.content shouldBe HtmlContent("99")
    }
  }
}
