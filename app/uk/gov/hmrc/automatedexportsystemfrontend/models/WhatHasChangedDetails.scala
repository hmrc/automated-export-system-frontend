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

package uk.gov.hmrc.automatedexportsystemfrontend.models

import play.api.libs.json.*
//TODO: When Amend feature is implemented this model needs to be replaced by GoodsDetails and GoodsMeasure, leaving it in for amend code to compile
case class WhatHasChangedDetails(
  declarationGoodsItemNumber: Option[Int],
  declarationUniqueConsignmentReference: Option[String],
  newGrossMass: String,
  newNetMass: String
)

object WhatHasChangedDetails {

  implicit val format: OFormat[WhatHasChangedDetails] = Json.format
}
