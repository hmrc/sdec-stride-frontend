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

package uk.gov.hmrc.sdecstridefrontend.views.createthread

import org.jsoup.Jsoup
import org.scalatest.matchers.must.Matchers.mustBe
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.data.Form
import play.api.i18n.MessagesApi
import play.api.test.FakeRequest
import uk.gov.hmrc.sdecstridefrontend.forms.ThreadTypeFormProvider
import uk.gov.hmrc.sdecstridefrontend.forms.models.ThreadType
import uk.gov.hmrc.sdecstridefrontend.views.html.createthread.ThreadTypeView

import scala.jdk.CollectionConverters.*

class ThreadTypeViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val view         = app.injector.instanceOf[ThreadTypeView]
  private val request      = FakeRequest("GET", "/sdec-stride-frontend")
  private val messages     = app.injector.instanceOf[MessagesApi].preferred(request)
  private val formProvider = app.injector.instanceOf[ThreadTypeFormProvider]

  private def form: Form[ThreadType] = formProvider()

  private lazy val page: Document =
    Jsoup.parse(view(form)(using request, messages).body)

  val pageTitle   = "What do you want to do?"
  val serviceName = "sdec-stride-frontend"

  "ThreadTypeView" should {
    "have a title" in {
      page.title() mustBe s"$pageTitle - $serviceName - GOV.UK"
    }

    "have a unique H1 heading" in {
      val h1Elements: Elements = page.getElementsByTag("h1")
      h1Elements.size() mustBe 1
      h1Elements.text() mustBe pageTitle
    }

    "show a Radio Selection for choosing the Thread Type with hints" in {
      val radioButtons = page.select("#main-content .govuk-radios")

      radioButtons.size() mustBe 1

      val radioOptions = radioButtons.select(".govuk-radios__item")

      radioOptions.select(".govuk-radios__label").eachText().asScala.toSeq mustBe Seq(
        "Send file(s)",
        "Request file(s)",
        "Send and request file(s)"
      )

      radioOptions.select(".govuk-radios__hint").eachText().asScala.toSeq mustBe Seq(
        "You must include at least one file and a message. The recipient cannot respond.",
        "You must include a message and the recipient must respond with their file(s) and a message.",
        "You must include a file and a message and the recipient must respond with their file(s) and a message."
      )
    }

    "show a Continue button" in {
      val button = page.select("#main-content .govuk-button")
      button.size()               mustBe 1
      button.first().text()       mustBe "Continue"
      button.first().attr("type") mustBe "submit"
    }
  }
}
