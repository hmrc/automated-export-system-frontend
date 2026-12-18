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

package uk.gov.hmrc.automatedexportsystemfrontend.queries

import org.scalatest.matchers.must.Matchers.{mustBe, mustNot}
import uk.gov.hmrc.automatedexportsystemfrontend.helpers.SpecBase
import uk.gov.hmrc.automatedexportsystemfrontend.models.{GoodsDetails, GoodsItemEntry, GoodsMeasure, UserAnswers}
import uk.gov.hmrc.automatedexportsystemfrontend.pages.create.*

class DiscrepancyGoodsSpec extends SpecBase {

  val userAnswers: UserAnswers = emptyUserAnswers
    .set(DiscrepancyGoods, goodsItemsList(3))
    .success
    .value

  private def goodsItemsList(n: Int) = (1 to n).map { number =>
    GoodsItemEntry(GoodsDetails(number, Some(s"5GB000000000000-12345$number")), GoodsMeasure("20", "10"))
  }.toList

  "DiscrepancyGoods" - {
    ".getAll" - {
      "must get all of the DiscrepancyGoods data" in {
        val expected = List(
          GoodsItemEntry(GoodsDetails(1, Some("5GB000000000000-123451")), GoodsMeasure("20", "10")),
          GoodsItemEntry(GoodsDetails(2, Some("5GB000000000000-123452")), GoodsMeasure("20", "10")),
          GoodsItemEntry(GoodsDetails(3, Some("5GB000000000000-123453")), GoodsMeasure("20", "10"))
        )

        DiscrepancyGoods.getAll(userAnswers) mustBe expected
      }
    }

    ".count" - {
      "must return how many DiscrepancyGoods data items have been added" in {
        DiscrepancyGoods.count(userAnswers) mustBe 3
      }
    }

    ".remaining" - {
      "must return how many remaining DiscrepancyGoods data items can be added" in {
        DiscrepancyGoods.remaining(userAnswers) mustBe 996
      }
    }

    ".maxPackagingDetails" - {
      "must have a maximum of 99" in {
        DiscrepancyGoods.maxDiscrepancyGoods mustBe 999
      }
    }

    ".exists" - {
      "must return true if the index is defined" in {
        DiscrepancyGoods.exists(userAnswers, 3) mustBe true
      }

      "must return false if the index is not defined" in {
        DiscrepancyGoods.exists(userAnswers, 4) mustBe false
      }
    }

    ".nextIndex" - {
      "must return the next empty index positon" in {
        DiscrepancyGoods.nextIndex(userAnswers) mustBe 4
      }
    }

    ".removeOne" - {
      "must remove one DiscrepancyGoods item at the correct index" in {
        val updatedUserAnswers = DiscrepancyGoods.removeOne(userAnswers, 2).success.value

        val expected = List(
          GoodsItemEntry(GoodsDetails(1, Some("5GB000000000000-123451")), GoodsMeasure("20", "10")),
          GoodsItemEntry(GoodsDetails(3, Some("5GB000000000000-123453")), GoodsMeasure("20", "10"))
        )

        DiscrepancyGoods.getAll(updatedUserAnswers) mustBe expected
      }

      "should return nothing for exists after removing the only item" in {
        val single = emptyUserAnswers.set(DiscrepancyGoodsPage(1), GoodsDetails(1, None)).success.value
        DiscrepancyGoods.exists(DiscrepancyGoods.removeOne(single, 1).success.value, 1) shouldBe false
      }
    }

    "must be able to remove all DiscrepancyGoods data from user answers" in {
      val updatedUserAnswers = userAnswers.remove(DiscrepancyGoods).success.value

      updatedUserAnswers.get(DiscrepancyGoods) mustNot be(defined)
    }

  }
}
