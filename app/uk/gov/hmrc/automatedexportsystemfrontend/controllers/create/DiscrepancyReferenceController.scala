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

import play.api.Logger
import play.api.data.Form
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, Call, MessagesControllerComponents}
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.actions.{
  AesAuthRequestActionBuilder,
  AesDataRequiredAction,
  AesDataRetrievalAction,
  LoopingFilter
}
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes as createRoute
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.problem.routes as problemRoute
import uk.gov.hmrc.automatedexportsystemfrontend.forms.create.DiscrepancyReferenceFormProvider
import uk.gov.hmrc.automatedexportsystemfrontend.models.{CheckMode, Mode, NormalMode, UserAnswers}
import uk.gov.hmrc.automatedexportsystemfrontend.navigation.CreateNavigator
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.{DiscrepancyReferencePage, VisitedDiscrepancyReferencePage}
import uk.gov.hmrc.automatedexportsystemfrontend.queries.DiscrepancyReference
import uk.gov.hmrc.automatedexportsystemfrontend.repositories.SessionRepository
import uk.gov.hmrc.automatedexportsystemfrontend.views.html.create.DiscrepancyReferenceView
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class DiscrepancyReferenceController @Inject() (
  override val messagesApi: MessagesApi,
  sessionRepository: SessionRepository,
  createNavigator: CreateNavigator,
  val actionBuilder: AesAuthRequestActionBuilder,
  getData: AesDataRetrievalAction,
  requireData: AesDataRequiredAction,
  formProvider: DiscrepancyReferenceFormProvider,
  val controllerComponents: MessagesControllerComponents,
  loopingFilter: LoopingFilter,
  view: DiscrepancyReferenceView
)(implicit ec: ExecutionContext)
    extends FrontendBaseController with I18nSupport {

  private val logger = Logger(classOf[DiscrepancyReferenceController])

  val form: Form[Option[String]] = formProvider()

  def onPageLoad(transportEquipmentIndex: Int, discrepancyReferenceIndex: Int, mode: Mode): Action[AnyContent] =
    (actionBuilder andThen getData andThen requireData andThen loopingFilter) { implicit request =>
      val userAnswers: UserAnswers = request.userAnswers
      val nextIndex: Int = DiscrepancyReference(transportEquipmentIndex).nextIndex(userAnswers)

      if (
        DiscrepancyReference(transportEquipmentIndex)
          .exists(userAnswers, discrepancyReferenceIndex) || discrepancyReferenceIndex == nextIndex
      ) {
        val preparedForm = request.userAnswers.get(DiscrepancyReferencePage(transportEquipmentIndex, discrepancyReferenceIndex)) match {
          case None        => form
          case Some(value) => form.fill(Some(value))
        }

        Ok(view(preparedForm, transportEquipmentIndex, discrepancyReferenceIndex, mode))
      } else {
        logger.warn(
          s"[DiscrepancyReferenceController] Invalid discrepancy reference index on page load. discrepancyReferenceIndex=$discrepancyReferenceIndex, nextIndex=$nextIndex"
        )
        Redirect(problemRoute.JourneyRecoveryController.onPageLoad())
      }
    }

  def onSubmit(transportEquipmentIndex: Int, discrepancyReferenceIndex: Int, mode: Mode): Action[AnyContent] =
    (actionBuilder andThen getData andThen requireData andThen loopingFilter).async { implicit request =>
      val userAnswers: UserAnswers = request.userAnswers
      val nextIndex: Int = DiscrepancyReference(transportEquipmentIndex).nextIndex(userAnswers)

      if (
        DiscrepancyReference(transportEquipmentIndex)
          .exists(userAnswers, discrepancyReferenceIndex) || discrepancyReferenceIndex == nextIndex
      ) {
        form
          .bindFromRequest()
          .fold(
            formWithErrors => Future.successful(BadRequest(view(formWithErrors, transportEquipmentIndex, discrepancyReferenceIndex, mode))),
            {
              case Some(discrepancyReference) =>
                for {
                  updatedAnswers <- Future.fromTry(
                    request.userAnswers.set(DiscrepancyReferencePage(transportEquipmentIndex, discrepancyReferenceIndex), discrepancyReference)
                  )
                  markedAnswers <- Future.fromTry(updatedAnswers.set(VisitedDiscrepancyReferencePage(transportEquipmentIndex), true))
                  _ <- sessionRepository.set(markedAnswers)
                } yield Redirect(
                  createNavigator.nextPage(DiscrepancyReferencePage(transportEquipmentIndex, discrepancyReferenceIndex), mode, updatedAnswers)
                )
              case None =>
                for {
                  updatedAnswers <- Future
                    .fromTry(request.userAnswers.remove(DiscrepancyReferencePage(transportEquipmentIndex, discrepancyReferenceIndex)))
                  markedAnswers <- Future.fromTry(updatedAnswers.set(VisitedDiscrepancyReferencePage(transportEquipmentIndex), true))
                  _ <- sessionRepository.set(markedAnswers)
                } yield Redirect(nextPageAfterBlank(transportEquipmentIndex, updatedAnswers, mode))
            }
          )
      } else {
        logger.warn(
          s"[DiscrepancyReferenceController] Invalid discrepancy reference index on submit. discrepancyReferenceIndex=$discrepancyReferenceIndex, nextIndex=$nextIndex"
        )
        Future.successful(Redirect(problemRoute.JourneyRecoveryController.onPageLoad()))
      }
    }

  private def nextPageAfterBlank(transportEquipmentIndex: Int, answers: UserAnswers, mode: Mode): Call =
    if (DiscrepancyReference(transportEquipmentIndex).count(answers) > 0)
      createRoute.AddAnotherGoodsReferenceController.onPageLoad(transportEquipmentIndex, None, mode)
    else
      mode match {
        case NormalMode => createRoute.AddAnotherTransportController.onPageLoad(None, NormalMode)
        case CheckMode  => createRoute.CYASubmissionController.onPageLoad()
      }
}
