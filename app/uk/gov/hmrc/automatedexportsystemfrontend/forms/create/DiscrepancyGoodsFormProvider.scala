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

import play.api.data.Form
import play.api.data.Forms.*
import uk.gov.hmrc.automatedexportsystemfrontend.forms.Constants.*
import uk.gov.hmrc.automatedexportsystemfrontend.forms.mappings.Mappings
import uk.gov.hmrc.automatedexportsystemfrontend.models.GoodsDetails

import javax.inject.Inject

class DiscrepancyGoodsFormProvider @Inject() extends Mappings {

  def apply(): Form[GoodsDetails] = Form(
    mapping(
      "declarationGoodsItemNumber" -> int(
        "discrepancyGoods.error.goodsItemNumber.required",
        "discrepancyGoods.error.goodsItemNumber.length",
        "discrepancyGoods.error.goodsItemNumber.length"
      )
        .verifying(
          minimumValue(0, "discrepancyGoods.error.goodsItemNumber.length"),
          maximumValue(goodsItemNumberMaxValue, "discrepancyGoods.error.goodsItemNumber.length")
        ),
      "declarationUniqueConsignmentReference" -> optional(
        text("discrepancyGoods.error.declarationUniqueConsignmentReference.optional").verifying(
          firstError(
            minLength(ducrMinLength, "discrepancyGoods.error.declarationUniqueConsignmentReference.length"),
            maxLength(ducrMaxLength, "discrepancyGoods.error.declarationUniqueConsignmentReference.length"),
            regexp(ducrRegex, "discrepancyGoods.error.declarationUniqueConsignmentReference.invalid")
          )
        )
      )
    )(GoodsDetails.apply)(x => Some((x.declarationGoodsItemNumber, x.declarationUniqueConsignmentReference)))
  )
}
