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

import org.mockito.ArgumentMatchers.any
import org.scalatestplus.mockito.MockitoSugar
import play.api.inject.bind
import play.api.libs.json.Json
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.problem.routes as problemRoute
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.models.{NormalMode, TransportAcrossBorderDetails, UserAnswers}
import uk.gov.hmrc.automatedexportsystemfrontend.repositories.SessionRepository
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.amend.routes as amendRoute
import uk.gov.hmrc.automatedexportsystemfrontend.navigation.{AmendNavigator, FakeAmendNavigator}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.amend.AmendDiscrepancyTransportMeansPage
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.{verify, when}
import org.jsoup.Jsoup
import uk.gov.hmrc.automatedexportsystemfrontend.models.codelists.CodeListEntry
import uk.gov.hmrc.automatedexportsystemfrontend.services.CodeListService
import uk.gov.hmrc.http.HeaderCarrier

import scala.concurrent.Future

class AmendDiscrepancyTransportMeansControllerSpec extends SpecBase with MockitoSugar {

  def onwardRoute = Call("GET", "/foo")

  val submissionId = "12345"

  private val transportMeans = Seq(
    CodeListEntry("10", "IMO Ship Identification Number", Json.obj()),
    CodeListEntry("11", "Name of the sea-going vessel", Json.obj()),
    CodeListEntry("21", "Train Number", Json.obj()),
    CodeListEntry("30", "Registration Number of the Road Vehicle", Json.obj()),
    CodeListEntry("40", "IATA flight number", Json.obj()),
    CodeListEntry("41", "Registration Number of the Aircraft", Json.obj()),
    CodeListEntry("80", "European Vessel Identification Number (ENI Code)", Json.obj()),
    CodeListEntry("81", "Name of the inland waterways vessel", Json.obj())
  )

  private val nationalities = Seq(
    CodeListEntry("GB", "United Kingdom", Json.obj()),
    CodeListEntry("FR", "France", Json.obj()),
    CodeListEntry("CI", "Côte d'Ivoire", Json.obj())
  )

  private def stubCodeListService(): CodeListService = {
    val service = mock[CodeListService]

    when(service.getTransportMeans()(using any[HeaderCarrier]()))
      .thenReturn(Future.successful(transportMeans))

    when(service.getNationalities()(using any[HeaderCarrier]()))
      .thenReturn(Future.successful(nationalities))

    service
  }

  lazy val discrepancyTransportMeansRoute: String =
    amendRoute.AmendDiscrepancyTransportMeansController
      .onPageLoad(NormalMode, submissionId)
      .url

  val userAnswers = UserAnswers(userAnswersId)
    .set(AmendDiscrepancyTransportMeansPage(submissionId), TransportAcrossBorderDetails(Some("10"), Some("SHIP123"), Some("GB")))
    .success
    .value

  "DiscrepancyTransportMeans Controller" - {

    "must return OK and the correct view for a GET" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector), bind[CodeListService].toInstance(stubCodeListService()))
        .build()

      running(application) {
        val request = FakeRequest(GET, discrepancyTransportMeansRoute)

        val result = route(application, request).value

        status(result) shouldBe OK

        val body = contentAsString(result)
        val document = Jsoup.parse(body)
        document.select("form").attr("action") shouldBe
          amendRoute.AmendDiscrepancyTransportMeansController
            .onSubmit(NormalMode, submissionId)
            .url
        val options = document.select("select#transportType option")

        options.size() shouldBe transportMeans.size + 1
        options.first().attr("value") shouldBe ""

        transportMeans.foreach { entry =>
          val option =
            document.select(s"""select#transportType option[value="${entry.key}"]""")

          option.size() shouldBe 1
          option.text() shouldBe entry.value
        }

        val countrySelect = document.select("select#countryOfRegistration")

        countrySelect.attr("data-module") shouldBe
          "hmrc-accessible-autocomplete"

        val countryOptions = countrySelect.select("option")

        countryOptions.size() shouldBe nationalities.size + 1
        countryOptions.first().attr("value") shouldBe ""
        countryOptions.first().text() shouldBe "Select a country"

        nationalities.foreach { entry =>
          val option =
            countrySelect.select(s"""option[value="${entry.key}"]""")

          option.size() shouldBe 1
          option.text() shouldBe s"${entry.value} (${entry.key})"
        }

        body should include("Transport across the border")
        body should include("If the transport taking the goods across the border has changed, enter the new details.")
        body should include("Transport type")
        body should include("For example, 10 = IMO ship number, 40 = IATA flight number.")
        body should include("Transport ID number")
        body should include("Enter the registration or identification number that matches the transport type you selected.")
        body should include("Country of registration")
      }
    }

    "must populate the view correctly on a GET when the question has previously been answered" in {

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector), bind[CodeListService].toInstance(stubCodeListService()))
        .build()

      running(application) {
        val request = FakeRequest(GET, discrepancyTransportMeansRoute)

        val result = route(application, request).value

        status(result) shouldBe OK

        val body = contentAsString(result)

        body should include("Transport across the border")
        body should include("If the transport taking the goods across the border has changed, enter the new details.")
        body should include("Transport type")
        body should include("For example, 10 = IMO ship number, 40 = IATA flight number.")
        body should include("Transport ID number")
        body should include("Enter the registration or identification number that matches the transport type you selected.")
        body should include("Country of registration")

        val document = Jsoup.parse(body)

        document.select("form").attr("action") shouldBe
          amendRoute.AmendDiscrepancyTransportMeansController
            .onSubmit(NormalMode, submissionId)
            .url

        val selectedOption =
          document.select("select#transportType option[selected]")

        selectedOption.size() shouldBe 1
        selectedOption.attr("value") shouldBe "10"
        selectedOption.text() shouldBe "IMO Ship Identification Number"

        document.select("input#transportIdNumber").attr("value") shouldBe
          "SHIP123"

        val selectedCountry =
          document.select("select#countryOfRegistration option[selected]")

        selectedCountry.size() shouldBe 1
        selectedCountry.attr("value") shouldBe "GB"
        selectedCountry.text() shouldBe "United Kingdom (GB)"
      }
    }

    "must redirect to the next page when valid data is submitted" in {

      val mockSessionRepository = mock[SessionRepository]

      when(mockSessionRepository.set(any())) thenReturn Future.successful(true)

      val application =
        applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[AmendNavigator].toInstance(new FakeAmendNavigator(onwardRoute)),
            bind[SessionRepository].toInstance(mockSessionRepository),
            bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector),
            bind[CodeListService].toInstance(stubCodeListService())
          )
          .build()

      running(application) {
        val request =
          FakeRequest(POST, discrepancyTransportMeansRoute)
            .withFormUrlEncodedBody("transportType" -> "10", "transportIdNumber" -> "SHIP123", "countryOfRegistration" -> "GB")

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        redirectLocation(result).value shouldBe onwardRoute.url
        val savedAnswers = ArgumentCaptor.forClass(classOf[UserAnswers])

        verify(mockSessionRepository).set(savedAnswers.capture())

        savedAnswers.getValue
          .get(AmendDiscrepancyTransportMeansPage(submissionId)) shouldBe
          Some(TransportAcrossBorderDetails(Some("10"), Some("SHIP123"), Some("GB")))
      }
    }

    "must return a Bad Request and errors when invalid data is submitted" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector), bind[CodeListService].toInstance(stubCodeListService()))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, discrepancyTransportMeansRoute)
            .withFormUrlEncodedBody("transportType" -> "99")

        val result = route(application, request).value

        status(result) shouldBe BAD_REQUEST

        val body = contentAsString(result)
        body should include("There is a problem")
        body should include("Select a valid transport type")
      }
    }

    "must return a Bad Request when an unknown country code is submitted" in {
      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector), bind[CodeListService].toInstance(stubCodeListService()))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, discrepancyTransportMeansRoute)
            .withFormUrlEncodedBody("transportType" -> "10", "transportIdNumber" -> "SHIP123", "countryOfRegistration" -> "ZZ")

        val result = route(application, request).value

        status(result) shouldBe BAD_REQUEST

        val body = contentAsString(result)
        body should include("Select a valid country of registration")

        val document = Jsoup.parse(body)

        document.select("form").attr("action") shouldBe
          amendRoute.AmendDiscrepancyTransportMeansController
            .onSubmit(NormalMode, submissionId)
            .url

        document
          .select("select#transportType option[selected]")
          .attr("value") shouldBe "10"

        document
          .select("input#transportIdNumber")
          .attr("value") shouldBe "SHIP123"

        document
          .select("select#countryOfRegistration option")
          .size() shouldBe nationalities.size + 1
      }
    }

    "must save empty answers when all optional fields are blank" in {
      val mockSessionRepository = mock[SessionRepository]

      when(mockSessionRepository.set(any()))
        .thenReturn(Future.successful(true))

      val application =
        applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[AmendNavigator].toInstance(new FakeAmendNavigator(onwardRoute)),
            bind[SessionRepository].toInstance(mockSessionRepository),
            bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector),
            bind[CodeListService].toInstance(stubCodeListService())
          )
          .build()

      running(application) {
        val request =
          FakeRequest(
            POST,
            amendRoute.AmendDiscrepancyTransportMeansController
              .onSubmit(NormalMode, submissionId)
              .url
          ).withFormUrlEncodedBody("transportType" -> "", "transportIdNumber" -> "", "countryOfRegistration" -> "")

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        redirectLocation(result).value shouldBe onwardRoute.url

        val savedAnswers = ArgumentCaptor.forClass(classOf[UserAnswers])

        verify(mockSessionRepository).set(savedAnswers.capture())

        savedAnswers.getValue
          .get(AmendDiscrepancyTransportMeansPage(submissionId)) shouldBe
          Some(TransportAcrossBorderDetails(None, None, None))
      }
    }

    "must redirect to Journey Recovery for a GET if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None)
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector), bind[CodeListService].toInstance(stubCodeListService()))
        .build()

      running(application) {
        val request = FakeRequest(GET, discrepancyTransportMeansRoute)

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        redirectLocation(result).value shouldBe problemRoute.JourneyRecoveryController.onPageLoad().url
      }
    }

    "must redirect to Journey Recovery for a POST if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None)
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector), bind[CodeListService].toInstance(stubCodeListService()))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, discrepancyTransportMeansRoute)
            .withFormUrlEncodedBody("transportType" -> "10", "transportIdNumber" -> "SHIP123", "countryOfRegistration" -> "GB")

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        redirectLocation(result).value shouldBe problemRoute.JourneyRecoveryController.onPageLoad().url
      }
    }
  }
}
