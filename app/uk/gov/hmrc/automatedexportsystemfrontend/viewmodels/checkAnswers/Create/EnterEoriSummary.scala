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

package uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.checkAnswers.Create

import play.api.i18n.Messages
import play.twirl.api.HtmlFormat
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes as createRoute
import uk.gov.hmrc.automatedexportsystemfrontend.models.{CheckMode, UserAnswers}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.{EnterEoriPage, EoriConfirmationYesNoPage}
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.govuk.summarylist.*
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.implicits.*
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow

object EnterEoriSummary {

  def finalCYARow(answers: UserAnswers, requestEori: String)(implicit messages: Messages): Option[SummaryListRow] =
    answers.get(EoriConfirmationYesNoPage).flatMap {
      case true  => Some(summaryRow(requestEori))
      case false => row(answers)
    }

  def row(answers: UserAnswers)(implicit messages: Messages): Option[SummaryListRow] =
    answers.get(EnterEoriPage).map { answer =>
      SummaryListRowViewModel(
        key = "enterEori.checkYourAnswersLabel",
        value = ValueViewModel(HtmlFormat.escape(answer).toString),
        actions = Seq(
          ActionItemViewModel("site.change", createRoute.EnterEoriController.onPageLoad(CheckMode).url)
            .withVisuallyHiddenText(messages("enterEori.change.hidden"))
        )
      )
    }

  def summaryRow(requestEori: String)(implicit messages: Messages): SummaryListRow =
    SummaryListRowViewModel(
      key = "enterEori.checkYourAnswersLabel",
      value = ValueViewModel(HtmlFormat.escape(requestEori).toString),
      actions = Seq(
        ActionItemViewModel("site.change", createRoute.EoriConfirmationYesNoController.onPageLoad(CheckMode).url)
          .withVisuallyHiddenText(messages("enterEori.change.hidden"))
      )
    )
}
