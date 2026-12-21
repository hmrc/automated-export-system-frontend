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

import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.should.Matchers
import play.api.i18n.Messages
import play.api.test.Helpers
import uk.gov.hmrc.automatedexportsystemfrontend.models.{CheckMode, UserAnswers}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.EoriConfirmationYesNoPage
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.checkAnswers.Create.EoriConfirmationYesNoSummary
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.govuk.all.{
  stringToKey,
  stringToText,
  ActionItemViewModel,
  FluentActionItem,
  SummaryListRowViewModel,
  ValueViewModel
}

class EoriConfirmationYesNoSummarySpec extends AnyFreeSpec with Matchers {

  private implicit val messages: Messages = Helpers.stubMessages()

  "row" - {
    "when Yes is selected, return the summary row" in {
      val userAnswers = UserAnswers("id")
        .set(EoriConfirmationYesNoPage, true)
        .get

      EoriConfirmationYesNoSummary.row(userAnswers) shouldBe Some(
        SummaryListRowViewModel(
          key = "eoriConfirmationYesNo.checkYourAnswersLabel",
          value = ValueViewModel("site.yes"),
          actions = Seq(
            ActionItemViewModel(
              "site.change",
              uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.EoriConfirmationYesNoController.onPageLoad(CheckMode).url
            )
              .withVisuallyHiddenText("eoriConfirmationYesNo.change.hidden")
          )
        )
      )
    }

    "when No is selected, return the summary row" in {
      val userAnswers = UserAnswers("id")
        .set(EoriConfirmationYesNoPage, false)
        .get

      EoriConfirmationYesNoSummary.row(userAnswers) shouldBe Some(
        SummaryListRowViewModel(
          key = "eoriConfirmationYesNo.checkYourAnswersLabel",
          value = ValueViewModel("site.no"),
          actions = Seq(
            ActionItemViewModel(
              "site.change",
              uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.EoriConfirmationYesNoController.onPageLoad(CheckMode).url
            )
              .withVisuallyHiddenText("eoriConfirmationYesNo.change.hidden")
          )
        )
      )
    }

    "when answer unavailable, return empty" in {
      val userAnswers = UserAnswers("id")
      EoriConfirmationYesNoSummary.row(userAnswers) shouldBe None
    }
  }
}
