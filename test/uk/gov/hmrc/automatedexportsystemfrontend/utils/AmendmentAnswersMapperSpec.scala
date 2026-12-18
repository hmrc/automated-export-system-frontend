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

package uk.gov.hmrc.automatedexportsystemfrontend.utils

import org.scalatest.matchers.should.Matchers
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.models.*
import uk.gov.hmrc.automatedexportsystemfrontend.pages.amend.*

import java.time.LocalDateTime

class AmendmentAnswersMapperSpec extends SpecBase with Matchers {

  private val mapper = new AmendmentAnswersMapper
  private val sessionId = "sessionId"
  private val submissionId = "submissionId"

  "toUserAnswers" - {

    "populate the amend answers from a submission with consignment data" in {
      val submission = SingleSubmissionResponse(
        submissionId = submissionId,
        status = 1,
        exportOperation =
          SingleSubmissionExportOperation(exportOperationType = "1", mrn = "24GB12345678901234", discrepanciesExist = 1, splitIndicator = 1),
        goodsShipment = SingleSubmissionGoodsShipment(
          consignment = SingleSubmissionConsignment(
            modeOfTransportAtTheBorder = Some(3),
            referenceNumberUCR = "DUCR123456",
            parentUCRID = Some("MUCR123"),
            transportEquipment = None,
            locationOfGoods = SingleSubmissionLocationOfGoods(goodsLocationCode = "GBAUBELBELGVM"),
            activeBorderTransportMeans = Some(
              SingleSubmissionActiveBorderTransportMeans(
                typeOfIdentification = Some("11"),
                identificationNumber = Some("ID123"),
                nationality = Some("GB")
              )
            ),
            transportDocument = None
          ),
          goodsItems = Some(
            Seq(
              SingleSubmissionGoodsItem(
                declarationGoodsItemNumber = Some(1),
                referenceNumberUCR = Some("GRN1"),
                commodity = SingleSubmissionCommodity(BigDecimal(10), BigDecimal(9)),
                packaging = None
              )
            )
          )
        ),
        updatedAt = LocalDateTime.now(),
        metadata = None
      )

      val result = mapper.toUserAnswers(sessionId, submission).success.value

      result.id shouldBe sessionId

      result.get(AmendEnterMrnPage(submissionId)) shouldBe
        Some("24GB12345678901234")

      result.get(AmendIsSplitExitPage(submissionId)) shouldBe Some(true)

      result.get(AmendAnyDiscrepanciesPage(submissionId)) shouldBe Some(true)

      result.get(AmendEnterDucrPage(submissionId)) shouldBe
        Some("DUCR123456")

      result.get(AmendGoodsLocationCodePage(submissionId)) shouldBe
        Some("GBAUBELBELGVM")

      result.get(AmendEnterMucrPage(submissionId)) shouldBe Some("MUCR123")

      result.get(AmendDiscrepancyConsignmentPage(submissionId)) shouldBe
        Some("3")

      result.get(AmendDiscrepancyTransportMeansPage(submissionId)) shouldBe
        Some(TransportAcrossBorderDetails(transportType = Some("11"), transportIdNumber = Some("ID123"), countryOfRegistration = Some("GB")))
    }

    "populate the required location answers when there are no discrepancies" in {
      val submission = SingleSubmissionResponse(
        submissionId = submissionId,
        status = 1,
        exportOperation =
          SingleSubmissionExportOperation(exportOperationType = "1", mrn = "24GB12345678901234", discrepanciesExist = 0, splitIndicator = 0),
        goodsShipment = SingleSubmissionGoodsShipment(
          consignment = SingleSubmissionConsignment(
            modeOfTransportAtTheBorder = None,
            referenceNumberUCR = "DUCR123456",
            parentUCRID = None,
            transportEquipment = None,
            locationOfGoods = SingleSubmissionLocationOfGoods(goodsLocationCode = "GBAUBELBELGVM"),
            activeBorderTransportMeans = None,
            transportDocument = None
          ),
          goodsItems = None
        ),
        updatedAt = LocalDateTime.now(),
        metadata = None
      )

      val result = mapper.toUserAnswers(sessionId, submission).success.value

      result.id shouldBe sessionId

      result.get(AmendEnterMrnPage(submissionId)) shouldBe
        Some("24GB12345678901234")

      result.get(AmendIsSplitExitPage(submissionId)) shouldBe Some(false)

      result.get(AmendAnyDiscrepanciesPage(submissionId)) shouldBe Some(false)

      result.get(AmendEnterDucrPage(submissionId)) shouldBe
        Some("DUCR123456")

      result.get(AmendGoodsLocationCodePage(submissionId)) shouldBe
        Some("GBAUBELBELGVM")

      result.get(AmendEnterMucrPage(submissionId)) shouldBe None

      result.get(AmendDiscrepancyConsignmentPage(submissionId)) shouldBe None

      result.get(AmendDiscrepancyTransportMeansPage(submissionId)) shouldBe None

      result.get(AmendDiscrepancyTransportDocPage(submissionId)) shouldBe None

      result.get(AmendDiscrepancyGoodsPage(submissionId)) shouldBe None
    }
  }
}
