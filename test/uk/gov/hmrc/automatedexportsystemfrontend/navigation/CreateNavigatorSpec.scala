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

package uk.gov.hmrc.automatedexportsystemfrontend.navigation

import org.mockito.Mockito.when
import uk.gov.hmrc.automatedexportsystemfrontend.config.FrontendAppConfig
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.create.routes as createRoute
import uk.gov.hmrc.automatedexportsystemfrontend.controllers.problem.routes as problemRoute
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.models.*
import uk.gov.hmrc.automatedexportsystemfrontend.navigation.CreateNavigator
import uk.gov.hmrc.automatedexportsystemfrontend.pages.Page
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.*
import uk.gov.hmrc.automatedexportsystemfrontend.queries.DiscrepancyGoods

class CreateNavigatorSpec extends SpecBase {

  val navigator = navigatorWith(true)
  val parentIndex: Int = 1
  val index = 1

  private def navigatorWith(enabled: Boolean): CreateNavigator = {
    val appConfig = mock[FrontendAppConfig]
    when(appConfig.loopingEnabled).thenReturn(enabled)
    new CreateNavigator(appConfig)
  }

  "CreateNavigator" - {

    "in Normal mode" - {
      "navigate from EnterMrnPage" - {
        "to DucrYesNoPage" in {
          navigator.nextPage(EnterMrnPage, NormalMode, emptyUserAnswers) shouldBe
            createRoute.DucrYesNoController.onPageLoad(NormalMode)
        }
      }

      "navigate from DucrYesNoPage" - {
        "to EnterDucrPage when DucrYesNoPage is true" in {
          val userAnswers = emptyUserAnswers.set(DucrYesNoPage, true).success.value
          navigator.nextPage(DucrYesNoPage, NormalMode, userAnswers) shouldBe
            createRoute.EnterDucrController.onPageLoad(NormalMode)
        }

        "to EoriConfirmationYesNoPage when DucrYesNoPage is false" in {
          val userAnswers = emptyUserAnswers.set(DucrYesNoPage, false).success.value
          navigator.nextPage(DucrYesNoPage, NormalMode, userAnswers) shouldBe
            createRoute.EoriConfirmationYesNoController.onPageLoad(NormalMode)
        }

        "to JourneyRecovery if DucrYesNoPage is unanswered" in {
          navigator.nextPage(DucrYesNoPage, NormalMode, emptyUserAnswers) shouldBe
            problemRoute.JourneyRecoveryController.onPageLoad()
        }
      }

      "navigate from EnterDucrPage" - {
        "to PartOfConsolidationPage" in {
          navigator.nextPage(EnterDucrPage, NormalMode, emptyUserAnswers) shouldBe
            createRoute.PartOfConsolidationController.onPageLoad(NormalMode)
        }
      }

      "navigate from EoriConfirmationYesNoPage" - {
        "to UniqueTraderReferencePage when EoriConfirmationYesNoPage is true" in {
          val userAnswers = emptyUserAnswers.set(EoriConfirmationYesNoPage, true).success.value
          navigator.nextPage(EoriConfirmationYesNoPage, NormalMode, userAnswers) shouldBe
            createRoute.UniqueTraderReferenceController.onPageLoad(NormalMode)
        }

        "to EoriConfirmationYesNoPage when EoriConfirmationYesNoPage is false" in {
          val userAnswers = emptyUserAnswers.set(EoriConfirmationYesNoPage, false).success.value
          navigator.nextPage(EoriConfirmationYesNoPage, NormalMode, userAnswers) shouldBe
            createRoute.EnterEoriController.onPageLoad(NormalMode)
        }

        "to JourneyRecovery if EoriConfirmationYesNoPage is unanswered" in {
          navigator.nextPage(EoriConfirmationYesNoPage, NormalMode, emptyUserAnswers) shouldBe
            problemRoute.JourneyRecoveryController.onPageLoad()
        }
      }

      "navigate from EnterEoriPage" - {
        "to UniqueTraderReferencePage" in {
          navigator.nextPage(EnterEoriPage, NormalMode, emptyUserAnswers) shouldBe
            createRoute.UniqueTraderReferenceController.onPageLoad(NormalMode)
        }
      }

      "navigate from UniqueTraderReferencePage" - {
        "to PartOfConsolidationPage" in {
          navigator.nextPage(UniqueTraderReferencePage, NormalMode, emptyUserAnswers) shouldBe
            createRoute.PartOfConsolidationController.onPageLoad(NormalMode)
        }
      }

      "navigate from GoodsLocationCodePage" - {
        "to AnyDiscrepanciesPage" in {
          navigator.nextPage(GoodsLocationCodePage, NormalMode, emptyUserAnswers) shouldBe createRoute.AnyDiscrepanciesController.onPageLoad(
            NormalMode
          )
        }
      }

      "navigate from IsSplitExitPage" - {
        "to AnyDiscrepanciesPage when false" in {
          val userAnswers = emptyUserAnswers.set(IsSplitExitPage, false).success.value
          navigator.nextPage(IsSplitExitPage, NormalMode, userAnswers) shouldBe
            createRoute.DiscrepancyConsignmentController.onPageLoad(NormalMode)
        }
        "to DiscrepancyConsignmentPage true" in {
          val userAnswers = emptyUserAnswers.set(IsSplitExitPage, true).success.value
          navigator.nextPage(IsSplitExitPage, NormalMode, userAnswers) shouldBe
            createRoute.DiscrepancyConsignmentController.onPageLoad(NormalMode)
        }
      }

      "navigate from AnyDiscrepanciesPage" - {
        "to CYASubmissionController when AnyDiscrepanciesPage is false" in {
          val userAnswers = emptyUserAnswers.set(AnyDiscrepanciesPage, false).success.value
          navigator.nextPage(AnyDiscrepanciesPage, NormalMode, userAnswers) shouldBe
            createRoute.CYASubmissionController.onPageLoad()
        }
        "to IsSplitExitPage when AnyDiscrepanciesPage is true" in {
          val userAnswers = emptyUserAnswers.set(AnyDiscrepanciesPage, true).success.value
          navigator.nextPage(AnyDiscrepanciesPage, NormalMode, userAnswers) shouldBe
            createRoute.IsSplitExitController.onPageLoad(NormalMode)
        }
        "to JourneyRecovery TEMPORARY when None" in {
          val userAnswers = emptyUserAnswers
          navigator.nextPage(AnyDiscrepanciesPage, NormalMode, userAnswers) shouldBe
            problemRoute.JourneyRecoveryController.onPageLoad()
        }
      }

      "navigate from IsSplitExitPage" - {
        "to DiscrepancyConsignmentPage" in {
          val userAnswers = emptyUserAnswers.set(IsSplitExitPage, true).success.value
          navigator.nextPage(IsSplitExitPage, NormalMode, userAnswers) shouldBe
            createRoute.DiscrepancyConsignmentController.onPageLoad(NormalMode)
        }
      }

      "navigate from DiscrepancyConsignmentPage" - {
        "to the first DiscrepancyTransportPage when looping is enabled" in {
          val userAnswers =
            emptyUserAnswers
              .set(DiscrepancyConsignmentPage, "1")
              .success
              .value

          navigator
            .nextPage(DiscrepancyConsignmentPage, NormalMode, userAnswers) shouldBe
            createRoute.DiscrepancyTransportController.onPageLoad(1, NormalMode)
        }

        "to the DiscrepancyTransportMeans when looping is disabled" in {
          val userAnswers =
            emptyUserAnswers
              .set(DiscrepancyConsignmentPage, "1")
              .success
              .value

          navigatorWith(false)
            .nextPage(DiscrepancyConsignmentPage, NormalMode, userAnswers) shouldBe
            createRoute.DiscrepancyTransportMeansController.onPageLoad(NormalMode)
        }
      }

      "navigate from DiscrepancyTransportPage" - {
        "to DiscrepancySealsPage when VisitedDiscrepancySealsPage does not contain true" in {
          navigator.nextPage(DiscrepancyTransportPage(parentIndex), NormalMode, emptyUserAnswers) shouldBe
            createRoute.DiscrepancySealsController.onPageLoad(parentIndex, 1, NormalMode)
        }

        "to DiscrepancyReferencePage when VisitedDiscrepancySealsPage contains true but VisitedDiscrepancyReferencePage does not contain true" in {
          val userAnswers = emptyUserAnswers.set(VisitedDiscrepancySealsPage(parentIndex), true).success.value
          navigator.nextPage(DiscrepancyTransportPage(parentIndex), NormalMode, userAnswers) shouldBe
            createRoute.DiscrepancyReferenceController.onPageLoad(parentIndex, 1, NormalMode)
        }

        "to AddAnotherTransport when both VisitedDiscrepancySealsPage and VisitedDiscrepancyReferencePage contain true" in {
          val userAnswers = emptyUserAnswers
            .set(VisitedDiscrepancySealsPage(parentIndex), true)
            .success
            .value
            .set(VisitedDiscrepancyReferencePage(parentIndex), true)
            .success
            .value
          navigator.nextPage(DiscrepancyTransportPage(parentIndex), NormalMode, userAnswers) shouldBe
            createRoute.AddAnotherTransportController.onPageLoad(None, NormalMode)
        }
      }

      "navigate from DiscrepancySealsPage" - {
        "to DiscrepancyReferencePage when there is no seal data" in {
          navigator.nextPage(DiscrepancySealsPage(parentIndex, 1), NormalMode, emptyUserAnswers) shouldBe
            createRoute.DiscrepancyReferenceController.onPageLoad(parentIndex, 1, NormalMode)
        }

        "to Seals CYA when there is some seal identifier" in {
          val userAnswers = emptyUserAnswers.set(DiscrepancySealsPage(parentIndex, 1), "sealId").success.value
          navigator.nextPage(DiscrepancySealsPage(parentIndex, 1), NormalMode, userAnswers) shouldBe
            createRoute.SealsCYAController.onPageLoad(parentIndex, 1, NormalMode)
        }

        "to AddAnotherSeal when DiscrepancySealsPage is not answered and there are existing seals" in {
          val userAnswers = emptyUserAnswers
            .set(DiscrepancySealsPage(parentIndex, 1), "seal1")
            .flatMap(_.set(DiscrepancySealsPage(parentIndex, 2), "Seal2"))
            .success
            .value
          navigator.nextPage(DiscrepancySealsPage(parentIndex, 3), NormalMode, userAnswers) shouldBe
            createRoute.AddAnotherSealController.onPageLoad(parentIndex, None, NormalMode)
        }
      }

      "navigate from DiscrepancyReferencePage" - {
        "to GoodsReferenceCYA when DiscrepancyReferencePage is answered" in {
          val userAnswers = emptyUserAnswers.set(DiscrepancyReferencePage(parentIndex, 1), "reference").success.value
          navigator.nextPage(DiscrepancyReferencePage(parentIndex, 1), NormalMode, userAnswers) shouldBe
            createRoute.GoodsReferenceCYAController.onPageLoad(parentIndex, 1, NormalMode)
        }

        "to AddAnotherGoodsReference when DiscrepancyReferencePage is unanswered at current index but there are existing references" in {
          val userAnswers = emptyUserAnswers.set(DiscrepancyReferencePage(parentIndex, 1), "reference").success.value
          navigator.nextPage(DiscrepancyReferencePage(parentIndex, 2), NormalMode, userAnswers) shouldBe
            createRoute.AddAnotherGoodsReferenceController.onPageLoad(parentIndex, None, NormalMode)
        }

        "to DiscrepancyTransportMeansPage when DiscrepancyReferencePage is unanswered and there's no existing references" in {
          navigator.nextPage(DiscrepancyReferencePage(parentIndex, 1), NormalMode, emptyUserAnswers) shouldBe
            createRoute.DiscrepancyTransportMeansController.onPageLoad(NormalMode)
        }
      }

      "navigate from DiscrepancyTransportMeansPage" - {
        "to DiscrepancyTransportDocPage when looping is enabled" in {
          val userAnswers = emptyUserAnswers
            .set(
              DiscrepancyTransportMeansPage,
              TransportAcrossBorderDetails(Some("transportType"), Some("transportIdNumber"), Some("countryOfRegistration"))
            )
            .success
            .value
          navigator.nextPage(DiscrepancyTransportMeansPage, NormalMode, userAnswers) shouldBe
            createRoute.DiscrepancyTransportDocController.onPageLoad(1, NormalMode)
        }

        "to DiscrepancyTransportDocPage when looping is disabled" in {
          val userAnswers = emptyUserAnswers
            .set(
              DiscrepancyTransportMeansPage,
              TransportAcrossBorderDetails(Some("transportType"), Some("transportIdNumber"), Some("countryOfRegistration"))
            )
            .success
            .value
          navigatorWith(false).nextPage(DiscrepancyTransportMeansPage, NormalMode, userAnswers) shouldBe
            createRoute.DiscrepancyGoodsController.onPageLoad(1, NormalMode)
        }
      }

      "navigate from DiscrepancyTransportDocPage" - {
        "to TransportDocCYA when NOT empty" in {
          val userAnswers = emptyUserAnswers
            .set(DiscrepancyTransportDocPage(index), DocumentDetails(Some("1"), Some(1234)))
            .success
            .value
          navigator.nextPage(DiscrepancyTransportDocPage(index), NormalMode, userAnswers) shouldBe
            createRoute.TransportDocCYAController.onPageLoad(index, NormalMode)
        }

        "to Discrepancy goods when empty" in {
          val userAnswers = emptyUserAnswers
          navigator.nextPage(DiscrepancyTransportDocPage(index), NormalMode, userAnswers) shouldBe
            createRoute.DiscrepancyGoodsController.onPageLoad(1, NormalMode)
        }
      }

      "navigate from DiscrepancyGoodsPage" - {

        "to Goods Measure when there is a good item when looping is disabled" in {
          val userAnswers = emptyUserAnswers
            .set(DiscrepancyGoodsPage(1), GoodsDetails(1, Some("5GB0000000-1")))
            .success
            .value
          navigatorWith(false).nextPage(DiscrepancyGoodsPage(1), NormalMode, userAnswers) shouldBe
            createRoute.DiscrepancyGoodsMeasureController.onPageLoad(1, NormalMode)
        }

      }
      "navigate from DiscrepancyGoodsMeasurePage" - {

        "to Packing when there is a good item and looping is enabled" in {
          val userAnswers = emptyUserAnswers
            .set(DiscrepancyGoods, List(GoodsItemEntry(GoodsDetails(1, Some("5GB0000000-1")), GoodsMeasure("1", "1"))))
            .success
            .value
          navigator.nextPage(DiscrepancyGoodsMeasurePage(1), NormalMode, userAnswers) shouldBe
            createRoute.DiscrepancyPackingController.onPageLoad(1, 1, NormalMode)
        }

        "to CYA when there is a good item when looping disabled" in {
          val userAnswers = emptyUserAnswers
            .set(DiscrepancyGoods, List(GoodsItemEntry(GoodsDetails(1, Some("5GB0000000-1")), GoodsMeasure("1", "1"))))
            .success
            .value
          navigatorWith(false).nextPage(DiscrepancyGoodsMeasurePage(1), NormalMode, userAnswers) shouldBe
            createRoute.GoodsItemCYAController.onPageLoad(1, NormalMode)
        }
      }

      "navigate from DiscrepancyPackingPage" - {
        "to PackagingDetailsCYA" in {
          val userAnswers = emptyUserAnswers
            .set(DiscrepancyPackingPage(1, 1), PackingDetails(Some("packagingCode"), Some(1), Some("shippingMarks")))
            .success
            .value
          navigator.nextPage(DiscrepancyPackingPage(1, 1), NormalMode, userAnswers) shouldBe
            createRoute.PackagingDetailsCYAController.onPageLoad(1, 1, NormalMode)
        }

        "to AddAnotherGoodsItem when DiscrepancyPackingPage is not answered" in {
          val userAnswers: UserAnswers = emptyUserAnswers
            .set(
              DiscrepancyGoods,
              List(
                GoodsItemEntry(GoodsDetails(1, Some("5GB0000000-1")), GoodsMeasure("1", "1")),
                GoodsItemEntry(GoodsDetails(2, Some("5GB0000000-2")), GoodsMeasure("2", "2"))
              )
            )
            .success
            .value
          navigator.nextPage(DiscrepancyPackingPage(2, 1), NormalMode, userAnswers) shouldBe
            createRoute.AddAnotherGoodsItemController.onPageLoad(None, NormalMode)
        }

        "to AddAnotherPackaging when current DiscrepancyPackingPage is not answered and there are existing packing details" in {
          val userAnswers: UserAnswers = emptyUserAnswers
            .set(DiscrepancyPackingPage(1, 1), PackingDetails(Some("packagingCode"), Some(1), Some("shippingMarks")))
            .success
            .value
          navigator.nextPage(DiscrepancyPackingPage(1, 2), NormalMode, userAnswers) shouldBe
            createRoute.AddAnotherPackagingDetailController.onPageLoad(1, None, NormalMode)
        }
      }
    }

    "in Check mode" - {
      "navigate from DucrYesNoPage" - {
        "to EnterDucrPage when DucrYesNoPage is true and EnterDucrPage is unanswered" in {
          val userAnswers = emptyUserAnswers.set(DucrYesNoPage, true).success.value
          navigator.nextPage(DucrYesNoPage, CheckMode, userAnswers) shouldBe
            createRoute.EnterDucrController.onPageLoad(CheckMode)
        }

        "to CYASubmission when DucrYesNoPage is true and EnterDucrPage is answered" in {
          val userAnswers = emptyUserAnswers
            .set(DucrYesNoPage, true)
            .success
            .value
            .set(EnterDucrPage, "ducr")
            .success
            .value
          navigator.nextPage(DucrYesNoPage, CheckMode, userAnswers) shouldBe
            createRoute.CYASubmissionController.onPageLoad()
        }

        "to EoriConfirmationYesNoPage when DucrYesNoPage is false and EoriConfirmationYesNoPage is unanswered" in {
          val userAnswers = emptyUserAnswers.set(DucrYesNoPage, false).success.value
          navigator.nextPage(DucrYesNoPage, CheckMode, userAnswers) shouldBe
            createRoute.EoriConfirmationYesNoController.onPageLoad(CheckMode)
        }

        "to CYASubmission when DucrYesNoPage is false and EoriConfirmationYesNoPage is answered" in {
          val userAnswers = emptyUserAnswers
            .set(DucrYesNoPage, false)
            .success
            .value
            .set(EoriConfirmationYesNoPage, true)
            .success
            .value
          navigator.nextPage(DucrYesNoPage, CheckMode, userAnswers) shouldBe
            createRoute.CYASubmissionController.onPageLoad()
        }

        "to JourneyRecovery if DucrYesNoPage is unanswered" in {
          navigator.nextPage(DucrYesNoPage, CheckMode, emptyUserAnswers) shouldBe
            problemRoute.JourneyRecoveryController.onPageLoad()
        }
      }

      "navigate from EoriConfirmationYesNoPage" - {
        "to UniqueTraderReferencePage when EoriConfirmationYesNoPage is true and UniqueTraderReferencePage is unanswered" in {
          val userAnswers = emptyUserAnswers.set(EoriConfirmationYesNoPage, true).success.value
          navigator.nextPage(EoriConfirmationYesNoPage, CheckMode, userAnswers) shouldBe
            createRoute.UniqueTraderReferenceController.onPageLoad(CheckMode)
        }

        "to CYASubmission when EoriConfirmationYesNoPage is true and UniqueTraderReferencePage is answered" in {
          val userAnswers = emptyUserAnswers
            .set(EoriConfirmationYesNoPage, true)
            .success
            .value
            .set(UniqueTraderReferencePage, "utr")
            .success
            .value
          navigator.nextPage(EoriConfirmationYesNoPage, CheckMode, userAnswers) shouldBe
            createRoute.CYASubmissionController.onPageLoad()
        }

        "to EnterEoriPage when EoriConfirmationYesNoPage is false and EnterEoriPage is unanswered" in {
          val userAnswers = emptyUserAnswers.set(EoriConfirmationYesNoPage, false).success.value
          navigator.nextPage(EoriConfirmationYesNoPage, CheckMode, userAnswers) shouldBe
            createRoute.EnterEoriController.onPageLoad(CheckMode)
        }

        "to CYASubmission when EoriConfirmationYesNoPage is false and EnterEoriPage is answered" in {
          val userAnswers = emptyUserAnswers
            .set(EoriConfirmationYesNoPage, false)
            .success
            .value
            .set(EnterEoriPage, "eori")
            .success
            .value
          navigator.nextPage(EoriConfirmationYesNoPage, CheckMode, userAnswers) shouldBe
            createRoute.CYASubmissionController.onPageLoad()
        }

        "to JourneyRecovery if EoriConfirmationYesNoPage is unanswered" in {
          navigator.nextPage(EoriConfirmationYesNoPage, CheckMode, emptyUserAnswers) shouldBe
            problemRoute.JourneyRecoveryController.onPageLoad()
        }
      }

      "navigate from EnterEoriPage" - {
        "to UniqueTraderReferencePage when UniqueTraderReferencePage is unanswered" in {
          navigator.nextPage(EnterEoriPage, CheckMode, emptyUserAnswers) shouldBe
            createRoute.UniqueTraderReferenceController.onPageLoad(CheckMode)
        }

        "navigate from EoriConfirmationYesNoPage" - {
          "to UniqueTraderReferencePage when EoriConfirmationYesNoPage is true and UniqueTraderReferencePage is unanswered" in {
            val userAnswers = emptyUserAnswers.set(EoriConfirmationYesNoPage, true).success.value
            navigator.nextPage(EoriConfirmationYesNoPage, CheckMode, userAnswers) shouldBe
              createRoute.UniqueTraderReferenceController.onPageLoad(CheckMode)
          }

          "to CYASubmission when EoriConfirmationYesNoPage is true and UniqueTraderReferencePage is answered" in {
            val userAnswers = emptyUserAnswers
              .set(EoriConfirmationYesNoPage, true)
              .success
              .value
              .set(UniqueTraderReferencePage, "utr")
              .success
              .value
            navigator.nextPage(EoriConfirmationYesNoPage, CheckMode, userAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }

          "to EnterEoriPage when EoriConfirmationYesNoPage is false and EnterEoriPage is unanswered" in {
            val userAnswers = emptyUserAnswers.set(EoriConfirmationYesNoPage, false).success.value
            navigator.nextPage(EoriConfirmationYesNoPage, CheckMode, userAnswers) shouldBe
              createRoute.EnterEoriController.onPageLoad(CheckMode)
          }

          "to CYASubmission when EoriConfirmationYesNoPage is false and EnterEoriPage is answered" in {
            val userAnswers = emptyUserAnswers
              .set(EoriConfirmationYesNoPage, false)
              .success
              .value
              .set(EnterEoriPage, "eori")
              .success
              .value
            navigator.nextPage(EoriConfirmationYesNoPage, CheckMode, userAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }

          "to JourneyRecovery if EoriConfirmationYesNoPage is unanswered" in {
            navigator.nextPage(EoriConfirmationYesNoPage, CheckMode, emptyUserAnswers) shouldBe
              problemRoute.JourneyRecoveryController.onPageLoad()
          }
        }

        "navigate from EnterEoriPage" - {
          "to UniqueTraderReferencePage when UniqueTraderReferencePage is unanswered" in {
            navigator.nextPage(EnterEoriPage, CheckMode, emptyUserAnswers) shouldBe
              createRoute.UniqueTraderReferenceController.onPageLoad(CheckMode)
          }

          "to CYASubmission when UniqueTraderReferencePage is answered" in {
            val userAnswers = emptyUserAnswers
              .set(UniqueTraderReferencePage, "utr")
              .success
              .value
            navigator.nextPage(EnterEoriPage, CheckMode, userAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }
        }

        "navigate from IsSplitExitPage" - {
          "to DiscrepancyConsignmentPage when IsSplitExitPage is true and DiscrepancyConsignmentPage is unanswered" in {
            val userAnswers = emptyUserAnswers.set(IsSplitExitPage, true).success.value
            navigator.nextPage(IsSplitExitPage, CheckMode, userAnswers) shouldBe
              createRoute.DiscrepancyConsignmentController.onPageLoad(CheckMode)
          }
        }

        "navigate from PartOfConsolidationPage" - {
          "to EnterDucrPage in check mode when true" in {
            val userAnswers = emptyUserAnswers
              .set(PartOfConsolidationPage, true)
              .success
              .value
            navigator.nextPage(PartOfConsolidationPage, CheckMode, userAnswers) shouldBe
              createRoute.EnterMucrController.onPageLoad(CheckMode)
          }
          "to CYASubmissionPage when false" in {
            val userAnswers = emptyUserAnswers
              .set(PartOfConsolidationPage, false)
              .success
              .value
            navigator.nextPage(PartOfConsolidationPage, CheckMode, userAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }
        }

        "navigate from GoodsLocationCodePage" - {
          "to CYASubmissionPage" in {
            navigator.nextPage(GoodsLocationCodePage, CheckMode, emptyUserAnswers) shouldBe createRoute.CYASubmissionController.onPageLoad()
          }
        }

        "navigate from AnyDiscrepanciesPage" - {
          "to IsSplitExitPage when AnyDiscrepanciesPage is true and IsSplitExitPage is unanswered" in {
            val userAnswers = emptyUserAnswers.set(AnyDiscrepanciesPage, true).success.value
            navigator.nextPage(AnyDiscrepanciesPage, CheckMode, userAnswers) shouldBe
              createRoute.IsSplitExitController.onPageLoad(CheckMode)
          }

          "to CYASubmissionPage when AnyDiscrepanciesPage is true and IsSplitExitPage is answered" in {
            val userAnswers = emptyUserAnswers
              .set(AnyDiscrepanciesPage, true)
              .flatMap(_.set(IsSplitExitPage, true))
              .success
              .value
            navigator.nextPage(AnyDiscrepanciesPage, CheckMode, userAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }

          "to CYASubmissionPage when AnyDiscrepanciesPage is false" in {
            val userAnswers = emptyUserAnswers
              .set(AnyDiscrepanciesPage, false)
              .success
              .value
            navigator.nextPage(AnyDiscrepanciesPage, CheckMode, userAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }

          "to JourneyRecovery when AnyDiscrepanciesPage is unanswered" in {
            navigator.nextPage(AnyDiscrepanciesPage, CheckMode, emptyUserAnswers) shouldBe
              problemRoute.JourneyRecoveryController.onPageLoad()
          }
        }

        "navigate from IsSplitExitPage" - {
          "to DiscrepancyConsignmentPage when DiscrepancyConsignmentPage is unanswered" in {
            navigator.nextPage(IsSplitExitPage, CheckMode, emptyUserAnswers) shouldBe
              createRoute.DiscrepancyConsignmentController.onPageLoad(CheckMode)
          }

          "to CYASubmissionPage when DiscrepancyConsignmentPage is answered" in {
            val userAnswers = emptyUserAnswers
              .set(DiscrepancyConsignmentPage, "1")
              .success
              .value
            navigator.nextPage(IsSplitExitPage, CheckMode, userAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }
        }

        "navigate from DiscrepancyConsignmentPage" - {
          "to DiscrepancyTransportPage when VisitedDiscrepancySealsPage does not contain true when looping is enabled" in {
            navigator.nextPage(DiscrepancyConsignmentPage, CheckMode, emptyUserAnswers) shouldBe
              createRoute.DiscrepancyTransportController.onPageLoad(1, CheckMode)
          }

          "to CYASubmissionPage when VisitedDiscrepancySealsPage contains true when looping is enabled" in {
            val userAnswers = emptyUserAnswers.set(VisitedDiscrepancySealsPage(parentIndex), true).success.value
            navigator.nextPage(DiscrepancyConsignmentPage, CheckMode, userAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }

          "to DiscrepancyTransportMeans when DiscrepancyTransportMeans does not contain an answer when looping is disabled" in {
            navigatorWith(false).nextPage(DiscrepancyConsignmentPage, CheckMode, emptyUserAnswers) shouldBe
              createRoute.DiscrepancyTransportMeansController.onPageLoad(CheckMode)
          }

          "to CYASubmissionPage when DiscrepancyTransportMeans contains an answer when looping is disabled" in {
            val userAnswers = emptyUserAnswers
              .set(
                DiscrepancyTransportMeansPage,
                TransportAcrossBorderDetails(Some("transportType"), Some("transportIdNumber"), Some("countryOfRegistration"))
              )
              .success
              .value
            navigatorWith(false).nextPage(DiscrepancyConsignmentPage, CheckMode, userAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }
        }

        "navigate from DiscrepancyTransportPage" - {
          "to DiscrepancySealsPage when VisitedDiscrepancySealsPage does not contain true" in {
            navigator.nextPage(DiscrepancyTransportPage(parentIndex), CheckMode, emptyUserAnswers) shouldBe
              createRoute.DiscrepancySealsController.onPageLoad(parentIndex, 1, CheckMode)
          }

          "to DiscrepancyReferencePage when VisitedDiscrepancySealsPage contains true but VisitedDiscrepancyReferencePage does not contain true" in {
            val userAnswers = emptyUserAnswers.set(VisitedDiscrepancySealsPage(parentIndex), true).success.value
            navigator.nextPage(DiscrepancyTransportPage(parentIndex), CheckMode, userAnswers) shouldBe
              createRoute.DiscrepancyReferenceController.onPageLoad(parentIndex, 1, CheckMode)
          }

          "to CYASubmission when both VisitedDiscrepancySealsPage and VisitedDiscrepancyReferencePage contain true" in {
            val userAnswers = emptyUserAnswers
              .set(VisitedDiscrepancySealsPage(parentIndex), true)
              .success
              .value
              .set(VisitedDiscrepancyReferencePage(parentIndex), true)
              .success
              .value
            navigator.nextPage(DiscrepancyTransportPage(parentIndex), CheckMode, userAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }
        }

        "navigate from DiscrepancySealsPage" - {
          "to SealsCYA when DiscrepancySealsPage is answered" in {
            val userAnswers = emptyUserAnswers.set(DiscrepancySealsPage(parentIndex, 1), "sealIdentifier").success.value
            navigator.nextPage(DiscrepancySealsPage(parentIndex, 1), CheckMode, userAnswers) shouldBe createRoute.SealsCYAController.onPageLoad(
              parentIndex,
              1,
              CheckMode
            )
          }

          "to CYASubmissionPage when DiscrepancySealsPage is unanswered" in {
            navigator.nextPage(DiscrepancySealsPage(parentIndex, 1), CheckMode, emptyUserAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }
        }

        "navigate from DiscrepancyReferencePage" - {
          "to GoodsReferenceCYA when DiscrepancyReferencePage is answered" in {
            val userAnswers = emptyUserAnswers
              .set(DiscrepancyReferencePage(parentIndex, 1), "reference")
              .success
              .value
            navigator.nextPage(DiscrepancyReferencePage(parentIndex, 1), CheckMode, userAnswers) shouldBe
              createRoute.GoodsReferenceCYAController.onPageLoad(parentIndex, 1, CheckMode)
          }

          "to AddAnotherGoodsReference when DiscrepancyReferencePage is unanswered at current index but there are existing references" in {
            val userAnswers = emptyUserAnswers.set(DiscrepancyReferencePage(parentIndex, 1), "reference").success.value
            navigator.nextPage(DiscrepancyReferencePage(parentIndex, 2), CheckMode, userAnswers) shouldBe
              createRoute.AddAnotherGoodsReferenceController.onPageLoad(parentIndex, None, CheckMode)
          }

          "to CYASubmission when DiscrepancyReferencePage is unanswered and there's no existing references" in {
            navigator.nextPage(DiscrepancyReferencePage(parentIndex, 1), CheckMode, emptyUserAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }
        }

        "navigate from DiscrepancyTransportMeansPage" - {
          "to DiscrepancyTransportDocPage when DiscrepancyTransportDocPage is unanswered when looping is enabled" in {
            navigator.nextPage(DiscrepancyTransportMeansPage, CheckMode, emptyUserAnswers) shouldBe
              createRoute.DiscrepancyTransportDocController.onPageLoad(1, CheckMode)
          }

          "to CYASubmissionPage when DiscrepancyTransportDocPage is answered when looping is enabled" in {
            val userAnswers = emptyUserAnswers
              .set(DiscrepancyTransportDocPage(index), DocumentDetails(None, None))
              .success
              .value
            navigator.nextPage(DiscrepancyTransportMeansPage, CheckMode, userAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }

          "to DiscrepancyGoods when DiscrepancyGoodsPage is unanswered when looping is disabled" in {
            navigatorWith(false).nextPage(DiscrepancyTransportMeansPage, CheckMode, emptyUserAnswers) shouldBe
              createRoute.DiscrepancyGoodsController.onPageLoad(1, CheckMode)
          }

          "to CYASubmissionPage when DiscrepancyGoodsPage is answered when looping is disabled" in {
            val userAnswers = emptyUserAnswers
              .set(DiscrepancyGoodsPage(1), GoodsDetails(1, Some("5GB0000000-1")))
              .success
              .value
            navigatorWith(false).nextPage(DiscrepancyTransportMeansPage, CheckMode, userAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }
        }

        "navigate from DiscrepancyTransportDocPage" - {
          "to CYASubmission when Discrepancy Transport doc is unanswered AND no transport documents already exist" in {
            navigator.nextPage(DiscrepancyTransportDocPage(index), CheckMode, emptyUserAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }

          "to TransportDocCYA when DiscrepancyTransportDocPage is answered" in {
            val userAnswers = emptyUserAnswers
              .set(DiscrepancyTransportDocPage(index), DocumentDetails(Some("1"), Some(1)))
              .success
              .value
            navigator.nextPage(DiscrepancyTransportDocPage(index), CheckMode, userAnswers) shouldBe
              createRoute.TransportDocCYAController.onPageLoad(index, CheckMode)
          }

          "to AddAnotherTransportDocPage when DiscrepancyTransportDoc is unanswered at current index but there are existing documents" in {
            val userAnswers = emptyUserAnswers
              .set(DiscrepancyTransportDocPage(index), DocumentDetails(Some("1"), Some(1)))
              .success
              .value
            navigator.nextPage(DiscrepancyTransportDocPage(index + 1), CheckMode, userAnswers) shouldBe
              createRoute.AddAnotherTransportDocController.onPageLoad(None, CheckMode)

          }
        }

        "navigate from DiscrepancyGoodsPage" - {

          "to GoodsMeasure when there is a good item when looping is disabled" in {
            val userAnswers = emptyUserAnswers
              .set(DiscrepancyGoodsPage(1), GoodsDetails(1, Some("5GB0000000-1")))
              .success
              .value
            navigatorWith(false).nextPage(DiscrepancyGoodsPage(1), CheckMode, userAnswers) shouldBe
              createRoute.DiscrepancyGoodsMeasureController.onPageLoad(1, CheckMode)
          }

          "to CYA when there is a complete goods item when looping is disabled" in {
            val userAnswers = emptyUserAnswers
              .set(DiscrepancyGoods, List(GoodsItemEntry(GoodsDetails(1, Some("5GB0000000-1")), GoodsMeasure("1", "1"))))
              .success
              .value
            navigatorWith(false).nextPage(DiscrepancyGoodsPage(1), CheckMode, userAnswers) shouldBe
              createRoute.GoodsItemCYAController.onPageLoad(1, CheckMode)
          }

        }

        "navigate from DiscrepancyGoodsMeasurePage" - {
          "to CYA when there is a good item when looping is disabled" in {
            val userAnswers = emptyUserAnswers
              .set(DiscrepancyGoods, List(GoodsItemEntry(GoodsDetails(1, Some("5GB0000000-1")), GoodsMeasure("1", "1"))))
              .success
              .value
            navigatorWith(false).nextPage(DiscrepancyGoodsPage(1), CheckMode, userAnswers) shouldBe
              createRoute.GoodsItemCYAController.onPageLoad(1, CheckMode)
          }

          "to CYASubmissionPage when GoodsMeasure is answered and looping is enabled" in {
            val userAnswers = emptyUserAnswers
              .set(DiscrepancyGoodsPage(1), GoodsDetails(1, Some("5GB0000000-1")))
              .flatMap(_.set(DiscrepancyGoodsMeasurePage(1), GoodsMeasure("1", "1")))
              .success
              .value
            navigator.nextPage(DiscrepancyGoodsMeasurePage(1), CheckMode, userAnswers) shouldBe
              createRoute.DiscrepancyPackingController.onPageLoad(1, 1, CheckMode)
          }

        }

        "navigate from DiscrepancyPackingPage" - {
          "to PackagingDetailsCYA" in {
            val userAnswers = emptyUserAnswers
              .set(DiscrepancyPackingPage(1, 1), PackingDetails(Some("packagingCode"), Some(2), Some("shippingMarks")))
              .success
              .value
            navigator.nextPage(DiscrepancyPackingPage(1, 1), CheckMode, userAnswers) shouldBe
              createRoute.PackagingDetailsCYAController.onPageLoad(1, 1, CheckMode)
          }

          "to CYASubmissionPage when DiscrepancyPasckingPage is unanswered" in {
            navigator.nextPage(DiscrepancyPackingPage(1, 1), CheckMode, emptyUserAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }
        }

        Seq(
          EnterMrnPage,
          EnterDucrPage,
          UniqueTraderReferencePage,
          EnterMucrPage,
          GoodsLocationCodePage,
          LocationTypePage,
          LocationIdPage,
          OfficeOfExitPage
        ).foreach { page =>
          s"navigate from $page" - {
            "to CYASubmissionPage" in {
              navigator.nextPage(page, CheckMode, emptyUserAnswers) shouldBe
                createRoute.CYASubmissionController.onPageLoad()
            }
          }
        }

        "navigate from an UnknownPage" - {
          "to CYASubmissionPage" in {
            case object UnknownPage extends Page

            navigator.nextPage(UnknownPage, CheckMode, emptyUserAnswers) shouldBe
              createRoute.CYASubmissionController.onPageLoad()
          }
        }
      }
    }
  }
}
