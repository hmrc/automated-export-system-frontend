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

import play.api.data.{Field, FormError}
import uk.gov.hmrc.automatedexportsystemfrontend.forms.Constants.{ducrMinLength, ducrRegex}
import uk.gov.hmrc.automatedexportsystemfrontend.forms.behaviours.{IntFieldBehaviours, StringFieldBehaviours}
import uk.gov.hmrc.automatedexportsystemfrontend.forms.create.DiscrepancyGoodsFormProvider
import uk.gov.hmrc.automatedexportsystemfrontend.models.GoodsDetails

class DiscrepancyGoodsFormProviderSpec extends StringFieldBehaviours with IntFieldBehaviours {

  val form = new DiscrepancyGoodsFormProvider()()

  private val validData: Map[String, String] =
    Map("declarationGoodsItemNumber" -> "123", "declarationUniqueConsignmentReference" -> "5GB000000000000-12345")

  "the form as a whole" - {

    "must bind to GoodsDetails when all fields are valid" in {
      val result = form.bind(validData)

      result.errors mustBe empty
      result.value.value mustBe GoodsDetails(123, Some("5GB000000000000-12345"))
    }

    "must bind with No DUCR" in {

      val result = form.bind(validData - "declarationUniqueConsignmentReference")

      result.errors mustBe empty
      result.value.value mustBe GoodsDetails(123, None)
    }

    "must require the goods item number when the form is empty" in {
      val result = form.bind(Map.empty[String, String])
      result.errors.map(e => e.key -> e.message) mustBe Seq("declarationGoodsItemNumber" -> "discrepancyGoods.error.goodsItemNumber.required")
    }

    "must require the goods item number when only the DUCR is entered" in {
      val result = form.bind(Map("declarationUniqueConsignmentReference" -> "5GB000000000000-12345"))

      result.errors.map(_.message) must contain("discrepancyGoods.error.goodsItemNumber.required")
    }

    "must fill the form" in {
      val filled = form.fill(GoodsDetails(123, Some("5GB000000000000-12345")))

      filled.data mustBe validData
    }
  }

  ".declarationGoodsItemNumber" - {
    val fieldName = "declarationGoodsItemNumber"
    val requiredKey = "discrepancyGoods.error.goodsItemNumber.required"
    val lengthKey = "discrepancyGoods.error.goodsItemNumber.length"
    val maxLength = 999

    behave like mandatoryField(form, fieldName, FormError(fieldName, requiredKey))
    behave like intFieldWithMaximum(form, fieldName, maxLength, FormError(fieldName, lengthKey, Seq(maxLength)))

    "must not bind a negative number" in {
      form.bind(validData.updated(fieldName, "-1")).errors.map(_.message) must contain(lengthKey)
    }
  }

  ".declarationUniqueConsignmentReference" - {

    val fieldName = "declarationUniqueConsignmentReference"
    val optionalKey = "discrepancyGoods.error.declarationUniqueConsignmentReference.optional"
    val lengthKey = "discrepancyGoods.error.declarationUniqueConsignmentReference.length"
    val invalidKey = "discrepancyGoods.error.declarationUniqueConsignmentReference.invalid"
    val maxLength = 35

    behave like fieldThatBindsValidData(form, fieldName, ducrGen)

    behave like fieldWithMaxLength(form, fieldName, maxLength = maxLength, lengthError = FormError(fieldName, lengthKey, Seq(maxLength)))

    "bind successfully when no ducr value is provided" in {
      val result = form.bind(validData.updated(fieldName, ""))

      result.errors mustBe empty
      result.value.value.declarationUniqueConsignmentReference mustBe None
    }

    "must not bind invalid data" in {

      val invalidValues: Seq[String] = Seq("abc123!!", "abc??123")

      val expectedError = FormError(fieldName, invalidKey, Seq(ducrRegex))

      invalidValues.foreach { invalidValue =>
        val result: Field = form.bind(Map(fieldName -> invalidValue)).apply(fieldName)
        result.errors must contain(expectedError)
      }
    }

    "not bind when only spaces are entered, prompting an optional ducr error" in {
      val result = form.bind(validData.updated(fieldName, " "))

      result.errors must contain(FormError(fieldName, optionalKey))
    }

    "must not bind a DUCR shorter than the minimum length" in {
      val shortValue = "A" * (ducrMinLength - 1)
      form.bind(validData.updated(fieldName, shortValue)).errors must contain(
        FormError(fieldName, "discrepancyGoods.error.declarationUniqueConsignmentReference.length", Seq(ducrMinLength))
      )
    }

    "must bind a DUCR at the minimum length when it matches the format" in {
      form.bind(validData.updated(fieldName, "C:ABC123")).errors mustBe empty
    }
  }
}
