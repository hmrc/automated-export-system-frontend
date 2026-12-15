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

package uk.gov.hmrc.automatedexportsystemfrontend.controllers.actions

import play.api.inject.guice.GuiceApplicationBuilder
import play.api.mvc.{AnyContentAsEmpty, Results}
import play.api.test.FakeRequest
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.problem.routes as problemRoute
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.models.requests.DataRequest

import scala.concurrent.Future

class LoopingFilterSpec extends SpecBase {

  private val request = DataRequest(FakeRequest(), userAnswersId, "test-eori", emptyUserAnswers)
  private val block = (_: DataRequest[AnyContentAsEmpty.type]) => Future.successful(Results.Ok)

  private def filterWith(enabled: Boolean): LoopingFilter =
    injectorWith(enabled).instanceOf[LoopingFilter]

  private def injectorWith(enabled: Boolean) =
    new GuiceApplicationBuilder().configure("features.enableLists" -> enabled).injector()

  "LoopingFilter" - {

    "should let the request through when looping is enabled" in {
      val result = filterWith(true).invokeBlock(request, block)
      status(result) shouldBe OK
    }

    "should redirect to Journey Recovery when looping is disabled" in {
      val result = filterWith(false).invokeBlock(request, block)
      status(result) shouldBe SEE_OTHER
      redirectLocation(result).value shouldBe problemRoute.JourneyRecoveryController.onPageLoad().url
    }
  }

}
