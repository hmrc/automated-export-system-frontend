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

import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.when
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.auth.core.Enrolments
import uk.gov.hmrc.auth.core.retrieve.{~, Credentials}
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes as happyRoute
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.problem.routes as problemRoute
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.TestFixture.{testAuthorityId, testGroupId}
import uk.gov.hmrc.automatedexportsystemfrontend.models.{ContainerDetails, GoodsDetails, GoodsMeasure, TransportAcrossBorderDetails}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.*
import uk.gov.hmrc.automatedexportsystemfrontend.services.CodeListService
import uk.gov.hmrc.http.{HeaderCarrier, SessionKeys}

import scala.concurrent.Future

class CYASubmissionControllerSpec extends SpecBase {

  "CYASubmissionController" - {

    "must return OK and the correct view for a GET with no discrepancies present" - {
      "when ducr provided" in {
        val mockAuthConnector = mock[uk.gov.hmrc.auth.core.AuthConnector]
        val mockCodeListService = mock[CodeListService]
        val enrolmentIdentifier = uk.gov.hmrc.auth.core.EnrolmentIdentifier("EORINumber", "some-eori")
        val enrolments = Enrolments(Set(uk.gov.hmrc.auth.core.Enrolment("HMRC-CUS-ORG", Seq(enrolmentIdentifier), "active")))

        when(mockAuthConnector.authorise[Option[Credentials] ~ Option[String] ~ Enrolments](any(), any())(any(), any()))
          .thenReturn(Future.successful(new ~(new ~(Some(Credentials(testAuthorityId, "government-gateway")), Some(testGroupId)), enrolments)))

        when(mockCodeListService.getTransportModeDescription(eqTo[Option[String]](None))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(None))

        when(mockCodeListService.getTransportMeansDescription(eqTo[Option[String]](None))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(None))

        when(mockCodeListService.getNationalityDescription(eqTo[Option[String]](None))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(None))

        when(mockCodeListService.getGoodsLocationDescription(eqTo[Option[String]](Some("GBAUBELBELGVM")))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(Some("Belfast GVMS Port")))

        val userAnswers = emptyUserAnswers
          .set(EnterMrnPage, "MRN")
          .get
          .set(DucrYesNoPage, true)
          .get
          .set(EnterDucrPage, "ducrReference")
          .get
          .set(PartOfConsolidationPage, true)
          .get
          .set(EnterMucrPage, "123")
          .get
          .set(AnyDiscrepanciesPage, false)
          .get
          .set(GoodsLocationCodePage, "GBAUBELBELGVM")
          .get

        val application = applicationBuilder(userAnswers = Some(userAnswers))
          .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector), bind[CodeListService].toInstance(mockCodeListService))
          .build()

        running(application) {
          val request = FakeRequest(GET, happyRoute.CYASubmissionController.onPageLoad().url)
            .withSession(SessionKeys.sessionId -> "some-session-id")
          val result = route(application, request).value

          status(result) shouldBe OK
          val body = contentAsString(result)
          body should include("Export declaration")
          body should include("Movement Reference Number (MRN)")
          body should include("Do the goods have a Declaration Unique Consignment Reference (DUCR)?")
          body should include("Declaration Unique Consignment Reference (DUCR)")
          body should include("ducrReference")
          body should include("Do the goods have a Master Unique Consignment Reference (MUCR)?")
          body should include("Master Unique Consignment Reference (MUCR)?")
          body should include("123")
          body should include("Changes declared?")
          body should include("Location of goods")
          body should include("Where will the goods exit Northern Ireland?")
          body should include("Belfast GVMS Port (GBAUBELBELGVM)")
          body should not include "Details of changes"
          body should not include "Is the Economic Operations Registration and Identification (EORI) number correct?"
          body should not include "EORI number"
          body should not include "eoriNumber"
          body should not include "Unique trader reference number"
          body should not include "utr"
        }
      }

      "when no ducr provided, existing eori correct and provided utr" in {
        val mockAuthConnector = mock[uk.gov.hmrc.auth.core.AuthConnector]
        val mockCodeListService = mock[CodeListService]
        val enrolmentIdentifier = uk.gov.hmrc.auth.core.EnrolmentIdentifier("EORINumber", "some-eori")
        val enrolments = Enrolments(Set(uk.gov.hmrc.auth.core.Enrolment("HMRC-CUS-ORG", Seq(enrolmentIdentifier), "active")))

        when(mockAuthConnector.authorise[Option[Credentials] ~ Option[String] ~ Enrolments](any(), any())(any(), any()))
          .thenReturn(Future.successful(new ~(new ~(Some(Credentials(testAuthorityId, "government-gateway")), Some(testGroupId)), enrolments)))

        when(mockCodeListService.getTransportModeDescription(eqTo[Option[String]](None))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(None))

        when(mockCodeListService.getTransportMeansDescription(eqTo[Option[String]](None))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(None))

        when(mockCodeListService.getNationalityDescription(eqTo[Option[String]](None))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(None))

        when(mockCodeListService.getGoodsLocationDescription(eqTo[Option[String]](Some("GBAUBELBELGVM")))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(Some("Belfast GVMS Port")))

        val userAnswers = emptyUserAnswers
          .set(EnterMrnPage, "MRN")
          .get
          .set(IsSplitExitPage, false)
          .get
          .set(DucrYesNoPage, false)
          .get
          .set(EoriConfirmationYesNoPage, true)
          .get
          .set(UniqueTraderReferencePage, "utr")
          .get
          .set(PartOfConsolidationPage, true)
          .get
          .set(EnterMucrPage, "123")
          .get
          .set(AnyDiscrepanciesPage, false)
          .get
          .set(GoodsLocationCodePage, "GBAUBELBELGVM")
          .get

        val application = applicationBuilder(userAnswers = Some(userAnswers))
          .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector), bind[CodeListService].toInstance(mockCodeListService))
          .build()

        running(application) {
          val request = FakeRequest(GET, happyRoute.CYASubmissionController.onPageLoad().url)
            .withSession(SessionKeys.sessionId -> "some-session-id")
          val result = route(application, request).value

          status(result) shouldBe OK
          val body = contentAsString(result)
          body should include("Export declaration")
          body should include("Movement Reference Number (MRN)")
//          body should include("Will any part of these goods exit from anywhere other than Northern Ireland?") TEMPORARY COMMENT, TODO revisit
          body should include("Do the goods have a Declaration Unique Consignment Reference (DUCR)?")
          body should include("Is the Economic Operations Registration and Identification (EORI) number correct?")
          body should include("Unique trader reference number")
          body should include("utr")
          body should include("Do the goods have a Master Unique Consignment Reference (MUCR)?")
          body should include("Master Unique Consignment Reference (MUCR)?")
          body should include("123")
          body should include("Changes declared?")
          body should include("Location of goods")
          body should include("Where will the goods exit Northern Ireland?")
          body should include("Belfast GVMS Port (GBAUBELBELGVM)")
          body should not include "Details of changes"
          body should include("EORI number")
          body should include("some-eori")
        }
      }

      "when no ducr provided, existing eori is incorrect" in {
        val mockAuthConnector = mock[uk.gov.hmrc.auth.core.AuthConnector]
        val mockCodeListService = mock[CodeListService]
        val enrolmentIdentifier = uk.gov.hmrc.auth.core.EnrolmentIdentifier("EORINumber", "some-eori")
        val enrolments = Enrolments(Set(uk.gov.hmrc.auth.core.Enrolment("HMRC-CUS-ORG", Seq(enrolmentIdentifier), "active")))

        when(mockAuthConnector.authorise[Option[Credentials] ~ Option[String] ~ Enrolments](any(), any())(any(), any()))
          .thenReturn(Future.successful(new ~(new ~(Some(Credentials(testAuthorityId, "government-gateway")), Some(testGroupId)), enrolments)))

        when(mockCodeListService.getTransportModeDescription(eqTo[Option[String]](None))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(None))

        when(mockCodeListService.getTransportMeansDescription(eqTo[Option[String]](None))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(None))

        when(mockCodeListService.getNationalityDescription(eqTo[Option[String]](None))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(None))

        when(mockCodeListService.getGoodsLocationDescription(eqTo[Option[String]](Some("GBAUBELBELGVM")))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(Some("Belfast GVMS Port")))

        val userAnswers = emptyUserAnswers
          .set(EnterMrnPage, "MRN")
          .get
          .set(DucrYesNoPage, false)
          .get
          .set(IsSplitExitPage, false)
          .get
          .set(EoriConfirmationYesNoPage, false)
          .get
          .set(EnterEoriPage, "GB12345678")
          .get
          .set(UniqueTraderReferencePage, "utr")
          .get
          .set(PartOfConsolidationPage, true)
          .get
          .set(EnterMucrPage, "123")
          .get
          .set(AnyDiscrepanciesPage, false)
          .get
          .set(GoodsLocationCodePage, "GBAUBELBELGVM")
          .get

        val application = applicationBuilder(userAnswers = Some(userAnswers))
          .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector), bind[CodeListService].toInstance(mockCodeListService))
          .build()

        running(application) {
          val request = FakeRequest(GET, happyRoute.CYASubmissionController.onPageLoad().url)
            .withSession(SessionKeys.sessionId -> "some-session-id")
          val result = route(application, request).value

          status(result) shouldBe OK
          val body = contentAsString(result)
          body should include("Export declaration")
          body should include("Movement Reference Number (MRN)")
          body should include("Do the goods have a Declaration Unique Consignment Reference (DUCR)?")
          body should include("Is the Economic Operations Registration and Identification (EORI) number correct?")
          body should include("EORI number")
          body should include("GB12345678")
          body should include("Unique trader reference number")
          body should include("utr")
          body should include("Do the goods have a Master Unique Consignment Reference (MUCR)?")
          body should include("Master Unique Consignment Reference (MUCR)?")
          body should include("123")
          body should include("Location of goods")
          body should include("Where will the goods exit Northern Ireland?")
          body should include("Belfast GVMS Port (GBAUBELBELGVM)")
          body should include("Changes declared?")
          body should not include "Details of changes"
        }
      }

      "must return OK and the correct view for a GET with discrepancies present" in {
        val mockAuthConnector = mock[uk.gov.hmrc.auth.core.AuthConnector]
        val mockCodeListService = mock[CodeListService]
        val enrolmentIdentifier = uk.gov.hmrc.auth.core.EnrolmentIdentifier("EORINumber", "some-eori")
        val enrolments = Enrolments(Set(uk.gov.hmrc.auth.core.Enrolment("HMRC-CUS-ORG", Seq(enrolmentIdentifier), "active")))

        when(mockAuthConnector.authorise[Option[Credentials] ~ Option[String] ~ Enrolments](any(), any())(any(), any()))
          .thenReturn(Future.successful(new ~(new ~(Some(Credentials(testAuthorityId, "government-gateway")), Some(testGroupId)), enrolments)))

        when(mockCodeListService.getTransportModeDescription(eqTo[Option[String]](Some("1")))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(Some("Sea transport")))

        when(mockCodeListService.getTransportMeansDescription(eqTo[Option[String]](Some("10")))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(Some("IMO Ship Identification Number")))

        when(mockCodeListService.getNationalityDescription(eqTo[Option[String]](Some("GB")))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(Some("United Kingdom")))

        when(mockCodeListService.getGoodsLocationDescription(eqTo[Option[String]](Some("GBAUBELBELGVM")))(using any[HeaderCarrier]()))
          .thenReturn(Future.successful(Some("Belfast GVMS Port")))

        val userAnswers = emptyUserAnswers
          .set(EnterMrnPage, "MRN")
          .get
          .set(IsSplitExitPage, false)
          .get
          .set(EnterDucrPage, "DUCR")
          .get
          .set(PartOfConsolidationPage, false)
          .get
          .set(AnyDiscrepanciesPage, true)
          .get
          .set(GoodsLocationCodePage, "GBAUBELBELGVM")
          .get
          .set(DiscrepancyConsignmentPage, "1")
          .get
          .set(DiscrepancyTransportPage(1), ContainerDetails(Some("containerId123"), Some(99)))
          .get
          .set(DiscrepancyTransportMeansPage, TransportAcrossBorderDetails(Some("10"), Some("transportIdNumber"), Some("GB")))
          .get
          .set(DiscrepancyGoodsPage(1), GoodsDetails(123, Some("2GB647298735290-S569")))
          .get
          .set(DiscrepancyGoodsMeasurePage(1), GoodsMeasure("123", "100"))
          .get

        val application = applicationBuilder(userAnswers = Some(userAnswers))
          .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector), bind[CodeListService].toInstance(mockCodeListService))
          .build()

        running(application) {
          val request = FakeRequest(GET, happyRoute.CYASubmissionController.onPageLoad().url)
            .withSession(SessionKeys.sessionId -> "some-session-id")
          val result = route(application, request).value

          status(result) shouldBe OK
          val body = contentAsString(result)
          body should include("Export declaration")
          body should include("Movement Reference Number (MRN)")
          body should include("Are the goods exiting from anywhere other than Northern Ireland?")
          body should include("Declaration Unique Consignment Reference (DUCR)")
          body should include("123")
          body should include("Do the goods have a Master Unique Consignment Reference (MUCR)?")
          body should include("Changes declared?")
          body should include("Location of goods")
          body should include("Where will the goods exit Northern Ireland?")
          body should include("Belfast GVMS Port (GBAUBELBELGVM)")
          body should include("Details of changes")
          body should include("How will the goods cross the border?")
          body should include("Sea transport")
          body should include("Container identification number")
          body should include("containerId123")
          body should include("Number of seals")
          body should include("99")
          body should include("Type of transport")
          body should include("IMO Ship Identification Number")
          body should include("Transport ID number")
          body should include("transportIdNumber")
          body should include("Country of registration")
          body should include("United Kingdom")
          body should include("Goods items")
          body should include("Goods item 1")
          body should include("123")
          body should include("How will the goods cross the border?")
          body should include("Sea transport")
        }
      }

      "must redirect to Journey Recovery for a GET if no existing data is found" in {
        val mockAuthConnector = mock[uk.gov.hmrc.auth.core.AuthConnector]
        val enrolmentIdentifier = uk.gov.hmrc.auth.core.EnrolmentIdentifier("EORINumber", "some-eori")
        val enrolments = Enrolments(Set(uk.gov.hmrc.auth.core.Enrolment("HMRC-CUS-ORG", Seq(enrolmentIdentifier), "active")))

        when(mockAuthConnector.authorise[Option[Credentials] ~ Option[String] ~ Enrolments](any(), any())(any(), any()))
          .thenReturn(Future.successful(new ~(new ~(Some(Credentials(testAuthorityId, "government-gateway")), Some(testGroupId)), enrolments)))

        val application = applicationBuilder(userAnswers = None)
          .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
          .build()

        running(application) {
          val request = FakeRequest(GET, happyRoute.CYASubmissionController.onPageLoad().url)
          val result = route(application, request).value

          status(result) shouldBe SEE_OTHER
          redirectLocation(result).value shouldBe problemRoute.JourneyRecoveryController.onPageLoad().url
        }
      }
    }
  }
}
