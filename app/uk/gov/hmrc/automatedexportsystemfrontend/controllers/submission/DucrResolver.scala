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

package uk.gov.hmrc.automatedexportsystemfrontend.controllers.submission

import uk.gov.hmrc.automatedexportsystemfrontend.models.UserAnswers
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.*

import java.time.{Clock, Year}

object DucrResolver {
  def resolve(userAnswers: UserAnswers, existingEori: String, clock: Clock = Clock.systemUTC()): Option[String] =
    userAnswers.get(DucrYesNoPage) match {
      case Some(true) => userAnswers.get(EnterDucrPage)
      case Some(false) =>
        val yearLastDigit = Year.now(clock).toString.takeRight(1)

        userAnswers.get(EoriConfirmationYesNoPage).flatMap { isEoriCorrect =>
          val eoriNumber = if (isEoriCorrect) {
            Some(existingEori)
          } else {
            userAnswers.get(EnterEoriPage)
          }

          for {
            eori <- eoriNumber
            utr <- userAnswers.get(UniqueTraderReferencePage)
          } yield yearLastDigit + eori + utr.toUpperCase
        }
      case None => None
    }
}
