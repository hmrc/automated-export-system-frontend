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

import play.api.libs.json.Json
import uk.gov.hmrc.automatedexportsystemfrontend.models.codelists.CodeListEntry

import scala.xml.XML

object GlcCodeListParser {

  def parse(body: String): Seq[CodeListEntry] = {
    val xml = XML.loadString(body)

    require(xml.label == "glcEntries", "Expected glcEntries XML root")

    (xml \ "glc").map { entry =>
      val code = (entry \ "locationCode").text.trim
      val description = (entry \ "description").text.trim

      require(code.nonEmpty, "GLC entry contains an empty locationCode")
      require(description.nonEmpty, "GLC entry contains an empty description")

      CodeListEntry(key = code, value = description, properties = Json.obj())
    }
  }
}
