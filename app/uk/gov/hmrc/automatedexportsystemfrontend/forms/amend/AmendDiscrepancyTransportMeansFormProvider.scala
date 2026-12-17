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

package uk.gov.hmrc.automatedexportsystemfrontend.forms.amend

import play.api.data.Form
import play.api.data.Forms.*
import uk.gov.hmrc.automatedexportsystemfrontend.forms.Constants.identificationNumberRegex
import uk.gov.hmrc.automatedexportsystemfrontend.forms.mappings.Mappings
import uk.gov.hmrc.automatedexportsystemfrontend.models.TransportAcrossBorderDetails
import uk.gov.hmrc.automatedexportsystemfrontend.models.codelists.CodeListEntry

import javax.inject.Inject

class AmendDiscrepancyTransportMeansFormProvider @Inject() extends Mappings {

  def apply(entries: Seq[CodeListEntry], nationalities: Seq[CodeListEntry]): Form[TransportAcrossBorderDetails] = {
    val validCodes = entries.map(_.key).toSet
    val validNationalityCodes = nationalities.map(_.key).toSet

    Form(
      mapping(
        "transportType" -> optional(
          text()
            .verifying("discrepancyTransportMeans.error.transportType.invalid", validCodes.contains)
        ),
        "transportIdNumber" -> optional(
          text()
            .verifying(
              firstError(
                maxLength(35, "discrepancyTransportMeans.error.transportIdNumber.length"),
                regexp(identificationNumberRegex, "discrepancyTransportMeans.error.transportIdNumber.invalid")
              )
            )
        ),
        "countryOfRegistration" -> optional(
          text()
            .verifying("discrepancyTransportMeans.error.countryOfRegistration.invalid", validNationalityCodes.contains)
        )
      )(TransportAcrossBorderDetails.apply)(details => Some((details.transportType, details.transportIdNumber, details.countryOfRegistration)))
    )
  }
}
