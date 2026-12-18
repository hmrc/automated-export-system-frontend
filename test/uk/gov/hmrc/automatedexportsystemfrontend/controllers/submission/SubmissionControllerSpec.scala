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

import org.mockito.Mockito.reset
import org.apache.pekko.Done
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.{never, verify, when}
import play.api.inject.bind
import org.scalatestplus.mockito.MockitoSugar
import org.mockito.ArgumentCaptor
import play.api.test.FakeRequest
import play.api.test.Helpers.GET
import uk.gov.hmrc.automatedexportsystemfrontend.connectors.AutomatedExportSystemConnector
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.services.CreateSubmissionDataService
import play.api.test.Helpers.*
import uk.gov.hmrc.auth.core.Enrolments
import uk.gov.hmrc.auth.core.retrieve.{~, Credentials}
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.TestFixture.{testAuthorityId, testGroupId}
import uk.gov.hmrc.automatedexportsystemfrontend.models.UserAnswers
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.{
  DucrYesNoPage,
  EnterDucrPage,
  EnterEoriPage,
  EnterMrnPage,
  EoriConfirmationYesNoPage,
  IsSplitExitPage,
  UniqueTraderReferencePage
}
import uk.gov.hmrc.automatedexportsystemfrontend.repositories.SessionRepository
import uk.gov.hmrc.http.UpstreamErrorResponse
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.problem.routes as problemRoute

import java.time.{Year, ZoneOffset}
import scala.concurrent.Future

class SubmissionControllerSpec extends SpecBase with MockitoSugar {

  private val mockAutomatedExportSystemConnector = mock[AutomatedExportSystemConnector]
  private val mockSubmissionDataService = mock[CreateSubmissionDataService]
  private val mockSessionRepository = mock[SessionRepository]
  private val userAnswersCaptor = ArgumentCaptor.forClass(classOf[UserAnswers])

  val answers = emptyUserAnswers
    .set(IsSplitExitPage, false)
    .flatMap(_.set(EnterMrnPage, "mrnReference"))
    .flatMap(_.set(DucrYesNoPage, true))
    .flatMap(_.set(EnterDucrPage, "ducrReference"))
    .get

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockAutomatedExportSystemConnector, mockSubmissionDataService, mockSessionRepository)
  }

  "standardSubmit" - {

    "redirect to the confirmation page when submission (with ducr provided) succeeds and cleanup user answers" in {

      when(mockSubmissionDataService.buildStandardSubmission(any(), any()))
        .thenReturn(Some("<xml/>"))

      when(mockAutomatedExportSystemConnector.submitIE507a(any())(any()))
        .thenReturn(Future.successful(Done))

      when(mockSessionRepository.set(userAnswersCaptor.capture())) thenReturn Future.successful(true)

      val application =
        applicationBuilder(userAnswers = Some(answers))
          .overrides(
            bind[SessionRepository].toInstance(mockSessionRepository),
            bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector),
            bind[CreateSubmissionDataService].toInstance(mockSubmissionDataService),
            bind[AutomatedExportSystemConnector].toInstance(mockAutomatedExportSystemConnector)
          )
          .build()

      running(application) {

        val request =
          FakeRequest(GET, routes.SubmissionController.standardSubmit.url)

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        val capturedAnswers = userAnswersCaptor.getValue
        capturedAnswers.get(IsSplitExitPage) shouldBe None
        redirectLocation(result).value shouldBe
          routes.StandardSubmissionConfirmationController.onPageLoad().url
        flash(result).get("mrn") shouldBe Some("mrnReference")
        flash(result).get("ducr") shouldBe Some("ducrReference")
      }
    }

    "redirect to the confirmation page when submission (with no ducr, confirmed eori and provided utr) succeeds and cleanup user answers" in {

      val enrolmentIdentifier = uk.gov.hmrc.auth.core.EnrolmentIdentifier("EORINumber", "XI123456789012")
      val enrolments = Enrolments(Set(uk.gov.hmrc.auth.core.Enrolment("HMRC-CUS-ORG", Seq(enrolmentIdentifier), "active")))

      when(mockAuthConnector.authorise[Option[Credentials] ~ Option[String] ~ Enrolments](any(), any())(any(), any()))
        .thenReturn(Future.successful(new ~(new ~(Some(Credentials(testAuthorityId, "government-gateway")), Some(testGroupId)), enrolments)))

      when(mockSubmissionDataService.buildStandardSubmission(any(), any()))
        .thenReturn(Some("<xml/>"))

      when(mockAutomatedExportSystemConnector.submitIE507a(any())(any()))
        .thenReturn(Future.successful(Done))

      when(mockSessionRepository.set(userAnswersCaptor.capture())) thenReturn Future.successful(true)

      val answers = emptyUserAnswers
        .set(IsSplitExitPage, false)
        .flatMap(_.set(EnterMrnPage, "mrnReference"))
        .flatMap(_.set(DucrYesNoPage, false))
        .flatMap(_.set(EoriConfirmationYesNoPage, true))
        .flatMap(_.set(UniqueTraderReferencePage, "12345678901234567"))
        .get

      val yearLastDigit = Year.now(ZoneOffset.UTC).toString.takeRight(1)
      val expectedDucr = yearLastDigit + "XI12345678901212345678901234567"

      val application =
        applicationBuilder(userAnswers = Some(answers))
          .overrides(
            bind[SessionRepository].toInstance(mockSessionRepository),
            bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector),
            bind[CreateSubmissionDataService].toInstance(mockSubmissionDataService),
            bind[AutomatedExportSystemConnector].toInstance(mockAutomatedExportSystemConnector)
          )
          .build()

      running(application) {

        val request =
          FakeRequest(GET, routes.SubmissionController.standardSubmit.url)

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        val capturedAnswers = userAnswersCaptor.getValue
        capturedAnswers.get(IsSplitExitPage) shouldBe None
        redirectLocation(result).value shouldBe
          routes.StandardSubmissionConfirmationController.onPageLoad().url
        flash(result).get("mrn") shouldBe Some("mrnReference")
        flash(result).get("ducr") shouldBe Some(expectedDucr)
      }
    }

    "redirect to the confirmation page when submission (with no ducr, provided eori and utr) succeeds and cleanup user answers" in {

      when(mockSubmissionDataService.buildStandardSubmission(any(), any()))
        .thenReturn(Some("<xml/>"))

      when(mockAutomatedExportSystemConnector.submitIE507a(any())(any()))
        .thenReturn(Future.successful(Done))

      when(mockSessionRepository.set(userAnswersCaptor.capture())) thenReturn Future.successful(true)

      val answers = emptyUserAnswers
        .set(IsSplitExitPage, false)
        .flatMap(_.set(EnterMrnPage, "mrnReference"))
        .flatMap(_.set(DucrYesNoPage, false))
        .flatMap(_.set(EoriConfirmationYesNoPage, false))
        .flatMap(_.set(EnterEoriPage, "GB123456789012"))
        .flatMap(_.set(UniqueTraderReferencePage, "12345678901234567"))
        .get

      val yearLastDigit = Year.now(ZoneOffset.UTC).toString.takeRight(1)
      val expectedDucr = yearLastDigit + "GB12345678901212345678901234567"

      val application =
        applicationBuilder(userAnswers = Some(answers))
          .overrides(
            bind[SessionRepository].toInstance(mockSessionRepository),
            bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector),
            bind[CreateSubmissionDataService].toInstance(mockSubmissionDataService),
            bind[AutomatedExportSystemConnector].toInstance(mockAutomatedExportSystemConnector)
          )
          .build()

      running(application) {

        val request =
          FakeRequest(GET, routes.SubmissionController.standardSubmit.url)

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        val capturedAnswers = userAnswersCaptor.getValue
        capturedAnswers.get(IsSplitExitPage) shouldBe None
        redirectLocation(result).value shouldBe
          routes.StandardSubmissionConfirmationController.onPageLoad().url
        flash(result).get("mrn") shouldBe Some("mrnReference")
        flash(result).get("ducr") shouldBe Some(expectedDucr)
      }
    }

    "redirect to journey recovery when xml generation fails and clean up user answers" in {

      when(mockSubmissionDataService.buildStandardSubmission(any(), any()))
        .thenReturn(None)

      when(mockSessionRepository.set(userAnswersCaptor.capture())) thenReturn Future.successful(true)

      val application =
        applicationBuilder(userAnswers = Some(answers))
          .overrides(
            bind[SessionRepository].toInstance(mockSessionRepository),
            bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector),
            bind[CreateSubmissionDataService].toInstance(mockSubmissionDataService)
          )
          .build()

      running(application) {

        val request =
          FakeRequest(GET, routes.SubmissionController.standardSubmit.url)

        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        val capturedAnswers = userAnswersCaptor.getValue
        capturedAnswers.get(IsSplitExitPage) shouldBe None
        redirectLocation(result).value shouldBe
          uk.gov.hmrc.automatedexportsystemfrontend.controllers.problem.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockAutomatedExportSystemConnector, never())
          .submitIE507a(any())(any())
      }
    }

    "redirect to the synchronous technical error page when connector submission fails and should clean up user answers" in {

      when(mockSubmissionDataService.buildStandardSubmission(any(), any()))
        .thenReturn(Some("<xml/>"))

      when(mockAutomatedExportSystemConnector.submitIE507a(any())(any()))
        .thenReturn(Future.failed(UpstreamErrorResponse("boom", 400)))

      when(mockSessionRepository.set(any()))
        .thenReturn(Future.successful(true))

      val application =
        applicationBuilder(userAnswers = Some(answers))
          .overrides(
            bind[SessionRepository].toInstance(mockSessionRepository),
            bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector),
            bind[CreateSubmissionDataService].toInstance(mockSubmissionDataService),
            bind[AutomatedExportSystemConnector].toInstance(mockAutomatedExportSystemConnector)
          )
          .build()

      running(application) {
        val request = FakeRequest(GET, routes.SubmissionController.standardSubmit.url)
        val result = route(application, request).value

        status(result) shouldBe SEE_OTHER
        redirectLocation(result).value shouldBe
          uk.gov.hmrc.automatedexportsystemfrontend.controllers.problem.routes.SyncTechnicalErrorController.onPageLoad().url

        verify(mockSessionRepository).set(any())
      }
    }
  }
}
