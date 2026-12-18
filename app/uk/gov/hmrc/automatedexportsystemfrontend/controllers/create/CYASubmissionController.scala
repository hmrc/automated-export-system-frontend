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

package uk.gov.hmrc.automatedexportsystemfrontend.controllers.create

import play.api.i18n.{I18nSupport, Messages, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.actions.*
import uk.gov.hmrc.automatedexportsystemfrontend.models.{CheckMode, UserAnswers}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.{DiscrepancyConsignmentPage, DiscrepancyTransportMeansPage}
import uk.gov.hmrc.automatedexportsystemfrontend.queries.DiscrepancyTransportEquipment
import uk.gov.hmrc.automatedexportsystemfrontend.services.CodeListService
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.checkAnswers.Create.*
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.govuk.all.SummaryListViewModel
import uk.gov.hmrc.automatedexportsystemfrontend.views.html.create.CYASubmissionView
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import uk.gov.hmrc.automatedexportsystemfrontend.models.{CheckMode, UserAnswers}
import uk.gov.hmrc.automatedexportsystemfrontend.queries.DiscrepancyTransportEquipment
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.{DiscrepancyConsignmentPage, DiscrepancyTransportMeansPage}
import uk.gov.hmrc.automatedexportsystemfrontend.services.CodeListService
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.GoodsLocationCodePage

import scala.concurrent.ExecutionContext
import javax.inject.Inject

class CYASubmissionController @Inject() (
  override val messagesApi: MessagesApi,
  val actionBuilder: AesAuthRequestActionBuilder,
  getData: AesDataRetrievalAction,
  requireData: AesDataRequiredAction,
  val controllerComponents: MessagesControllerComponents,
  codeListService: CodeListService,
  view: CYASubmissionView
)(implicit ec: ExecutionContext)
    extends FrontendBaseController with I18nSupport {

  def onPageLoad: Action[AnyContent] =
    (actionBuilder andThen getData andThen requireData).async { implicit request =>
      val userAnswers = request.userAnswers

      val transportModeDescription =
        codeListService.getTransportModeDescription(userAnswers.get(DiscrepancyConsignmentPage))

      val transportTypeDescription =
        codeListService.getTransportMeansDescription(
          userAnswers
            .get(DiscrepancyTransportMeansPage)
            .flatMap(_.transportType)
        )

      val nationalityDescription =
        codeListService.getNationalityDescription(
          userAnswers
            .get(DiscrepancyTransportMeansPage)
            .flatMap(_.countryOfRegistration)
        )

      val goodsLocationDescription =
        codeListService.getGoodsLocationDescription(userAnswers.get(GoodsLocationCodePage))

      transportModeDescription
        .zip(transportTypeDescription)
        .zip(nationalityDescription)
        .zip(goodsLocationDescription)
        .map { case (((modeDescription, typeDescription), countryDescription), locationDescription) =>
          Ok(
            view(
              SummaryListViewModel(exportOperationRowsGenerator(userAnswers).flatten),
              SummaryListViewModel(
                GoodsLocationCodeSummary
                  .row(userAnswers, locationDescription)
                  .toSeq
              ),
              SummaryListViewModel(discrepancyRowsGenerator(userAnswers, modeDescription, typeDescription, countryDescription).flatten),
              SummaryListViewModel(DiscrepancyGoodsSummary.finalCYARows(userAnswers))
            )
          )
        }

    }

  private def exportOperationRowsGenerator(answers: UserAnswers)(implicit messages: Messages): Seq[Option[SummaryListRow]] =
    Seq(
      EnterMrnSummary.row(answers),
      DucrYesNoSummary.row(answers),
      EnterDucrSummary.row(answers),
      EoriConfirmationYesNoSummary.row(answers),
      EnterEoriSummary.row(answers),
      UniqueTraderReferenceSummary.row(answers),
      PartOfConsolidationSummary.row(answers),
      EnterMucrSummary.row(answers),
      IsSplitExitSummary.row(answers),
      AnyDiscrepanciesSummary.row(answers)
    )

  private def discrepancyRowsGenerator(
    answers: UserAnswers,
    transportDescription: Option[String],
    transportTypeDescription: Option[String],
    nationalityDescription: Option[String]
  )(implicit messages: Messages): Seq[Option[SummaryListRow]] = {
    val transportEquipmentRows =
      (1 to DiscrepancyTransportEquipment.count(answers)).flatMap { transportEquipmentIndex =>
        DiscrepancyTransportSummary
          .rows(transportEquipmentIndex, answers, CheckMode)
          .toSeq
          .flatten
          .map(Some(_))
      }

    Seq(DiscrepancyConsignmentSummary.row(answers, transportDescription)) ++
      transportEquipmentRows ++
      DiscrepancyTransportMeansSummary
        .rows(answers, transportTypeDescription, nationalityDescription)
        .toSeq
        .flatten
        .map(Some(_))
  }
}
