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

import play.api.data.FormError
import uk.gov.hmrc.automatedexportsystemfrontend.forms.Constants.{grossMassRegex, massDigitsRegex, netMassRegex}
import uk.gov.hmrc.automatedexportsystemfrontend.forms.behaviours.StringFieldBehaviours
import uk.gov.hmrc.automatedexportsystemfrontend.models.GoodsMeasure

class DiscrepancyGoodsMeasureFormProviderSpec extends StringFieldBehaviours {

  val form = new DiscrepancyGoodsMeasureFormProvider()()

  private val validData: Map[String, String] = Map("grossMass" -> "20", "netMass" -> "10")

  "the form as a whole" - {

    "must bind to GoodsMeasure when both masses are valid" in {
      val result = form.bind(validData)

      result.errors mustBe empty
      result.value.value mustBe GoodsMeasure("20", "10")
    }

    "must require both masses when the form is empty" in {
      val result = form.bind(Map.empty[String, String])

      result.errors.map(e => e.key -> e.message) must contain allOf (
        "grossMass" -> "discrepancyGoods.error.grossMass.required",
        "netMass" -> "discrepancyGoods.error.netMass.required"
      )
    }

    "must require both masses when both are blank" in {
      form.bind(Map("grossMass" -> "", "netMass" -> "")).errors.size mustBe 2
    }

    "must fill the form" in {
      form.fill(GoodsMeasure("20", "10")).data mustBe validData
    }
  }

  private def massField(fieldName: String, errorField: String, regex: String): Unit = {
    val requiredKey = s"discrepancyGoods.error.$errorField.required"
    val lengthKey = s"discrepancyGoods.error.$errorField.length"
    val invalidKey = s"discrepancyGoods.error.$errorField.invalid"
    val maxLength = 16

    behave like fieldThatBindsValidData(form, fieldName, validWeight(maxLength))

    behave like mandatoryField(form, fieldName, FormError(fieldName, requiredKey))

    "must be required when the field is blank but the other is entered" in {
      form.bind(validData.updated(fieldName, "")).apply(fieldName).errors mustBe Seq(FormError(fieldName, requiredKey))
    }

    "must be required when the field is missing but the other is entered" in {
      form.bind(validData - fieldName).apply(fieldName).errors mustBe Seq(FormError(fieldName, requiredKey))
    }

    "must reject more than 16 digits" in {
      Seq("12345678901234567", "1111111111111111.111").foreach { v =>
        form.bind(validData.updated(fieldName, v)).apply(fieldName).errors mustBe Seq(FormError(fieldName, lengthKey, Seq(massDigitsRegex)))
      }
    }

    "must not bind invalid data" in {
      val expectedError = FormError(fieldName, invalidKey, Seq(regex))

      Seq("abc123!", "abc?123", "1.1234567", "-1").foreach { invalidValue =>
        form.bind(Map(fieldName -> invalidValue)).apply(fieldName).errors must contain(expectedError)
      }
    }

  }

  ".grossMass" - massField("grossMass", "grossMass", grossMassRegex)

  ".netMass" - massField("netMass", "netMass", netMassRegex)
}
