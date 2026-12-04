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
import uk.gov.hmrc.automatedexportsystemfrontend.forms.mappings.Mappings
import uk.gov.hmrc.automatedexportsystemfrontend.models.ModeOfTransportAtBorder
import uk.gov.hmrc.automatedexportsystemfrontend.models.codelists.CodeListEntry

import javax.inject.Inject

class AmendDiscrepancyConsignmentFormProvider @Inject() extends Mappings {

  /*def apply(): Form[ModeOfTransportAtBorder] =
    Form("value" -> enumerable[ModeOfTransportAtBorder]("discrepancyConsignment.error.required"))*/

  def forCodeList(entries: Seq[CodeListEntry]): Form[String] = {
    val allowedCodes = entries.map(_.key).toSet

    Form(
      "value" -> text("discrepancyConsignment.error.required")
        .verifying("discrepancyConsignment.error.invalid", code => allowedCodes.contains(code))
    )
  }

  def withoutCodeList(): Form[String] = {
    val allowedCodes = Set("1", "2", "3", "4")

    Form(
      "value" -> text("discrepancyConsignment.error.required")
        .verifying("discrepancyConsignment.error.invalid", code => allowedCodes.contains(code))
    )
  }
}
