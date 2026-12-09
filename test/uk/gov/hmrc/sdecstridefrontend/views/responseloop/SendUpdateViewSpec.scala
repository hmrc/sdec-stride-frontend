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
import uk.gov.hmrc.sdecstridefrontend.forms.SendUpdateFormProvider
import uk.gov.hmrc.sdecstridefrontend.forms.models.SendUpdate
import uk.gov.hmrc.sdecstridefrontend.views.html.responseloop.SendUpdateView

class SendUpdateViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val view         = app.injector.instanceOf[SendUpdateView]
  private val request      = FakeRequest("GET", "/sdec-stride-frontend")
  private val messages     = app.injector.instanceOf[MessagesApi].preferred(request)
  private val formProvider = app.injector.instanceOf[SendUpdateFormProvider]

  private def form: Form[SendUpdate] = formProvider()

  private val threadRef     = "KL897865432211"
  private val recipientName = "Hunter Sage"

  private lazy val page: Document =
    Jsoup.parse(view(form, threadRef, recipientName)(using request, messages).body)

  val pageTitle   = "Send an update"
  val serviceName = "sdec-stride-frontend"

  "SendUpdateView" should {

    "have the Send an update title" in {
      page.title() mustBe s"$pageTitle - $serviceName - GOV.UK"
    }

    "Have a unique H1 heading" in {
      val h1Elements: Elements = page.getElementsByTag("h1")
      h1Elements.size() mustBe 1
      h1Elements.text() mustBe pageTitle
    }

    "show who the update is to" in {
      page.select(".govuk-caption-l").text() mustBe s"Reply to {0} $recipientName"
    }

    "show the explanatory hint" in {
      page
        .select("#message-hint")
        .text() mustBe "Use this space if you need to write a message to the recipient, and/or are requesting a message from them."
    }

    "display the message field with 'Write your message' label" in {
      val textArea = page.select("textarea#message")
      textArea.size() mustBe 1
      textArea.attr("name") mustBe "message"
      page.select("label[for=message]").text() mustBe "Write your message"
    }

    "limit the message to 1000 characters" in {
      page.select("textarea#message").attr("maxlength") mustBe "1000"
    }

    "display the warning text" in {
      val warning = page.select(".govuk-warning-text")
      warning.size() mustBe 1
      warning
        .select(".govuk-warning-text__text")
        .first()
        .ownText()
        .trim mustBe "The recipient will get an email telling them they have a new message from HMRC but they need to log in to read it."
    }

    "post the form to the send update endpoint for the thread" in {
      page.select("#main-content form").attr("action") mustBe
        uk.gov.hmrc.sdecstridefrontend.controllers.responseloop.routes.SendUpdateController
          .onSubmit(threadRef)
          .url
    }

    "show a Continue button" in {
      val button = page.select("#main-content .govuk-button")
      button.size() mustBe 1
      button.first().text() mustBe "Continue"
      button.first().attr("type") mustBe "submit"
    }

  }

}
