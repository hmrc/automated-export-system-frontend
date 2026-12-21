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

import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.models.UserAnswers
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.*

import java.time.{Clock, Instant, ZoneOffset}

class DucrResolverSpec extends SpecBase {

  private val fixedClock = Clock.fixed(Instant.parse("2026-12-18T10:00:00Z"), ZoneOffset.UTC)

  private val ducr = "6XI12345678901212345678901234567"
  private val existingEori = "GB123456789012"
  private val newEori = "XI210987654321"
  private val utr = "1a2b3c4d5e6f7g8h9"

  private def resolve(userAnswers: UserAnswers, clock: Clock = fixedClock): Option[String] =
    DucrResolver.resolve(userAnswers, existingEori, clock)

  "DucrResolver" - {
    "must return ducr when present" in {
      val userAnswers = emptyUserAnswers
        .set(DucrYesNoPage, true)
        .success
        .value
        .set(EnterDucrPage, ducr)
        .success
        .value

      resolve(userAnswers) shouldBe Some(ducr)
    }

    "must return None if ducr is missing" in {
      val userAnswers = emptyUserAnswers
        .set(DucrYesNoPage, true)
        .success
        .value

      resolve(userAnswers) shouldBe None
    }

    "must construct the ducr using existing eori when correct along with provided utr" in {
      val userAnswers = emptyUserAnswers
        .set(DucrYesNoPage, false)
        .success
        .value
        .set(EoriConfirmationYesNoPage, true)
        .success
        .value
        .set(UniqueTraderReferencePage, utr)
        .success
        .value

      resolve(userAnswers) shouldBe Some("6GB1234567890121A2B3C4D5E6F7G8H9")
    }

    "when existing eori is incorrect" - {
      "must construct the ducr using provided eori and utr" in {
        val userAnswers = emptyUserAnswers
          .set(DucrYesNoPage, false)
          .success
          .value
          .set(EoriConfirmationYesNoPage, false)
          .success
          .value
          .set(EnterEoriPage, newEori)
          .success
          .value
          .set(UniqueTraderReferencePage, utr)
          .success
          .value

        resolve(userAnswers) shouldBe Some("6XI2109876543211A2B3C4D5E6F7G8H9")
      }

      "must return None when eori is missing" in {
        val userAnswers = emptyUserAnswers
          .set(DucrYesNoPage, false)
          .success
          .value
          .set(EoriConfirmationYesNoPage, false)
          .success
          .value
          .set(UniqueTraderReferencePage, utr)
          .success
          .value

        resolve(userAnswers) shouldBe None
      }

      "must return None when utr is missing" in {
        val userAnswers = emptyUserAnswers
          .set(DucrYesNoPage, false)
          .success
          .value
          .set(EoriConfirmationYesNoPage, false)
          .success
          .value
          .set(EnterEoriPage, newEori)
          .success
          .value

        resolve(userAnswers) shouldBe None
      }
    }

    "when required YesNo pages are missing" - {
      "must return None when DucrYesNoPage is unanswered" in {
        resolve(emptyUserAnswers) shouldBe None
      }

      "must return None when EoriConfirmationYesNo is unanswered" in {
        val userAnswers = emptyUserAnswers
          .set(DucrYesNoPage, false)
          .success
          .value
          .set(UniqueTraderReferencePage, utr)
          .success
          .value

        resolve(userAnswers) shouldBe None
      }

      "must retain leading zero when the last digit of the year ends in zero" in {
        val clock2030 = Clock.fixed(Instant.parse("2030-01-01T00:00:00Z"), ZoneOffset.UTC)
        val userAnswers = emptyUserAnswers
          .set(DucrYesNoPage, false)
          .success
          .value
          .set(EoriConfirmationYesNoPage, false)
          .success
          .value
          .set(EnterEoriPage, newEori)
          .success
          .value
          .set(UniqueTraderReferencePage, utr)
          .success
          .value

        resolve(userAnswers, clock2030) shouldBe Some("0XI2109876543211A2B3C4D5E6F7G8H9")
      }
    }
  }
}
