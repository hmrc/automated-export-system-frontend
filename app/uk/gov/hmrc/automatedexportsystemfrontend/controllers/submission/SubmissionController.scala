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

import play.api.i18n.Lang.logger
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, Flash, MessagesControllerComponents}
import uk.gov.hmrc.automatedexportsystemfrontend.connectors.AutomatedExportSystemConnector
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.actions.{AesAuthRequestActionBuilder, AesDataRequiredAction, AesDataRetrievalAction}
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.{problem, submission}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.EnterMrnPage
import uk.gov.hmrc.automatedexportsystemfrontend.repositories.SessionRepository
import uk.gov.hmrc.automatedexportsystemfrontend.services.CreateSubmissionDataService
import uk.gov.hmrc.automatedexportsystemfrontend.utils.UserAnswerHelper
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class SubmissionController @Inject() (
  override val messagesApi: MessagesApi,
  val actionBuilder: AesAuthRequestActionBuilder,
  getData: AesDataRetrievalAction,
  requireData: AesDataRequiredAction,
  automatedExportSystemConnector: AutomatedExportSystemConnector,
  submissionDataService: CreateSubmissionDataService,
  userAnswerHelper: UserAnswerHelper,
  sessionRepository: SessionRepository,
  val controllerComponents: MessagesControllerComponents
)(implicit ec: ExecutionContext)
    extends FrontendBaseController with I18nSupport {

  def standardSubmit: Action[AnyContent] =
    (actionBuilder andThen getData andThen requireData).async { implicit request =>
      val resolvedDucr = DucrResolver.resolve(request.userAnswers, request.eori)
      submissionDataService.buildStandardSubmission(request.userAnswers, resolvedDucr) match {
        case Some(xmlSubmission) =>
          val mrnOpt = request.userAnswers.get(EnterMrnPage)
          val ducrOpt = resolvedDucr
          val doSubmission =
            automatedExportSystemConnector
              .submitIE507a(xmlSubmission)
              .flatMap { _ =>
                sessionRepository.set(userAnswerHelper.removeStandardSubmissionAnswers(request.userAnswers)).map { _ =>
                  val flashData = Seq(mrnOpt.map(mrn => "mrn" -> mrn), ducrOpt.map(ducr => "ducr" -> ducr)).flatten.toMap

                  Redirect(submission.routes.StandardSubmissionConfirmationController.onPageLoad().url).flashing(Flash(flashData))
                }
              }
              .recoverWith { case scala.util.control.NonFatal(ex) =>
                logger.warn("Unexpected error from standard submission", ex)
                sessionRepository.set(userAnswerHelper.removeStandardSubmissionAnswers(request.userAnswers)).map { _ =>
                  Redirect(problem.routes.SyncTechnicalErrorController.onPageLoad().url)
                }
              }
          doSubmission
        case None =>
          logger.error("Failed to build XML due to missing user answers when submitting standard IE507a")

          sessionRepository
            .set(userAnswerHelper.removeStandardSubmissionAnswers(request.userAnswers))
            .map { _ =>
              Redirect(
                problem.routes.JourneyRecoveryController
                  .onPageLoad()
                  .url
              )
            }
      }
    }
}
