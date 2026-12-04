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

import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.auth.core.Enrolments
import uk.gov.hmrc.auth.core.retrieve.{~, Credentials}
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.routes as mainRoute
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.submission.routes as submissionRoute
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.TestFixture.{testAuthorityId, testGroupId}
import uk.gov.hmrc.http.SessionKeys

import scala.concurrent.Future

class StandardSubmissionConfirmationControllerSpec extends SpecBase {

  "StandardSubmissionConfirmation Controller" - {

    "must return OK and the correct view for a GET" in {
      val mockAuthConnector = mock[uk.gov.hmrc.auth.core.AuthConnector]
      val enrolmentIdentifier = uk.gov.hmrc.auth.core.EnrolmentIdentifier("EORINumber", "some-eori")
      val enrolments = Enrolments(Set(uk.gov.hmrc.auth.core.Enrolment("HMRC-CUS-ORG", Seq(enrolmentIdentifier), "active")))

      when(mockAuthConnector.authorise[Option[Credentials] ~ Option[String] ~ Enrolments](any(), any())(any(), any()))
        .thenReturn(Future.successful(new ~(new ~(Some(Credentials(testAuthorityId, "government-gateway")), Some(testGroupId)), enrolments)))

      val application = applicationBuilder(userAnswers = None)
        .overrides(bind[uk.gov.hmrc.auth.core.AuthConnector].toInstance(mockAuthConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, routes.StandardSubmissionConfirmationController.onPageLoad().url)
          .withSession(SessionKeys.sessionId -> "some-session-id")
          .withFlash("mrn" -> "mrnReference")
          .withFlash("ducr" -> "ducrReference")

        val result = route(application, request).value

        status(result) shouldBe OK
        val body = contentAsString(result)

        body should include("IE507(a) notification received")
        body should include("Movement Reference Number (MRN):")
        body should include("""<strong>mrnReference</strong>""")
        body should include("What happens next")
        body should include(
          "We have sent your IE507(a) notification to the Customs Declaration Service for validation. This can take up to 15 minutes."
        )
        body should include("""Your Declaration Unique Consignment Reference (DUCR) is <strong>ducrReference</strong>.""")
        body should include(
          "Keep a note of this reference number. You’ll need to enter it in the Goods Vehicle Movement Services (GVMS) before your goods arrive at the port."
        )
        body should include("Check your submission status and reference numbers")
        body should include(s"""href="${submissionRoute.ViewSubmissionsController.onPageLoad().url}"""")
        body should include("Making any changes")
        body should include(
          "You cannot make changes to an existing submission. To make a change, cancel the IE507(a) and submit a new one within 28 days."
        )
        body should include("Submit another IE507(a) notification")
        body should include(s"""href="${mainRoute.IndexController.onPageLoad().url}"""")
      }
    }
  }
}
