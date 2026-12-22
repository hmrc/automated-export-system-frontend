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

package uk.gov.hmrc.automatedexportsystemfrontend.controllers

import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import org.scalatestplus.mockito.MockitoSugar
import play.api.inject.bind
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.problem.routes as problemRoute
import uk.gov.hmrc.automatedexportsystemfrontend.forms.WhatDoYouWantToDoFormProvider
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.models.{NormalMode, UserAnswers, WhatDoYouWantToDo}
import uk.gov.hmrc.automatedexportsystemfrontend.navigation.{FakeNavigator, Navigator}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.WhatDoYouWantToDoPage
import uk.gov.hmrc.automatedexportsystemfrontend.repositories.SessionRepository
import uk.gov.hmrc.automatedexportsystemfrontend.views.html.WhatDoYouWantToDoView

import scala.concurrent.Future

class WhatDoYouWantToDoControllerSpec extends SpecBase with MockitoSugar {

  def onwardRoute = Call("GET", "/foo")

  lazy val whatDoYouWantToDoRoute =
    uk.gov.hmrc.automatedexportsystemfrontend.controllers.routes.WhatDoYouWantToDoController.onPageLoad(NormalMode).url

  val formProvider = new WhatDoYouWantToDoFormProvider()
  val form = formProvider()

  "WhatDoYouWantToDo Controller" - {

    "must return OK and the correct view for a GET" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, whatDoYouWantToDoRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[WhatDoYouWantToDoView]

        status(result) shouldBe OK
        val body = contentAsString(result)
        body should include("Submit an IE507(a) before goods exit Northern Ireland")
        body should include("What do you want to do?")
        body should include("Submit a new notification")
        body should include("View or cancel an existing notification")
      }
    }

    Seq(
      WhatDoYouWantToDo.SubmitNew ->
        uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes.EnterMrnController.onPageLoad(NormalMode).url,
      WhatDoYouWantToDo.ViewOrCancel ->
        uk.gov.hmrc.automatedexportsystemfrontend.controllers.submission.routes.ViewSubmissionsController.onPageLoad().url
    ).foreach { case (choice, expectedUrl) =>
      s"must navigate to the correct page when $choice is selected" in {
        val mockSessionRepository = mock[SessionRepository]

        when(mockSessionRepository.set(any()))
          .thenReturn(Future.successful(true))

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[SessionRepository].toInstance(mockSessionRepository),
            bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector)
          )
          .build()

        running(application) {
          val request = FakeRequest(POST, whatDoYouWantToDoRoute)
            .withFormUrlEncodedBody("value" -> choice.toString)

          val result = route(application, request).value

          status(result) shouldBe SEE_OTHER
          redirectLocation(result).value shouldBe expectedUrl
        }
      }
    }

    "must display an error when no task is selected" in {
      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val result = route(application, FakeRequest(POST, whatDoYouWantToDoRoute)).value

        status(result) shouldBe BAD_REQUEST
        contentAsString(result) should include("Select what you want to do")
      }
    }

    "must populate the view correctly on a GET when the question has previously been answered" in {

      val userAnswers = UserAnswers(userAnswersId).set(WhatDoYouWantToDoPage, WhatDoYouWantToDo.values.head).success.value

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, whatDoYouWantToDoRoute)

        val view = application.injector.instanceOf[WhatDoYouWantToDoView]

        val result = route(application, request).value

        status(result) shouldBe OK
        val body = contentAsString(result)
        body should include("Submit an IE507(a) before goods exit Northern Ireland")
        body should include("What do you want to do?")
        body should include("Submit a new notification")
        body should include("checked")
        body should include("View or cancel an existing notification")

      }
    }

    "must redirect to the next page when valid data is submitted" in {

      val mockSessionRepository = mock[SessionRepository]

      when(mockSessionRepository.set(any())) thenReturn Future.successful(true)

      val application =
        applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[Navigator].toInstance(new FakeNavigator(onwardRoute)),
            bind[SessionRepository].toInstance(mockSessionRepository),
            bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector)
          )
          .build()

      running(application) {
        val request =
          FakeRequest(POST, whatDoYouWantToDoRoute)
            .withFormUrlEncodedBody(("value", WhatDoYouWantToDo.values.head.toString))

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        redirectLocation(result).value shouldBe onwardRoute.url
      }
    }

    "must return a Bad Request and errors when invalid data is submitted" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, whatDoYouWantToDoRoute)
            .withFormUrlEncodedBody(("value", "invalid value"))

        val boundForm = form.bind(Map("value" -> "invalid value"))

        val view = application.injector.instanceOf[WhatDoYouWantToDoView]

        val result = route(application, request).value

        status(result) shouldBe BAD_REQUEST
        val body = contentAsString(result)
        body should include("There is a problem")
      }
    }

  }
}
