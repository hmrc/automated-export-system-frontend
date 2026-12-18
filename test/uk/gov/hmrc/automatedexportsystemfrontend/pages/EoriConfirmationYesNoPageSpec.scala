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

package uk.gov.hmrc.automatedexportsystemfrontend.pages

import org.scalatest.matchers.must.Matchers.{mustBe, mustNot}
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.*

class EoriConfirmationYesNoPageSpec extends SpecBase {

  "EoriConfirmationYesNoPage" - {
    "cleanup" - {
      "when no is selected, keep EnterEoriPage answer" in {
        val userAnswers = emptyUserAnswers
          .set(EnterEoriPage, "EORI")
          .success
          .value

        val result = EoriConfirmationYesNoPage.cleanup(Some(false), userAnswers).success.value

        result.get(EnterEoriPage) mustBe defined
      }

      "when yes is selected, remove EnterEoriPage answer" in {
        val userAnswers = emptyUserAnswers
          .set(EnterEoriPage, "EORI")
          .success
          .value

        val result = EoriConfirmationYesNoPage.cleanup(Some(true), userAnswers).success.value

        result.get(EnterEoriPage) mustNot be(defined)
      }
    }
  }
}
