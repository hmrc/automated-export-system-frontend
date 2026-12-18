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
import uk.gov.hmrc.automatedexportsystemfrontend.models.*
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.*
import uk.gov.hmrc.automatedexportsystemfrontend.queries.DiscrepancyGoods

class AnyDiscrepanciesPageSpec extends SpecBase {

  val parentIndex: Int = 1
  val index = 1

  "AnyDiscrepanciesPage" - {
    "cleanup" - {
      "when no is selected" - {
        "must remove the discrepancy answers" in {
          val userAnswers = emptyUserAnswers
            .set(IsSplitExitPage, true)
            .success
            .value
            .set(DiscrepancyConsignmentPage, "1")
            .success
            .value
            .set(DiscrepancyTransportPage(1), ContainerDetails(Some("containerId"), Some(99)))
            .success
            .value
            .set(DiscrepancySealsPage(parentIndex, index), "sealsIdentifier")
            .success
            .value
            .set(DiscrepancyReferencePage(parentIndex, index), "goodsRef")
            .success
            .value
            .set(DiscrepancyTransportMeansPage, TransportAcrossBorderDetails(Some("transportType"), Some("transportId"), Some("countryOfReg")))
            .success
            .value
            .set(DiscrepancyTransportDocPage(index), DocumentDetails(Some("1"), Some(1234)))
            .success
            .value
            .set(DiscrepancyGoods, List(GoodsItemEntry(GoodsDetails(1, Some("5GB0000000-1")), GoodsMeasure("1", "1"))))
            .success
            .value
            .set(DiscrepancyPackingPage(parentIndex, index), PackingDetails(Some("packagingCode"), Some(2), Some("shippingMarks")))
            .success
            .value

          val result = AnyDiscrepanciesPage.cleanup(Some(false), userAnswers).success.value

          result.get(IsSplitExitPage) mustNot be(defined)
          result.get(DiscrepancyConsignmentPage) mustNot be(defined)
          result.get(DiscrepancyTransportPage(1)) mustNot be(defined)
          result.get(DiscrepancySealsPage(parentIndex, index)) mustNot be(defined)
          result.get(DiscrepancyReferencePage(parentIndex, index)) mustNot be(defined)
          result.get(DiscrepancyTransportMeansPage) mustNot be(defined)
          result.get(DiscrepancyTransportDocPage(index)) mustNot be(defined)
          result.get(DiscrepancyGoodsPage(index)) mustNot be(defined)
          result.get(DiscrepancyPackingPage(parentIndex, index)) mustNot be(defined)
        }
      }

      "when yes is selected" - {
        "must not remove the discrepancy answers" in {
          val userAnswers = emptyUserAnswers
            .set(IsSplitExitPage, true)
            .success
            .value
            .set(DiscrepancyConsignmentPage, "1")
            .success
            .value
            .set(DiscrepancyTransportPage(1), ContainerDetails(Some("containerId"), Some(99)))
            .success
            .value
            .set(DiscrepancySealsPage(parentIndex, index), "sealsIdentifier")
            .success
            .value
            .set(DiscrepancyReferencePage(parentIndex, index), "goodsRef")
            .success
            .value
            .set(DiscrepancyTransportMeansPage, TransportAcrossBorderDetails(Some("transportType"), Some("transportId"), Some("countryOfReg")))
            .success
            .value
            .set(DiscrepancyTransportDocPage(index), DocumentDetails(Some("1"), Some(1234)))
            .success
            .value
            .set(DiscrepancyGoods, List(GoodsItemEntry(GoodsDetails(1, Some("5GB0000000-1")), GoodsMeasure("1", "1"))))
            .success
            .value
            .set(DiscrepancyPackingPage(parentIndex, index), PackingDetails(Some("packagingCode"), Some(2), Some("shippingMarks")))
            .success
            .value

          val result = AnyDiscrepanciesPage.cleanup(Some(true), userAnswers).success.value

          result.get(IsSplitExitPage) mustBe defined
          result.get(DiscrepancyConsignmentPage) mustBe defined
          result.get(DiscrepancyTransportPage(1)) mustBe defined
          result.get(DiscrepancySealsPage(parentIndex, index)) mustBe defined
          result.get(DiscrepancyReferencePage(parentIndex, index)) mustBe defined
          result.get(DiscrepancyTransportMeansPage) mustBe defined
          result.get(DiscrepancyTransportDocPage(index)) mustBe defined
          result.get(DiscrepancyGoodsPage(index)) mustBe defined
          result.get(DiscrepancyPackingPage(parentIndex, index)) mustBe defined
        }
      }

    }

  }
}
