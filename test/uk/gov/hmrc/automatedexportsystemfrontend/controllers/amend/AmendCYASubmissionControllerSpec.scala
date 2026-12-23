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

import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.when
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.auth.core.{EnrolmentIdentifier, Enrolments}
import uk.gov.hmrc.auth.core.retrieve.{~, Credentials}
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.amend.routes as amendRoute
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.problem.routes as problemRoute
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.TestFixture.{testAuthorityId, testGroupId}
import uk.gov.hmrc.automatedexportsystemfrontend.models.{CheckMode, NormalMode}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.amend.*
import uk.gov.hmrc.http.SessionKeys
import uk.gov.hmrc.automatedexportsystemfrontend.services.CodeListService
import uk.gov.hmrc.http.HeaderCarrier

import scala.concurrent.Future

class AmendCYASubmissionControllerSpec extends SpecBase {

  "AmendCYASubmissionController" - {

    "must return OK and render CYA page for a GET" in {
      val mockAuthConnector = mock[uk.gov.hmrc.auth.core.AuthConnector]

      val mockCodeListService = mock[CodeListService]

      when(mockCodeListService.getTransportModeDescription(eqTo[Option[String]](None))(using any[HeaderCarrier]()))
        .thenReturn(Future.successful(None))

      when(mockCodeListService.getTransportMeansDescription(eqTo[Option[String]](None))(using any[HeaderCarrier]()))
        .thenReturn(Future.successful(None))

      when(mockCodeListService.getNationalityDescription(eqTo[Option[String]](None))(using any[HeaderCarrier]())).thenReturn(Future.successful(None))

      when(mockCodeListService.getGoodsLocationDescription(eqTo[Option[String]](Some("GBAUBELBELGVM")))(using any[HeaderCarrier]()))
        .thenReturn(Future.successful(Some("Belfast GVMS Port")))

      val enrolmentIdentifier = EnrolmentIdentifier("EORINumber", "some-eori")
      val enrolments = Enrolments(Set(uk.gov.hmrc.auth.core.Enrolment("HMRC-CUS-ORG", Seq(enrolmentIdentifier), "active")))

      when(mockAuthConnector.authorise[Option[Credentials] ~ Option[String] ~ Enrolments](any(), any())(any(), any()))
        .thenReturn(Future.successful(new ~(new ~(Some(Credentials(testAuthorityId, "government-gateway")), Some(testGroupId)), enrolments)))

      val submissionId = "submissionId"

      val userAnswers = emptyUserAnswers
        .set(AmendEnterMrnPage(submissionId), "MRN")
        .get
        .set(AmendIsSplitExitPage(submissionId), false)
        .get
        .set(AmendEnterDucrPage(submissionId), "DUCR")
        .get
        .set(AmendPartOfConsolidationPage(submissionId), true)
        .get
        .set(AmendEnterMucrPage(submissionId), "123")
        .get
        .set(AmendAnyDiscrepanciesPage(submissionId), false)
        .get
        .set(AmendGoodsLocationCodePage(submissionId), "GBAUBELBELGVM")
        .get

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector), bind[CodeListService].toInstance(mockCodeListService))
        .build()

      running(application) {
        val request = FakeRequest(GET, amendRoute.AmendCYASubmissionController.onPageLoad(NormalMode, submissionId).url)
          .withSession(SessionKeys.sessionId -> "some-session-id")

        val result = route(application, request).value

        status(result) shouldBe OK
        val body = contentAsString(result)
        val document = Jsoup.parse(body)

        def summaryRow(label: String): Element = {
          val rows = document.select(".govuk-summary-list__row")
          val matchingRow = (0 until rows.size()).map(rows.get).find { row =>
            row.select(".govuk-summary-list__key").text() == label
          }

          withClue(s"Missing summary row: $label") {
            matchingRow shouldBe defined
          }

          matchingRow.get
        }

        def assertChangeLink(label: String, expectedUrl: String): Unit = {
          val links = summaryRow(label).select(".govuk-summary-list__actions a")
          links.size() shouldBe 1
          links.first().attr("href") shouldBe expectedUrl
        }

        document.select("h1").text() shouldBe "Review and amend your submission"
        document.select(".govuk-caption-l").text() shouldBe s"Amending $submissionId"

        summaryRow("Movement Reference Number (MRN)").select(".govuk-summary-list__value").text() shouldBe
          "MRN Cannot be amended"
        summaryRow("Movement Reference Number (MRN)").select("a").isEmpty shouldBe true

        summaryRow("Declaration Unique Consignment Reference (DUCR)").select(".govuk-summary-list__value").text() shouldBe
          "DUCR Cannot be amended"
        summaryRow("Declaration Unique Consignment Reference (DUCR)").select("a").isEmpty shouldBe true

        summaryRow("Changes declared?").select(".govuk-summary-list__value").text() shouldBe "No"
        summaryRow("Are the goods exiting from anywhere other than Northern Ireland?")
          .select(".govuk-summary-list__value")
          .text() shouldBe "No"
        summaryRow("Do the goods have a Master Unique Consignment Reference (MUCR)?").select(".govuk-summary-list__value").text() shouldBe "Yes"
        summaryRow("Master Unique Consignment Reference (MUCR)").select(".govuk-summary-list__value").text() shouldBe "123"

        summaryRow("Where will the goods exit Northern Ireland?")
          .select(".govuk-summary-list__value")
          .text() shouldBe "Belfast GVMS Port (GBAUBELBELGVM)"

        assertChangeLink("Changes declared?", amendRoute.AmendAnyDiscrepanciesController.onPageLoad(CheckMode, submissionId).url)
        assertChangeLink(
          "Are the goods exiting from anywhere other than Northern Ireland?",
          amendRoute.AmendIsSplitExitController.onPageLoad(CheckMode, submissionId).url
        )
        assertChangeLink(
          "Do the goods have a Master Unique Consignment Reference (MUCR)?",
          amendRoute.AmendPartOfConsolidationController.onPageLoad(CheckMode, submissionId).url
        )
        assertChangeLink("Master Unique Consignment Reference (MUCR)", amendRoute.AmendEnterMucrController.onPageLoad(CheckMode, submissionId).url)

        assertChangeLink(
          "Are the goods exiting from anywhere other than Northern Ireland?",
          amendRoute.AmendIsSplitExitController.onPageLoad(CheckMode, submissionId).url
        )

        assertChangeLink(
          "Where will the goods exit Northern Ireland?",
          amendRoute.AmendGoodsLocationCodeController
            .onPageLoad(CheckMode, submissionId)
            .url
        )

        val discrepanciesLabel = messages(application)("anyDiscrepancies.checkYourAnswersLabel")
        summaryRow(discrepanciesLabel).select(".govuk-summary-list__value").text() shouldBe "No"

        document.select("form").attr("action") shouldBe
          amendRoute.AmendCYASubmissionController.onSubmit(NormalMode, submissionId).url
      }
    }
    "must redirect to Journey Recovery for a GET if no existing data is found" in {
      val mockAuthConnector = mock[uk.gov.hmrc.auth.core.AuthConnector]
      val enrolmentIdentifier = EnrolmentIdentifier("EORINumber", "some-eori")
      val enrolments = Enrolments(Set(uk.gov.hmrc.auth.core.Enrolment("HMRC-CUS-ORG", Seq(enrolmentIdentifier), "active")))

      when(mockAuthConnector.authorise[Option[Credentials] ~ Option[String] ~ Enrolments](any(), any())(any(), any()))
        .thenReturn(Future.successful(new ~(new ~(Some(Credentials(testAuthorityId, "government-gateway")), Some(testGroupId)), enrolments)))

      val application = applicationBuilder(userAnswers = None)
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, amendRoute.AmendCYASubmissionController.onPageLoad(NormalMode, "submissionId").url)
          .withSession(SessionKeys.sessionId -> "some-session-id")

        val result = route(application, request).value
        status(result) shouldBe SEE_OTHER
        redirectLocation(result).value shouldBe
          problemRoute.JourneyRecoveryController.onPageLoad().url
      }
    }
  }
}
