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

import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import org.scalatestplus.mockito.MockitoSugar
import play.api.data.Form
import play.api.inject.bind
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes as createRoute
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.problem.routes as problemRoute
import uk.gov.hmrc.automatedexportsystemfrontend.forms.create.DiscrepancyGoodsMeasureFormProvider
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.models.{GoodsDetails, GoodsMeasure, NormalMode}
import uk.gov.hmrc.automatedexportsystemfrontend.navigation.{CreateNavigator, FakeCreateNavigator}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.{DiscrepancyGoodsMeasurePage, DiscrepancyGoodsPage}
import uk.gov.hmrc.automatedexportsystemfrontend.repositories.SessionRepository

import scala.concurrent.Future

class DiscrepancyMeasureControllerSpec extends SpecBase with MockitoSugar {

  lazy val discrepancyGoodsMeasureRoute: String = createRoute.DiscrepancyGoodsMeasureController.onPageLoad(1, NormalMode).url
  val formProvider = new DiscrepancyGoodsMeasureFormProvider()
  val form: Form[GoodsMeasure] = formProvider()
  val goodsItemIndex = 1

  val userAnswers = emptyUserAnswers
    .set(DiscrepancyGoodsPage(1), GoodsDetails(123, Some("5GB0000000-1")))
    .flatMap(_.set(DiscrepancyGoodsPage(2), GoodsDetails(232, Some("5GB0000000-2"))))
    .flatMap(_.set(DiscrepancyGoodsMeasurePage(1), GoodsMeasure("1", "1")))
    .flatMap(_.set(DiscrepancyGoodsMeasurePage(2), GoodsMeasure("2", "2")))
    .success
    .value

  val goodsDetailsAnswers = emptyUserAnswers
    .set(DiscrepancyGoodsPage(1), GoodsDetails(123, Some("5GB0000000-1")))
    .flatMap(_.set(DiscrepancyGoodsPage(2), GoodsDetails(232, Some("5GB0000000-2"))))
    .success
    .value

  def onwardRoute = Call("GET", "/foo")

  "DiscrepancyGoodsMeasure Controller" - {

    "must return OK and the correct view for a GET at the next index" in {

      val application = applicationBuilder(userAnswers = Some(goodsDetailsAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, discrepancyGoodsMeasureRoute)
        val result = route(application, request).value

        status(result) shouldBe OK

        val body = contentAsString(result)
        body should include("Goods item weight")
        body should include("Gross mass in kilograms")
        body should include("The total weight of the goods, including all packaging and containers.")
        body should include("Net mass in kilograms")
        body should include("The weight of the goods only.")
      }
    }

    "must populate the view correctly on a GET when the question has previously been answered at an existing index" in {

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, discrepancyGoodsMeasureRoute)

        val result = route(application, request).value

        status(result) shouldBe OK

        val body = contentAsString(result)
        body should include("Goods item weight")
        body should include("Gross mass in kilograms")
        body should include("The total weight of the goods, including all packaging and containers.")
        body should include("""id="grossMass"""")
        body should include("""name="grossMass"""")
        body should include("""type="text"""")
        body should include("""value="1""")
        body should include("Net mass in kilograms")
        body should include("The weight of the goods only.")
        body should include("""id="netMass"""")
        body should include("""name="netMass"""")
        body should include("""type="text"""")
        body should include("""value="1"""")
      }
    }

    "must redirect to the next page when valid data is submitted" in {

      val mockSessionRepository = mock[SessionRepository]

      when(mockSessionRepository.set(any())) thenReturn Future.successful(true)

      val application =
        applicationBuilder(userAnswers = Some(goodsDetailsAnswers))
          .overrides(
            bind[CreateNavigator].toInstance(new FakeCreateNavigator(onwardRoute)),
            bind[SessionRepository].toInstance(mockSessionRepository),
            bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector)
          )
          .build()

      running(application) {
        val request =
          FakeRequest(POST, discrepancyGoodsMeasureRoute)
            .withFormUrlEncodedBody(("grossMass", "1"), ("netMass", "1"))

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        redirectLocation(result).value shouldBe onwardRoute.url
      }
    }

    "must return a Bad Request and errors when invalid data is submitted" in {

      val application = applicationBuilder(userAnswers = Some(goodsDetailsAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, discrepancyGoodsMeasureRoute)
            .withFormUrlEncodedBody(("netMass", "invalid value"))

        val result = route(application, request).value

        status(result) shouldBe BAD_REQUEST

        val body = contentAsString(result)
        body should include("There is a problem")
      }
    }

    "must redirect to Journey Recovery for a GET if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None)
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, discrepancyGoodsMeasureRoute)

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        redirectLocation(result).value shouldBe problemRoute.JourneyRecoveryController.onPageLoad().url
      }
    }

    "must redirect to Journey Recovery for a POST if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None)
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, discrepancyGoodsMeasureRoute)
            .withFormUrlEncodedBody(("grossMass", "1"), ("netMass", "1"))

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        redirectLocation(result).value shouldBe problemRoute.JourneyRecoveryController.onPageLoad().url
      }
    }

    "must redirect to Journey Recovery for a GET where the index doesn't exist and is not the next index" in {

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, createRoute.DiscrepancyGoodsMeasureController.onPageLoad(5, NormalMode).url)

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        redirectLocation(result).value shouldBe problemRoute.JourneyRecoveryController.onPageLoad().url
      }
    }

    "must redirect to Journey Recovery for a POST where the index doesn't exist and is not the next index" in {

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val request = FakeRequest(POST, createRoute.DiscrepancyGoodsMeasureController.onPageLoad(5, NormalMode).url)

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        redirectLocation(result).value shouldBe problemRoute.JourneyRecoveryController.onPageLoad().url
      }
    }

  }
}
