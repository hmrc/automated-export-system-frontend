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

package uk.gov.hmrc.automatedexportsystemfrontend.controllers.amend

import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.actions.*
import uk.gov.hmrc.automatedexportsystemfrontend.forms.create.GoodsLocationCodeFormProvider
import uk.gov.hmrc.automatedexportsystemfrontend.models.Mode
import uk.gov.hmrc.automatedexportsystemfrontend.navigation.AmendNavigator
import uk.gov.hmrc.automatedexportsystemfrontend.pages.amend.AmendGoodsLocationCodePage
import uk.gov.hmrc.automatedexportsystemfrontend.repositories.SessionRepository
import uk.gov.hmrc.automatedexportsystemfrontend.services.CodeListService
import uk.gov.hmrc.automatedexportsystemfrontend.views.html.amend.AmendGoodsLocationCodeView
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class AmendGoodsLocationCodeController @Inject() (
  override val messagesApi: MessagesApi,
  sessionRepository: SessionRepository,
  amendNavigator: AmendNavigator,
  val actionBuilder: AesAuthRequestActionBuilder,
  getData: AesDataRetrievalAction,
  requireData: AesDataRequiredAction,
  formProvider: GoodsLocationCodeFormProvider,
  codeListService: CodeListService,
  val controllerComponents: MessagesControllerComponents,
  view: AmendGoodsLocationCodeView
)(implicit ec: ExecutionContext)
    extends FrontendBaseController with I18nSupport {

  def onPageLoad(mode: Mode, submissionId: String): Action[AnyContent] =
    (actionBuilder andThen getData andThen requireData).async { implicit request =>
      codeListService.getGoodsLocations().map { entries =>
        val form = formProvider(entries)

        val preparedForm =
          request.userAnswers
            .get(AmendGoodsLocationCodePage(submissionId))
            .fold(form)(form.fill)

        val options = CodeListService.goodsLocationSelectItems(entries, messagesApi.preferred(request)("goodsLocationCode.defaultOption"))

        Ok(view(preparedForm, mode, submissionId, options))
      }
    }

  def onSubmit(mode: Mode, submissionId: String): Action[AnyContent] =
    (actionBuilder andThen getData andThen requireData).async { implicit request =>
      codeListService.getGoodsLocations().flatMap { entries =>
        val options = CodeListService.goodsLocationSelectItems(entries, messagesApi.preferred(request)("goodsLocationCode.defaultOption"))

        formProvider(entries)
          .bindFromRequest()
          .fold(
            formWithErrors => Future.successful(BadRequest(view(formWithErrors, mode, submissionId, options))),
            value =>
              for {
                updatedAnswers <- Future.fromTry(request.userAnswers.set(AmendGoodsLocationCodePage(submissionId), value))
                _ <- sessionRepository.set(updatedAnswers)
              } yield Redirect(amendNavigator.nextPage(AmendGoodsLocationCodePage(submissionId), mode, updatedAnswers))
          )
      }
    }
}
