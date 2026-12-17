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
import uk.gov.hmrc.automatedexportsystemfrontend.forms.Constants.maxRowsInFinalCYA
import uk.gov.hmrc.automatedexportsystemfrontend.models.{CheckMode, Mode, UserAnswers, WhatHasChangedDetails}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.DiscrepancyGoodsPage
import uk.gov.hmrc.automatedexportsystemfrontend.queries.DiscrepancyGoods
import uk.gov.hmrc.automatedexportsystemfrontend.forms.Constants.maxRowsInFinalCYA
import uk.gov.hmrc.automatedexportsystemfrontend.models.{CheckMode, Mode, UserAnswers}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.{DiscrepancyGoodsMeasurePage, DiscrepancyGoodsPage}
import uk.gov.hmrc.automatedexportsystemfrontend.queries.DiscrepancyGoods
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.govuk.summarylist.*
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.implicits.*
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.{HtmlContent, Text}
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow

object DiscrepancyGoodsSummary {

  def rows(goodsItemIndex: Int, answers: UserAnswers, mode: Mode)(implicit messages: Messages): Seq[SummaryListRow] = {
    val detailsRows = answers.get(DiscrepancyGoodsPage(goodsItemIndex)).toSeq.flatMap { details =>

      val url = createRoute.DiscrepancyGoodsController.onPageLoad(goodsItemIndex, mode).url

      val declarationGoodsItemNumber = SummaryListRowViewModel(
        key = "discrepancyGoods.goodsItemNumber.checkYourAnswersLabel",
        value = ValueViewModel(Text(details.declarationGoodsItemNumber.toString)),
        actions = Seq(
          ActionItemViewModel("site.change", url)
            .withVisuallyHiddenText(messages("discrepancyGoods.goodsItemNumber.change.hidden"))
        )
      )

      val ucr = details.declarationUniqueConsignmentReference.map { value =>
        SummaryListRowViewModel(
          key = "discrepancyGoods.ducr.checkYourAnswersLabel",
          value = ValueViewModel(Text(value)),
          actions = Seq(
            ActionItemViewModel("site.change", url)
              .withVisuallyHiddenText(messages("discrepancyGoods.ducr.change.hidden"))
          )
        )
      }

      Seq(declarationGoodsItemNumber) ++ ucr
    }

    val massRows = answers.get(DiscrepancyGoodsMeasurePage(goodsItemIndex)).toSeq.flatMap { masses =>

      val url = createRoute.DiscrepancyGoodsMeasureController.onPageLoad(goodsItemIndex, mode).url

      Seq(
        SummaryListRowViewModel(
          key = "discrepancyGoods.grossMass.checkYourAnswersLabel",
          value = ValueViewModel(Text(masses.grossMass)),
          actions = Seq(
            ActionItemViewModel("site.change", url)
              .withVisuallyHiddenText(messages("discrepancyGoods.grossMass.change.hidden"))
          )
        ),
        SummaryListRowViewModel(
          key = "discrepancyGoods.netMass.checkYourAnswersLabel",
          value = ValueViewModel(Text(masses.netMass)),
          actions = Seq(
            ActionItemViewModel("site.change", url)
              .withVisuallyHiddenText(messages("discrepancyGoods.netMass.change.hidden"))
          )
        )
      )
    }
    detailsRows ++ massRows
  }

  def finalCYARows(answers: UserAnswers)(implicit messages: Messages): Seq[SummaryListRow] = {
    val goods = DiscrepancyGoods.getAll(answers)

    if (goods.size > maxRowsInFinalCYA) Seq(collapsedRow(goods.size))
    else goods.zipWithIndex.map { case (item, i) => itemRow(item.details.declarationGoodsItemNumber, i + 1) }
  }

  private def itemRow(goodsItemNumber: Int, index: Int)(implicit messages: Messages): SummaryListRow =
    SummaryListRowViewModel(
      key = messages("cYASubmission.goodsItem", index),
      value = ValueViewModel(Text(goodsItemNumber.toString)),
      actions = Seq(
        ActionItemViewModel("site.change", createRoute.DiscrepancyGoodsController.onPageLoad(index, CheckMode).url)
          .withVisuallyHiddenText(messages("cYASubmission.goodsItem.change.hidden", index))
      )
    )

  private def collapsedRow(count: Int)(implicit messages: Messages): SummaryListRow =
    SummaryListRowViewModel(
      key = messages("cYASubmission.goodsItems"),
      value = ValueViewModel(Text(messages("cYASubmission.goodsItems.count", count))),
      actions = Seq(
        ActionItemViewModel("site.change", createRoute.AddAnotherGoodsItemController.onPageLoad(None, CheckMode).url)
          .withVisuallyHiddenText(messages("cYASubmission.goodsItems.change.hidden"))
      )
    )
}
