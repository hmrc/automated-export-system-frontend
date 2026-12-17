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

package uk.gov.hmrc.automatedexportsystemfrontend.connectors

import uk.gov.hmrc.automatedexportsystemfrontend.config.FrontendAppConfig
import uk.gov.hmrc.automatedexportsystemfrontend.models.codelists.CodeListEntry
import uk.gov.hmrc.http.HttpReads.Implicits.*
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.{HeaderCarrier, HttpResponse, StringContextOps, UpstreamErrorResponse}
import play.api.http.Status.OK
import uk.gov.hmrc.automatedexportsystemfrontend.models.GlcCodeListParser

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class CodeListConnector @Inject() (frontendAppConfig: FrontendAppConfig, httpClient: HttpClientV2)(using ExecutionContext) {

  def getTransportModes()(using HeaderCarrier): Future[Seq[CodeListEntry]] =
    httpClient
      .get(url"${frontendAppConfig.automatedExportSystemApi}/codelist/transport-mode")
      .execute[Seq[CodeListEntry]]

  def getTransportMeans()(using HeaderCarrier): Future[Seq[CodeListEntry]] =
    httpClient
      .get(url"${frontendAppConfig.automatedExportSystemApi}/codelist/transport-means")
      .execute[Seq[CodeListEntry]]

  def getNationalities()(using HeaderCarrier): Future[Seq[CodeListEntry]] =
    httpClient
      .get(url"${frontendAppConfig.automatedExportSystemApi}/codelist/nationality")
      .execute[Seq[CodeListEntry]]

  def getGoodsLocations()(using HeaderCarrier): Future[Seq[CodeListEntry]] =
    httpClient
      .get(url"${frontendAppConfig.automatedExportSystemApi}/codelist/glc")
      .setHeader("Accept" -> "application/xml")
      .execute[HttpResponse]
      .map { response =>
        if (response.status == OK) {
          GlcCodeListParser.parse(response.body)
        } else {
          throw UpstreamErrorResponse("Unexpected response from /codelist/glc", response.status)
        }
      }
}
