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

package uk.gov.hmrc.automatedexportsystemfrontend.controllers.submission

import play.api.i18n.{I18nSupport, Messages, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.automatedexportsystemfrontend.connectors.AutomatedExportSystemConnector
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.actions.{AesAuthRequestActionBuilder, AesDataRequiredAction, AesDataRetrievalAction}
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.amend.routes as amendRoute
import play.api.Logger
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.problem.routes as problemRoute
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.submission.SingleSubmissionHelper
import uk.gov.hmrc.automatedexportsystemfrontend.services.CodeListService
import uk.gov.hmrc.automatedexportsystemfrontend.models.{
  NormalMode,
  SingleSubmissionActiveBorderTransportMeans,
  SingleSubmissionConsignment,
  SingleSubmissionExportOperation,
  SingleSubmissionGoodsItem,
  SingleSubmissionTransportDocument,
  SingleSubmissionTransportEquipment
}
import uk.gov.hmrc.automatedexportsystemfrontend.repositories.SessionRepository
import uk.gov.hmrc.automatedexportsystemfrontend.utils.AmendmentAnswersMapper
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.checkAnswers.Amend.*
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.govuk.all.SummaryListViewModel
import uk.gov.hmrc.automatedexportsystemfrontend.views.html.submission.ViewSingleSubmissionView
import uk.gov.hmrc.automatedexportsystemfrontend.views.submission.lookups.SubmissionLookups
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import play.twirl.api.HtmlFormat
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.govuk.summarylist.*
import uk.gov.hmrc.automatedexportsystemfrontend.viewmodels.implicits.*
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.HtmlContent

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class ViewSingleSubmissionController @Inject() (
  override val messagesApi: MessagesApi,
  val actionBuilder: AesAuthRequestActionBuilder,
  getData: AesDataRetrievalAction,
  requireData: AesDataRequiredAction,
  val controllerComponents: MessagesControllerComponents,
  view: ViewSingleSubmissionView,
  automatedExportSystemConnector: AutomatedExportSystemConnector,
  singleSubmissionHelper: SingleSubmissionHelper,
  amendmentAnswersMapper: AmendmentAnswersMapper,
  codeListService: CodeListService,
  sessionRepository: SessionRepository
)(implicit ec: ExecutionContext)
    extends FrontendBaseController with I18nSupport {

  private val logger = Logger(classOf[ViewSingleSubmissionController])

  def onPageLoad(submissionId: String): Action[AnyContent] = (actionBuilder andThen getData).async { implicit request =>
    automatedExportSystemConnector.getSingleSubmission(submissionId).flatMap { submission =>

      val submissionId = submission.submissionId

      val submissionStatus = SubmissionLookups.mapStatus(submission.exportOperation.exportOperationType)

      val updatedAt = submission.updatedAt.toLocalDate

      val consignment = submission.goodsShipment.consignment

      val locationOfGoods = consignment.locationOfGoods

      val transportEquipment = consignment.transportEquipment

      val activeBorderTransportMeans = consignment.activeBorderTransportMeans

      val transportDocument = consignment.transportDocument

      val goodsItem = submission.goodsShipment.goodsItems

      val transportCode = consignment.modeOfTransportAtTheBorder.map(_.toString)

      val transportModeDescription =
        codeListService.getTransportModeDescription(transportCode)

      val transportTypeDescription =
        codeListService.getTransportMeansDescription(activeBorderTransportMeans.flatMap(_.typeOfIdentification))

      val nationalityDescription =
        codeListService.getNationalityDescription(activeBorderTransportMeans.flatMap(_.nationality))

      val goodsLocationDescription =
        codeListService.getGoodsLocationDescription(Some(locationOfGoods.goodsLocationCode))

      transportModeDescription
        .zip(transportTypeDescription)
        .zip(nationalityDescription)
        .zip(goodsLocationDescription)
        .map { case (((transportDescription, typeDescription), countryDescription), locationDescription) =>
          Ok(
            view(
              submissionId,
              submissionStatus,
              updatedAt,
              SummaryListViewModel(exportOperationRowsGenerator(submission.exportOperation, submissionId).flatten),
              Some(SummaryListViewModel(consignmentRowsGenerator(Some(consignment), submissionId, transportDescription).flatten)),
              Some(SummaryListViewModel(transportEquipmentRowsGenerator(transportEquipment, submissionId).flatMap(_.flatten))),
              Some(SummaryListViewModel(locationOfGoodsRowsGenerator(locationOfGoods.goodsLocationCode, locationDescription))),
              Some(
                SummaryListViewModel(
                  activeBorderTransportMeansRowsGenerator(activeBorderTransportMeans, submissionId, typeDescription, countryDescription).flatten
                )
              ),
              Some(SummaryListViewModel(transportDocumentRowsGenerator(transportDocument, submissionId).flatten)),
              Some(SummaryListViewModel(goodsItemRowsGenerator(goodsItem, submissionId).flatMap(_.flatten)))
            )
          )
        }
    }
  }

  private def exportOperationRowsGenerator(answers: SingleSubmissionExportOperation, submissionId: String)(
    implicit messages: Messages
  ): Seq[Option[SummaryListRow]] =
    Seq(
      AmendEnterMrnSummary.row(answers.mrn, submissionId, false),
      AmendAnyDiscrepanciesSummary.row(answers.discrepanciesExist == 1, submissionId, false),
      AmendIsSplitExitSummary.row(answers.splitIndicator == 1, submissionId, false)
    )

  private def consignmentRowsGenerator(answers: Option[SingleSubmissionConsignment], submissionId: String, transportDescription: Option[String])(
    implicit messages: Messages
  ): Seq[Option[SummaryListRow]] =
    Seq(
      singleSubmissionHelper.modeOfTransportAtBorderHandler(
        answers.flatMap(_.modeOfTransportAtTheBorder),
        submissionId,
        withChangeLink = false,
        description = transportDescription
      ),
      answers.flatMap(l => AmendEnterDucrSummary.row(l.referenceNumberUCR, submissionId, false)),
      singleSubmissionHelper.parentUCRIDHandler(answers.flatMap(_.parentUCRID), submissionId, false)
    )

  private def transportEquipmentRowsGenerator(answers: Option[Seq[SingleSubmissionTransportEquipment]], submissionId: String)(
    implicit messages: Messages
  ): Seq[Seq[Option[SummaryListRow]]] =
    answers.toSeq.flatten.flatMap { answer =>
      Seq(
        Seq(singleSubmissionHelper.containerIdHandler(answer.containerIdentificationNumber, submissionId, false)),
        Seq(singleSubmissionHelper.numberOfSealsHandler(answer.numberOfSeals, submissionId, false)),
        answer.seal.toSeq.flatten.flatMap { value =>
          Seq(singleSubmissionHelper.sealIdentifierHandler(value.identifier, submissionId, false))
        },
        answer.goodsReference.toSeq.flatten.flatMap { value =>
          Seq(singleSubmissionHelper.declarationGoodsItemNumberHandler(value.declarationGoodsItemNumber, submissionId, false))
        }
      )
    }

  private def locationOfGoodsRowsGenerator(code: String, description: Option[String])(implicit messages: Messages): Seq[SummaryListRow] = {
    val displayValue =
      description.map(value => s"$value ($code)").getOrElse(code)

    Seq(
      SummaryListRowViewModel(key = "goodsLocationCode.checkYourAnswersLabel", value = ValueViewModel(HtmlContent(HtmlFormat.escape(displayValue))))
    )
  }

  private def activeBorderTransportMeansRowsGenerator(
    answers: Option[SingleSubmissionActiveBorderTransportMeans],
    submissionId: String,
    transportTypeDescription: Option[String],
    nationalityDescription: Option[String]
  )(implicit messages: Messages): Seq[Option[SummaryListRow]] =
    Seq(
      singleSubmissionHelper.transportTypeHandler(
        answers.flatMap(_.typeOfIdentification),
        submissionId,
        withChangeLink = false,
        transportTypeDescription = transportTypeDescription
      ),
      singleSubmissionHelper.transportIdHandler(answers.flatMap(_.identificationNumber), submissionId, false),
      singleSubmissionHelper.countryOfRegistrationHandler(
        answers.flatMap(_.nationality),
        submissionId,
        withChangeLink = false,
        nationalityDescription = nationalityDescription
      )
    )

  private def transportDocumentRowsGenerator(answers: Option[Seq[SingleSubmissionTransportDocument]], submissionId: String)(
    implicit messages: Messages
  ): Seq[Option[SummaryListRow]] =
    answers.toSeq.flatten.flatMap { answer =>
      Seq(
        singleSubmissionHelper.docTypeHandler(answer.`type`, submissionId, false),
        singleSubmissionHelper.docReferenceHandler(answer.referenceNumber, submissionId, false)
      )

    }

  private def goodsItemRowsGenerator(answers: Option[Seq[SingleSubmissionGoodsItem]], submissionId: String)(
    implicit messages: Messages
  ): Seq[Seq[Option[SummaryListRow]]] =
    answers.toSeq.flatten.flatMap { answer =>
      Seq(
        Seq(singleSubmissionHelper.goodsItemNumberHandler(answer.declarationGoodsItemNumber, submissionId, false)),
        Seq(singleSubmissionHelper.goodsItemDucrHandler(answer.referenceNumberUCR, submissionId, false)),
        Seq(AmendDiscrepancyGoodsSummary.grossMassRow(answer.commodity.grossMass, submissionId, false)),
        Seq(AmendDiscrepancyGoodsSummary.netMassRow(answer.commodity.netMass, submissionId, false)),
        answer.packaging.toSeq.flatten.flatMap { value =>
          Seq(
            singleSubmissionHelper.typeOfPackagesHandler(value.typeOfPackages, submissionId, false),
            singleSubmissionHelper.numberOfPackagesHandler(value.numberOfPackages, submissionId, false),
            singleSubmissionHelper.shippingMarksHandler(value.shippingMarks, submissionId, false)
          )

        }
      )

    }

  def startAmend(submissionId: String): Action[AnyContent] =
    (actionBuilder andThen getData).async { implicit request =>
      automatedExportSystemConnector.getSingleSubmission(submissionId).flatMap { submission =>
        val maybeAnswers = amendmentAnswersMapper.toUserAnswers(request.sessionId, submission)
        maybeAnswers.fold(
          exception => {
            logger.warn(s"[ViewSingleSubmissionController] Failed to map amendment answers. submissionId=$submissionId", exception)
            Future.successful(Redirect(problemRoute.JourneyRecoveryController.onPageLoad()))
          },
          answers =>
            sessionRepository
              .set(answers)
              .map(_ => Redirect(amendRoute.AmendCYASubmissionController.onPageLoad(NormalMode, submissionId)))
        )
      }
    }

}
