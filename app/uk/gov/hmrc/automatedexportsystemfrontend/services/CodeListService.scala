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

package uk.gov.hmrc.automatedexportsystemfrontend.services

import uk.gov.hmrc.automatedexportsystemfrontend.connectors.CodeListConnector
import uk.gov.hmrc.automatedexportsystemfrontend.models.codelists.CodeListEntry
import uk.gov.hmrc.govukfrontend.views.viewmodels.select.SelectItem
import uk.gov.hmrc.http.HeaderCarrier

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class CodeListService @Inject() (connector: CodeListConnector)(using ec: ExecutionContext) {

  def getTransportModes()(using HeaderCarrier): Future[Seq[CodeListEntry]] =
    connector.getTransportModes().map { entries =>
      validateEntries(entries, "TransportMode")
    }

  def getTransportMeans()(using HeaderCarrier): Future[Seq[CodeListEntry]] =
    connector.getTransportMeans().map { entries =>
      validateEntries(entries, "TransportMeans")
    }

  def getTransportModeDescription(code: Option[String])(using HeaderCarrier): Future[Option[String]] =
    code match {
      case Some(value) =>
        getTransportModes().map { entries =>
          CodeListService.description(value, entries)
        }
      case None =>
        Future.successful(None)
    }

  def getTransportMeansDescription(code: Option[String])(using HeaderCarrier): Future[Option[String]] =
    code match {
      case Some(value) =>
        getTransportMeans().map { entries =>
          CodeListService.description(value, entries)
        }
      case None =>
        Future.successful(None)
    }

  def getNationalities()(using HeaderCarrier): Future[Seq[CodeListEntry]] =
    connector.getNationalities().map { entries =>
      validateEntries(entries, "Nationality")
    }

  def getNationalityDescription(code: Option[String])(using HeaderCarrier): Future[Option[String]] =
    code match {
      case Some(value) =>
        getNationalities().map { entries =>
          CodeListService.description(value, entries)
        }
      case None =>
        Future.successful(None)
    }

  private def validateEntries(entries: Seq[CodeListEntry], codeListName: String): Seq[CodeListEntry] = {
    require(entries.nonEmpty, s"$codeListName codelist is empty")

    require(entries.map(_.key).distinct.size == entries.size, s"$codeListName codelist contains duplicate codes")

    require(
      entries.forall(entry => entry.key.trim.nonEmpty && entry.value.trim.nonEmpty),
      s"$codeListName codelist contains an empty code or description"
    )

    entries
  }

  def getGoodsLocations()(using HeaderCarrier): Future[Seq[CodeListEntry]] =
    connector.getGoodsLocations().map { entries =>
      validateEntries(entries, "GoodsLocation")
    }

  def getGoodsLocationDescription(code: Option[String])(using HeaderCarrier): Future[Option[String]] =
    code match {
      case Some(value) =>
        getGoodsLocations().map { entries =>
          CodeListService.description(value, entries)
        }
      case None =>
        Future.successful(None)
    }
}

object CodeListService {

  def selectItems(entries: Seq[CodeListEntry], placeholder: String): Seq[SelectItem] =
    SelectItem(text = placeholder, value = Some("")) +: entries.map { entry =>
      SelectItem(text = entry.value, value = Some(entry.key))
    }

  def description(code: String, entries: Seq[CodeListEntry]): Option[String] =
    entries.find(_.key == code).map(_.value)

  def nationalitySelectItems(entries: Seq[CodeListEntry], defaultOption: String): Seq[SelectItem] =
    SelectItem(text = defaultOption, value = Some("")) +: entries.map { entry =>
      SelectItem(text = s"${entry.value} (${entry.key})", value = Some(entry.key))
    }

  def goodsLocationSelectItems(entries: Seq[CodeListEntry], defaultOption: String): Seq[SelectItem] =
    SelectItem(text = defaultOption, value = Some("")) +: entries.map { entry =>
      SelectItem(text = s"${entry.value} (${entry.key})", value = Some(entry.key))
    }
}
