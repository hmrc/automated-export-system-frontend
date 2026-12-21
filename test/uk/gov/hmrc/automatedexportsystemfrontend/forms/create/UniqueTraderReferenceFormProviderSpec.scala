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

package uk.gov.hmrc.automatedexportsystemfrontend.forms.create

import org.scalacheck.Gen
import play.api.data.{Field, FormError}
import uk.gov.hmrc.automatedexportsystemfrontend.forms.Constants.uniqueTraderReferenceRegex
import uk.gov.hmrc.automatedexportsystemfrontend.forms.behaviours.StringFieldBehaviours
import uk.gov.hmrc.automatedexportsystemfrontend.forms.create.UniqueTraderReferenceFormProvider

class UniqueTraderReferenceFormProviderSpec extends StringFieldBehaviours {

  val requiredKey = "uniqueTraderReference.error.required"
  val lengthKey = "uniqueTraderReference.error.length"
  val invalidKey = "uniqueTraderReference.error.invalid"
  val maxLength = 17
  val validValues: Seq[String] = Seq("12345678901234567", "1234567890ABCDEFG")

  val form = new UniqueTraderReferenceFormProvider()()

  ".value" - {

    val fieldName = "value"

    behave like fieldThatBindsValidData(form, fieldName, Gen.oneOf(validValues))

    behave like fieldWithMaxLength(form, fieldName, maxLength = maxLength, lengthError = FormError(fieldName, lengthKey, Seq(maxLength)))

    behave like mandatoryField(form, fieldName, requiredError = FormError(fieldName, requiredKey))

    "must not bind invalid data" in {

      val invalidValues: Seq[String] = Seq("!2345678901234567", "1234567890ABCDEF!")

      val expectedError = FormError(fieldName, invalidKey, Seq(uniqueTraderReferenceRegex))

      invalidValues.foreach { invalidValue =>
        val result: Field = form.bind(Map(fieldName -> invalidValue)).apply(fieldName)
        result.errors must contain(expectedError)
      }
    }
  }
}
