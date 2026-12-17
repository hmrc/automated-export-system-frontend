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

import uk.gov.hmrc.automatedexportsystemfrontend.models.*
import uk.gov.hmrc.automatedexportsystemfrontend.pages.amend.*

import scala.util.Try

class AmendmentAnswersMapper {

  private def setAmendLocation(answers: UserAnswers, submissionId: String, location: SingleSubmissionLocationOfGoods): Try[UserAnswers] =
    answers.set(AmendGoodsLocationCodePage(submissionId), location.goodsLocationCode)

  private def setTransportEquipment(
    answers: UserAnswers,
    submissionId: String,
    equipment: Seq[SingleSubmissionTransportEquipment]
  ): Try[UserAnswers] =
    equipment.foldLeft(Try(answers)) { (acc, item) =>
      acc.flatMap { current =>
        val currentTransport = item.containerIdentificationNumber.orElse(item.numberOfSeals.map(_.toString)).map(Some(_)).getOrElse(None)
        val currentSeals = item.seal.toSeq.flatten.flatMap(_.identifier)
        val currentRefs = item.goodsReference.toSeq.flatten.flatMap(_.declarationGoodsItemNumber).map(_.toString)

        for {
          a1 <- currentTransport.fold(Try(current))(value =>
            current.set(AmendDiscrepancyTransportPage(submissionId), ContainerDetails(Some(value), item.numberOfSeals))
          )
          a2 <- currentSeals.headOption.fold(Try(a1))(seal => a1.set(AmendDiscrepancySealsPage(submissionId), seal))
          a3 <- currentRefs.headOption.fold(Try(a2))(ref => a2.set(AmendDiscrepancyReferencePage(submissionId), ref))
        } yield a3
      }
    }

  private def setTransportMeans(answers: UserAnswers, submissionId: String, transport: SingleSubmissionActiveBorderTransportMeans): Try[UserAnswers] =
    transport.typeOfIdentification match {
      case Some(tpe) =>
        answers.set(
          AmendDiscrepancyTransportMeansPage(submissionId),
          TransportAcrossBorderDetails(
            transportType = Some(tpe),
            transportIdNumber = transport.identificationNumber,
            countryOfRegistration = transport.nationality
          )
        )
      case None =>
        Try(answers)
    }

  private def setTransportDocuments(answers: UserAnswers, submissionId: String, documents: Seq[SingleSubmissionTransportDocument]): Try[UserAnswers] =
    documents.foldLeft(Try(answers)) { (acc, doc) =>
      acc.flatMap { current =>
        for {
          a1 <- doc.`type`.fold(Try(current))(value =>
            current.set(AmendDiscrepancyTransportDocPage(submissionId), DocumentDetails(Some(value), doc.referenceNumber.flatMap(_.toIntOption)))
          )
        } yield a1
      }
    }

  private def setGoodsItems(answers: UserAnswers, submissionId: String, items: Seq[SingleSubmissionGoodsItem]): Try[UserAnswers] =
    items.foldLeft(Try(answers)) { (acc, item) =>
      acc.flatMap { current =>
        val goods = WhatHasChangedDetails(
          declarationGoodsItemNumber = item.declarationGoodsItemNumber,
          declarationUniqueConsignmentReference = item.referenceNumberUCR,
          newGrossMass = item.commodity.grossMass.toString,
          newNetMass = item.commodity.netMass.toString
        )

        val withGoods: Try[UserAnswers] =
          current.set(AmendDiscrepancyGoodsPage(submissionId), goods)

        item.packaging match {
          case Some(packs) =>
            packs.foldLeft(withGoods) { (innerAcc, pack) =>
              innerAcc.flatMap { ua =>
                pack.typeOfPackages match {
                  case Some(code) =>
                    ua.set(
                      AmendDiscrepancyPackingPage(submissionId),
                      PackingDetails(
                        packagingCode = Some(code),
                        numberOfPackages = pack.numberOfPackages.flatMap(_.toIntOption),
                        shippingMarks = pack.shippingMarks
                      )
                    )
                  case None =>
                    Try(ua)
                }
              }
            }

          case None =>
            withGoods
        }
      }
    }

  def toUserAnswers(
                     sessionId: String,
                     submission: SingleSubmissionResponse
                   ): Try[UserAnswers] = {
    val submissionId = submission.submissionId
    val consignment = submission.goodsShipment.consignment
    val goodsItemsOpt = submission.goodsShipment.goodsItems

    for {
      base <- Try(UserAnswers(sessionId))

      a1 <- base.set(
        AmendEnterMrnPage(submissionId),
        submission.exportOperation.mrn
      )

      a2 <- a1.set(
        AmendIsSplitExitPage(submissionId),
        submission.exportOperation.splitIndicator == 1
      )

      a3 <- a2.set(
        AmendAnyDiscrepanciesPage(submissionId),
        submission.exportOperation.discrepanciesExist == 1
      )

      a4 <- b1IfDucrPresentOrSame(
        a3,
        submissionId,
        consignment.referenceNumberUCR
      )

      a5 <- setAmendLocation(
        a4,
        submissionId,
        consignment.locationOfGoods
      )

      a6 <- a5.set(
        AmendEnterMucrPage(submissionId),
        consignment.parentUCRID.orNull
      )

      a7 <- consignment.modeOfTransportAtTheBorder match {
        case Some(code) =>
          a6.set(
            AmendDiscrepancyConsignmentPage(submissionId),
            code.toString
          )
        case None =>
          Try(a6)
      }

      a8 <- consignment.activeBorderTransportMeans.fold(Try(a7)) { transportMeans =>
        setTransportMeans(a7, submissionId, transportMeans)
      }

      a9 <- consignment.transportDocument.fold(Try(a8)) { documents =>
        setTransportDocuments(a8, submissionId, documents)
      }

      a10 <- goodsItemsOpt.fold(Try(a9)) { goodsItems =>
        setGoodsItems(a9, submissionId, goodsItems)
      }
    } yield a10
  }

  private def b1IfDucrPresentOrSame(answers: UserAnswers, submissionId: String, ducr: String): Try[UserAnswers] =
    Option(ducr).filter(_.nonEmpty) match {
      case Some(value) => answers.set(AmendEnterDucrPage(submissionId), value)
      case None        => Try(answers)
    }
}
