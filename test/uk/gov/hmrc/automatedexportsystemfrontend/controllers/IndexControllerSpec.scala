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
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.auth.core.Enrolments
import uk.gov.hmrc.auth.core.retrieve.{~, Credentials}
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.TestFixture.{testAuthorityId, testGroupId}
import uk.gov.hmrc.automatedexportsystemfrontend.views.html.IndexView
import uk.gov.hmrc.http.SessionKeys
import org.jsoup.Jsoup
import uk.gov.hmrc.automatedexportsystemfrontend.models.NormalMode

import scala.concurrent.Future

class IndexControllerSpec extends SpecBase {

  "Index Controller" - {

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
        val request = FakeRequest(GET, routes.IndexController.onPageLoad().url)
          .withSession(SessionKeys.sessionId -> "some-session-id")

        val result = route(application, request).value

        val view = application.injector.instanceOf[IndexView]

        status(result) shouldBe OK
        val body = contentAsString(result)

        val document = Jsoup.parse(body)

        document.select("h1").text() shouldBe
          "Submit an IE507(a) before goods exit Northern Ireland"

        body should include("Use this service to notify HMRC about indirect exports that will exit the UK through Northern Ireland.")
        body should include("You can also view or cancel your existing notifications.")
        body should include("Who this service is for")
        body should include("Before you start")
        document.select("h3").text() should include("You’ll need")
        body should include("Make sure you")

        val startButton = document.select("a.govuk-button--start")

        startButton.size() shouldBe 1
        startButton.text() shouldBe "Start now"
        startButton.attr("href") shouldBe
          routes.WhatDoYouWantToDoController.onPageLoad(NormalMode).url

        document.select("""a[href="https://www.gov.uk/eori"]""").size() shouldBe 1
      }
    }
  }
}
