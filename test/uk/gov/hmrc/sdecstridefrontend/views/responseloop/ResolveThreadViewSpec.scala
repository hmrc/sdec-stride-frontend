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
import uk.gov.hmrc.sdecstridefrontend.forms.ResolveThreadFormProvider
import uk.gov.hmrc.sdecstridefrontend.forms.models.ResolveThread
import uk.gov.hmrc.sdecstridefrontend.views.html.responseloop.ResolveThreadView

class ResolveThreadViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val view         = app.injector.instanceOf[ResolveThreadView]
  private val request      = FakeRequest("GET", "/sdec-stride-frontend")
  private val messages     = app.injector.instanceOf[MessagesApi].preferred(request)
  private val formProvider = app.injector.instanceOf[ResolveThreadFormProvider]

  private def form: Form[ResolveThread] = formProvider()

  private val threadRef     = "KL897865432211"
  private val recipientName = "Hunter Sage"

  private lazy val page: Document =
    Jsoup.parse(view(form, threadRef, recipientName)(using request, messages).body)

  val pageTitle   = "Do you want to add a message?"
  val serviceName = "sdec-stride-frontend"

  "ResolveThreadView" should {

    "have the Do you want to add a message? title" in {
      page.title() mustBe s"$pageTitle - $serviceName - GOV.UK"
    }

    "have a unique H1 heading" in {
      val h1Elements: Elements = page.getElementsByTag("h1")
      h1Elements.size() mustBe 1
      h1Elements.text() mustBe pageTitle
    }

    "show the Resolve thread caption" in {
      page.select(".govuk-caption-l").text() mustBe "Resolve thread"
    }

    "display the Yes and No radio buttons" in {
      val radioButtons = page.select("input[type=radio][name=addMessage]")

      radioButtons.size() mustBe 2

      radioButtons.get(0).attr("value") mustBe "true"
      radioButtons.get(1).attr("value") mustBe "false"
    }

    "show the Yes radio button label and hint" in {
      page.select("label[for=addMessage]").text() mustBe "Yes"

      page
        .select("#addMessage-item-hint")
        .text() mustBe messages("label.you_can_add_your_own_personal_message_")
    }

    "show the No radio button label and hint" in {
      page.select("label[for=addMessage-2]").text() mustBe "No"

      page
        .select("#addMessage-2-item-hint")
        .text() mustBe messages("label.the_system_will_send_an_automatic_message_")
    }

    "display the conditional message section beneath Yes" in {
      val conditionalSection = page.select("#conditional-addMessage")

      conditionalSection.size() mustBe 1

      conditionalSection.select("textarea#message").size() mustBe 1
    }

    "display the message field with Write your message label" in {
      val textArea = page.select("textarea#message")

      textArea.size() mustBe 1
      textArea.attr("name") mustBe "message"

      page.select("label[for=message]").text() mustBe "Write your message"
    }

    "show the explanatory message hint" in {
      page
        .select("#message-hint")
        .text() mustBe messages("label.use_this_space_to_add_a_message_about_the_thread_closure_")
    }

    "limit the message to 1000 characters when JavaScript is disabled" in {
      page.select("textarea#message").attr("maxlength") mustBe "1000"
    }

    "configure the character count for 1000 characters" in {
      val characterCount = page.select(".govuk-character-count")

      characterCount.size() mustBe 1
      characterCount.attr("data-maxlength") mustBe "1000"
    }

    "display the warning text" in {
      val warning = page.select(".govuk-warning-text")

      warning.size() mustBe 1

      warning
        .select(".govuk-warning-text__text")
        .first()
        .ownText()
        .trim mustBe messages(
        "label.the_recipient_will_get_an_email_telling_them_they_have_new_message_"
      )
    }

    "post the form to the resolve thread endpoint for the thread" in {
      page.select("#main-content form").attr("action") mustBe
        uk.gov.hmrc.sdecstridefrontend.controllers.responseloop.routes.ResolveThreadController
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
