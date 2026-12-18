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

import play.api.i18n.Messages
import play.api.test.Helpers
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.models.{CheckMode, NormalMode, UserAnswers, WhatHasChangedDetails}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.DiscrepancyGoodsPage
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.checkAnswers.Create.DiscrepancyGoodsSummary
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.govuk.all.*
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.HtmlContent

class DiscrepancyGoodsSummarySpec extends SpecBase {

  private implicit val messages: Messages = Helpers.stubMessages()

  "rows" - {
    "when answered, return all summary rows in NormalMode" in {
      val whatHasChangedDetails = WhatHasChangedDetails(Some(1), Some("2GB647298735290-S569"), "20", "10")
      val userAnswers = UserAnswers("id")
        .set(DiscrepancyGoodsPage(1), whatHasChangedDetails)
        .get

      DiscrepancyGoodsSummary.rows(1, userAnswers, NormalMode) shouldBe Some(
        Seq(
          SummaryListRowViewModel(
            key = "discrepancyGoods.goodsItemNumber.checkYourAnswersLabel",
            value = ValueViewModel(HtmlContent("1")),
            actions = Seq(
              ActionItemViewModel(
                "site.change",
                uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsController.onPageLoad(1, NormalMode).url
              )
                .withVisuallyHiddenText("discrepancyGoods.goodsItemNumber.change.hidden")
            )
          ),
          SummaryListRowViewModel(
            key = "discrepancyGoods.ducr.checkYourAnswersLabel",
            value = ValueViewModel(HtmlContent("2GB647298735290-S569")),
            actions = Seq(
              ActionItemViewModel(
                "site.change",
                uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsController.onPageLoad(1, NormalMode).url
              )
                .withVisuallyHiddenText("discrepancyGoods.ducr.change.hidden")
            )
          ),
          SummaryListRowViewModel(
            key = "discrepancyGoods.newGrossMass.checkYourAnswersLabel",
            value = ValueViewModel(HtmlContent("20")),
            actions = Seq(
              ActionItemViewModel(
                "site.change",
                uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsController.onPageLoad(1, NormalMode).url
              )
                .withVisuallyHiddenText("discrepancyGoods.newGrossMass.change.hidden")
            )
          ),
          SummaryListRowViewModel(
            key = "discrepancyGoods.newNetMass.checkYourAnswersLabel",
            value = ValueViewModel(HtmlContent("10")),
            actions = Seq(
              ActionItemViewModel(
                "site.change",
                uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsController.onPageLoad(1, NormalMode).url
              )
                .withVisuallyHiddenText("discrepancyGoods.newNetMass.change.hidden")
            )
          )
        )
      )
    }

    "when answered, return summary rows excluding optional values" in {
      val whatHasChangedDetails = WhatHasChangedDetails(None, None, "20", "10")
      val userAnswers = UserAnswers("id")
        .set(DiscrepancyGoodsPage(1), whatHasChangedDetails)
        .get

      DiscrepancyGoodsSummary.rows(1, userAnswers, CheckMode) shouldBe Some(
        Seq(
          SummaryListRowViewModel(
            key = "discrepancyGoods.newGrossMass.checkYourAnswersLabel",
            value = ValueViewModel(HtmlContent("20")),
            actions = Seq(
              ActionItemViewModel(
                "site.change",
                uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsController.onPageLoad(1, CheckMode).url
              )
                .withVisuallyHiddenText("discrepancyGoods.newGrossMass.change.hidden")
            )
          ),
          SummaryListRowViewModel(
            key = "discrepancyGoods.newNetMass.checkYourAnswersLabel",
            value = ValueViewModel(HtmlContent("10")),
            actions = Seq(
              ActionItemViewModel(
                "site.change",
                uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsController.onPageLoad(1, CheckMode).url
              )
                .withVisuallyHiddenText("discrepancyGoods.newNetMass.change.hidden")
            )
          )
        )
      )
    }

    "when answer unavailable, return empty" in {
      val userAnswers = UserAnswers("id")
      DiscrepancyGoodsSummary.rows(1, userAnswers, NormalMode) shouldBe None
    }
  }

  "finalCYARows" - {

    def answersWith(n: Int): UserAnswers =
      (1 to n).foldLeft(emptyUserAnswers) { (userAnswers, i) =>
        userAnswers.set(DiscrepancyGoodsPage(i), WhatHasChangedDetails(Some(i), Some(s"2GB1234$i"), "20", "10")).success.value
      }

    "should return no rows when there are no goods items" in {
      DiscrepancyGoodsSummary.finalCYARows(emptyUserAnswers) shouldBe empty
    }

    "should return one row per goods item" in {
      DiscrepancyGoodsSummary.finalCYARows(answersWith(3)).size shouldBe 3
    }

    "should show the goods item number as the value" in {
      val rows = DiscrepancyGoodsSummary.finalCYARows(answersWith(3))
      rows.map(_.value.content) shouldBe Seq(Text("1"), Text("2"), Text("3"))
    }

    "should have one Change action per row" in {
      DiscrepancyGoodsSummary.finalCYARows(answersWith(3)).foreach(_.actions.value.items.size shouldBe 1)
    }

    "should list every goods item individually when there are exactly 10" in {
      DiscrepancyGoodsSummary.finalCYARows(answersWith(10)).size shouldBe 10
    }

    "should collapse to one row when there are more than 10" in {
      DiscrepancyGoodsSummary.finalCYARows(answersWith(11)).size shouldBe 1
    }

    "should link the collapsed row to the goods item list in CheckMode" in {
      val row = DiscrepancyGoodsSummary.finalCYARows(answersWith(11)).head
      row.actions.value.items.head.href shouldBe
        uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.AddAnotherGoodsItemController.onPageLoad(None, CheckMode).url
    }

    "should link the individual row to the goods item in CheckMode" in {
      val row = DiscrepancyGoodsSummary.finalCYARows(answersWith(1)).head
      row.actions.value.items.head.href shouldBe
        uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsController.onPageLoad(1, CheckMode).url
    }

  }
}
