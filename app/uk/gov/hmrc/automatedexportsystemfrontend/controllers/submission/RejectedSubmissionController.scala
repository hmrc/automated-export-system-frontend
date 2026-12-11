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

import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents, Result}
import uk.gov.hmrc.automatedexportsystemfrontend.connectors.AutomatedExportSystemConnector
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.actions.AesAuthRequestActionBuilder
import uk.gov.hmrc.automatedexportsystemfrontend.handlers.ErrorHandler
import uk.gov.hmrc.automatedexportsystemfrontend.models.{SubmissionErrorMessage, SubmissionStatus, ViewSubmissionViewModelMapper}
import uk.gov.hmrc.automatedexportsystemfrontend.repositories.SessionRepository
import uk.gov.hmrc.automatedexportsystemfrontend.services.CodeListService
import uk.gov.hmrc.automatedexportsystemfrontend.utils.AmendmentAnswersMapper
import uk.gov.hmrc.automatedexportsystemfrontend.views.html.submission.RejectedSubmissionView
import uk.gov.hmrc.http.UpstreamErrorResponse
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class RejectedSubmissionController @Inject() (
  override val messagesApi: MessagesApi,
  override val controllerComponents: MessagesControllerComponents,
  view: RejectedSubmissionView,
  automatedExportSystemConnector: AutomatedExportSystemConnector,
  answerMapper: AmendmentAnswersMapper,
  sessionRepository: SessionRepository,
  codeListService: CodeListService,
  actionBuilder: AesAuthRequestActionBuilder,
  errorHandler: ErrorHandler
)(implicit ec: ExecutionContext)
    extends FrontendBaseController with I18nSupport with Logging {

  def onPageLoad(submissionId: String): Action[AnyContent] =
    actionBuilder.async { implicit request =>
      automatedExportSystemConnector
        .getSingleSubmission(submissionId)
        .map { submission =>
          val viewModel = ViewSubmissionViewModelMapper.toViewModel(submission)
          Ok(view(viewModel.mrn, testSubmissionErrors))
        }
        .recoverWith { case UpstreamErrorResponse(_, NOT_FOUND, _, _) =>
          logger.warn(s"No submission found for submission ID $submissionId")
          errorHandler.notFoundTemplate.map(NotFound(_))
        }
    }

  private def testSubmissionErrors: Seq[SubmissionErrorMessage] =
    Seq(
      SubmissionErrorMessage(key = "TEST01", args = Seq("Test 01 error message", "Please try again")),
      SubmissionErrorMessage(key = "TEST02", args = Seq("Test 02 error message", "Please try again again"))
    )
}
