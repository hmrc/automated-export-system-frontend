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
import uk.gov.hmrc.automatedexportsystemfrontend.models.{CheckMode, GoodsDetails, GoodsItemEntry, GoodsMeasure, NormalMode, UserAnswers}
import uk.gov.hmrc.automatedexportsystemfrontend.queries.DiscrepancyGoods
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.checkAnswers.Create.DiscrepancyGoodsSummary
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.govuk.all.*
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.Text

class DiscrepancyGoodsSummarySpec extends SpecBase {

  private implicit val messages: Messages = Helpers.stubMessages()

  "rows" - {
    "when answered, return all summary rows in NormalMode" in {
      val userAnswers = UserAnswers("id")
        .set(DiscrepancyGoods, List(GoodsItemEntry(GoodsDetails(1, Some("5GB0000000-1")), GoodsMeasure("20", "10"))))
        .get

      DiscrepancyGoodsSummary.rows(1, userAnswers, NormalMode) shouldBe Seq(
        SummaryListRowViewModel(
          key = "discrepancyGoods.goodsItemNumber.checkYourAnswersLabel",
          value = ValueViewModel(Text("1")),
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
          value = ValueViewModel(Text("5GB0000000-1")),
          actions = Seq(
            ActionItemViewModel(
              "site.change",
              uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsController.onPageLoad(1, NormalMode).url
            )
              .withVisuallyHiddenText("discrepancyGoods.ducr.change.hidden")
          )
        ),
        SummaryListRowViewModel(
          key = "discrepancyGoods.grossMass.checkYourAnswersLabel",
          value = ValueViewModel(Text("20")),
          actions = Seq(
            ActionItemViewModel(
              "site.change",
              uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsMeasureController.onPageLoad(1, NormalMode).url
            )
              .withVisuallyHiddenText("discrepancyGoods.grossMass.change.hidden")
          )
        ),
        SummaryListRowViewModel(
          key = "discrepancyGoods.netMass.checkYourAnswersLabel",
          value = ValueViewModel(Text("10")),
          actions = Seq(
            ActionItemViewModel(
              "site.change",
              uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsMeasureController.onPageLoad(1, NormalMode).url
            )
              .withVisuallyHiddenText("discrepancyGoods.netMass.change.hidden")
          )
        )
      )

    }

    "when answered, return summary rows excluding optional values" in {
      val userAnswers = UserAnswers("id")
        .set(DiscrepancyGoods, List(GoodsItemEntry(GoodsDetails(1, None), GoodsMeasure("20", "10"))))
        .get

      DiscrepancyGoodsSummary.rows(1, userAnswers, CheckMode) shouldBe Seq(
        SummaryListRowViewModel(
          key = "discrepancyGoods.goodsItemNumber.checkYourAnswersLabel",
          value = ValueViewModel(Text("1")),
          actions = Seq(
            ActionItemViewModel(
              "site.change",
              uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsController.onPageLoad(1, CheckMode).url
            )
              .withVisuallyHiddenText("discrepancyGoods.goodsItemNumber.change.hidden")
          )
        ),
        SummaryListRowViewModel(
          key = "discrepancyGoods.grossMass.checkYourAnswersLabel",
          value = ValueViewModel(Text("20")),
          actions = Seq(
            ActionItemViewModel(
              "site.change",
              uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsMeasureController.onPageLoad(1, CheckMode).url
            )
              .withVisuallyHiddenText("discrepancyGoods.grossMass.change.hidden")
          )
        ),
        SummaryListRowViewModel(
          key = "discrepancyGoods.netMass.checkYourAnswersLabel",
          value = ValueViewModel(Text("10")),
          actions = Seq(
            ActionItemViewModel(
              "site.change",
              uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.DiscrepancyGoodsMeasureController.onPageLoad(1, CheckMode).url
            )
              .withVisuallyHiddenText("discrepancyGoods.netMass.change.hidden")
          )
        )
      )
    }
  }

  "finalCYARows" - {

    def goodsItemsList(n: Int) = (1 to n).map { number =>
      GoodsItemEntry(GoodsDetails(number, Some(s"5GB0000000-$number")), GoodsMeasure(number.toString, number.toString))
    }.toList

    def answersWith(n: Int): UserAnswers = emptyUserAnswers
      .set(DiscrepancyGoods, goodsItemsList(n))
      .success
      .value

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
