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

package uk.gov.hmrc.sdecstridefrontend.views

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
import uk.gov.hmrc.sdecstridefrontend.controllers.responseloop.routes as responseRoutes
import uk.gov.hmrc.sdecstridefrontend.forms.{ThreadDetails, ThreadDetailsFormProvider}
import uk.gov.hmrc.sdecstridefrontend.views.html.responseloop.SendAndRequestMessageView

class SendAndRequestMessageViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val view         = app.injector.instanceOf[SendAndRequestMessageView]
  private val request      = FakeRequest("GET", "/reply/send-and-request-message")
  private val messages     = app.injector.instanceOf[MessagesApi].preferred(request)
  private val formProvider = app.injector.instanceOf[ThreadDetailsFormProvider]

  private def form: Form[ThreadDetails] = formProvider()

  private val threadRef     = "KL897865432211"
  private val recipientName = "Hunter Sage"

  private lazy val page: Document = Jsoup.parse(view(form, threadRef, recipientName)(using request, messages).body)

  val pageTitle   = "Send and request a message"
  val serviceName = "sdec-stride-frontend"

  "SendAndRequestMessageView" should {

    "have the Send and request a message page title" in {
      page.title() mustBe s"$pageTitle - $serviceName - GOV.UK"

      println(page.title())
    }

    "have a unique H1 heading" in {
      val h1Elements: Elements = page.getElementsByTag("h1")
      h1Elements.size() mustBe 1
      h1Elements.text() mustBe pageTitle
    }

    "post the form to the submit route" in {

      val formElement = page.select("#main-content form")

      formElement.attr("method") mustBe "POST"

      formElement.attr("action") mustBe responseRoutes.SendAndRequestMessageController.onSubmit(threadRef).url
    }

    "display the reply to caption" in {
      page.select(".govuk-caption-l").text() mustBe s"Reply to $recipientName"
    }

    "display the message field" in {
      page.select("#message").size() mustBe 1
    }

    "display the response date fields" in {
      page.select("input[name=responseDate.day]").size() mustBe 1
      page.select("input[name=responseDate.month]").size() mustBe 1
      page.select("input[name=responseDate.year]").size() mustBe 1
    }

    "display the warning text" in {

      val warning = page.select(".govuk-warning-text")

      warning.size() mustBe 1

      warning.text() mustBe "! Warning The recipient will get an email telling them they have a new message " +
        "from HMRC but they need to log in to read it."
    }

    "display the Continue button" in {
      val button = page.select(".govuk-button")

      button.size() mustBe 1
      button.first().text() mustBe "Continue"
      button.first().attr("type") mustBe "submit"
    }
  }
}
