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

package uk.gov.hmrc.sdecstridefrontend.views.responseloop

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.scalatest.matchers.must.Matchers.mustBe
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.data.Form
import play.api.i18n.MessagesApi
import play.api.test.FakeRequest
import uk.gov.hmrc.sdecstridefrontend.forms.ResponseTypeFormProvider
import uk.gov.hmrc.sdecstridefrontend.forms.models.ResponseType
import uk.gov.hmrc.sdecstridefrontend.views.html.responseloop.ResponseTypeView

import scala.jdk.CollectionConverters.*

class ResponseTypeViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val view         = app.injector.instanceOf[ResponseTypeView]
  private val request      = FakeRequest("GET", "/sdec-stride-frontend")
  private val messages     = app.injector.instanceOf[MessagesApi].preferred(request)
  private val formProvider = app.injector.instanceOf[ResponseTypeFormProvider]

  private def form: Form[ResponseType] = formProvider()

  private val threadRef     = "KL897865432211"
  private val recipientName = "Hunter Sage"

  private lazy val page: Document =
    Jsoup.parse(view(form, threadRef, recipientName)(using request, messages).body)

  val pageTitle   = "What do you need to do?"
  val serviceName = "sdec-stride-frontend"

  "ResponseTypeView" should {
    "have a title" in {
      page.title() mustBe s"$pageTitle - $serviceName - GOV.UK"
    }

    "have a unique H1 heading" in {
      val h1Elements: Elements = page.getElementsByTag("h1")
      h1Elements.size() mustBe 1
      h1Elements.text() mustBe pageTitle
    }

    "show who the reply is to" in {
      page.select(".govuk-caption-l").text() mustBe s"Reply to {0} $recipientName"
    }

    "post the form to the response type endpoint for the thread" in {
      page.select("#main-content form").attr("action") mustBe
        uk.gov.hmrc.sdecstridefrontend.controllers.responseloop.routes.ResponseTypeController
          .onSubmit(threadRef)
          .url
    }

    "show a Radio Selection for choosing the Response Type with hints" in {
      val radioButtons = page.select("#main-content .govuk-radios")

      radioButtons.size() mustBe 1

      val radioOptions = radioButtons.select(".govuk-radios__item")

      radioOptions.select(".govuk-radios__label").eachText().asScala.toSeq mustBe Seq(
        "Send file(s) only",
        "Request file(s) only",
        "Send and request file(s)",
        "Send an update",
        "Send and request a message",
        "Resolve thread"
      )

      radioOptions.select(".govuk-radios__hint").eachText().asScala.toSeq mustBe Seq(
        "You must include at least one file and a message. The recipient cannot respond.",
        "You must include a message and the recipient must respond with their file(s) and a message.",
        "You must include a file and a message and the recipient must respond with their file(s) and a message.",
        "Add an update to the thread - the recipient doesn`t have to reply",
        "You must include a message and the recipient must respond with their own message.",
        "Mark the thread as resolved and tell them no further action is required."
      )
    }

    "show a Continue button" in {
      val button = page.select("#main-content .govuk-button")
      button.size() mustBe 1
      button.first().text() mustBe "Continue"
      button.first().attr("type") mustBe "submit"
    }
  }
}
