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
import uk.gov.hmrc.automatedexportsystemfrontend.forms.Constants.identificationNumberRegex
import uk.gov.hmrc.automatedexportsystemfrontend.forms.behaviours.StringFieldBehaviours
import uk.gov.hmrc.automatedexportsystemfrontend.forms.create.DiscrepancyTransportMeansFormProvider
import uk.gov.hmrc.automatedexportsystemfrontend.models.TransportAcrossBorderDetails
import play.api.libs.json.Json
import uk.gov.hmrc.automatedexportsystemfrontend.models.codelists.CodeListEntry

class DiscrepancyTransportMeansFormProviderSpec extends StringFieldBehaviours {

  private val transportMeans = Seq(
    CodeListEntry("10", "IMO Ship Identification Number", Json.obj()),
    CodeListEntry("11", "Name of the sea-going vessel", Json.obj()),
    CodeListEntry("21", "Train Number", Json.obj()),
    CodeListEntry("30", "Registration Number of the Road Vehicle", Json.obj()),
    CodeListEntry("40", "IATA flight number", Json.obj()),
    CodeListEntry("41", "Registration Number of the Aircraft", Json.obj()),
    CodeListEntry("80", "European Vessel Identification Number (ENI Code)", Json.obj()),
    CodeListEntry("81", "Name of the inland waterways vessel", Json.obj())
  )

  private val nationalities = Seq(
    CodeListEntry("GB", "United Kingdom", Json.obj()),
    CodeListEntry("FR", "France", Json.obj()),
    CodeListEntry("CI", "Côte d'Ivoire", Json.obj())
  )

  val form =
    new DiscrepancyTransportMeansFormProvider()(transportMeans, nationalities)

  ".transportType" - {

    val fieldName = "transportType"
    val invalidKey =
      "discrepancyTransportMeans.error.transportType.invalid"

    "must accept every code returned by the codelist" in {
      transportMeans.foreach { entry =>
        form.bind(Map(fieldName -> entry.key)).value mustBe
          Some(TransportAcrossBorderDetails(Some(entry.key), None, None))
      }
    }

    "must reject an unknown code" in {
      val result =
        form.bind(Map(fieldName -> "99")).apply(fieldName)

      result.errors must contain(FormError(fieldName, invalidKey))
    }

    "must reject a description submitted instead of a code" in {
      val result =
        form
          .bind(Map(fieldName -> "IMO Ship Identification Number"))
          .apply(fieldName)

      result.errors must contain(FormError(fieldName, invalidKey))
    }

    "must accept a missing selection" in {
      form.bind(Map.empty[String, String]).value mustBe
        Some(TransportAcrossBorderDetails(None, None, None))
    }

    "must accept the empty default option" in {
      form.bind(Map(fieldName -> "")).value mustBe
        Some(TransportAcrossBorderDetails(None, None, None))
    }
  }
  ".transportIdNumber" - {

    val fieldName = "transportIdNumber"
    val lengthKey = "discrepancyTransportMeans.error.transportIdNumber.length"
    val invalidKey = "discrepancyTransportMeans.error.transportIdNumber.invalid"
    val maxLength = 35

    behave like fieldThatBindsValidData(form, fieldName, alphaNumStringsWithMaxLength(maxLength))

    behave like fieldWithMaxLength(form, fieldName, maxLength = maxLength, lengthError = FormError(fieldName, lengthKey, Seq(maxLength)))

    "must not bind invalid data" in {

      val invalidValues: Seq[String] = Seq(" abc123!", "abc ")

      val expectedError = FormError(fieldName, invalidKey, Seq(identificationNumberRegex))

      invalidValues.foreach { invalidValue =>
        val result: Field = form.bind(Map(fieldName -> invalidValue)).apply(fieldName)
        result.errors must contain(expectedError)
      }
    }
  }

  ".countryOfRegistration" - {

    val fieldName = "countryOfRegistration"
    val invalidKey =
      "discrepancyTransportMeans.error.countryOfRegistration.invalid"

    "must accept every code returned by the codelist" in {
      nationalities.foreach { entry =>
        form.bind(Map(fieldName -> entry.key)).value mustBe
          Some(TransportAcrossBorderDetails(None, None, Some(entry.key)))
      }
    }

    "must reject an unknown code" in {
      form.bind(Map(fieldName -> "ZZ")).apply(fieldName).errors must contain(FormError(fieldName, invalidKey))
    }

    "must reject a description submitted instead of a code" in {
      form.bind(Map(fieldName -> "United Kingdom")).apply(fieldName).errors must contain(FormError(fieldName, invalidKey))
    }

    "must accept a missing selection" in {
      form.bind(Map.empty[String, String]).value mustBe
        Some(TransportAcrossBorderDetails(None, None, None))
    }

    "must accept an empty selection" in {
      form.bind(Map(fieldName -> "")).value mustBe
        Some(TransportAcrossBorderDetails(None, None, None))
    }
  }

  "must bind missing fields as None" in {
    form.bind(Map.empty[String, String]).value mustBe
      Some(TransportAcrossBorderDetails(None, None, None))
  }

  "must bind blank fields as None" in {
    form.bind(Map("transportType" -> "", "transportIdNumber" -> "", "countryOfRegistration" -> "")).value mustBe Some(
      TransportAcrossBorderDetails(None, None, None)
    )
  }

  "must allow each field to be entered independently" in {
    val cases = Seq(
      Map("transportType" -> "10") ->
        TransportAcrossBorderDetails(Some("10"), None, None),
      Map("transportIdNumber" -> "SHIP123") ->
        TransportAcrossBorderDetails(None, Some("SHIP123"), None),
      Map("countryOfRegistration" -> "GB") ->
        TransportAcrossBorderDetails(None, None, Some("GB"))
    )

    cases.foreach { case (data, expected) =>
      form.bind(data).value mustBe Some(expected)
    }
  }
}
