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

package uk.gov.hmrc.sdecstridefrontend.views.changedeadline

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
import uk.gov.hmrc.sdecstridefrontend.forms.models.ChangeDeadline
import uk.gov.hmrc.sdecstridefrontend.forms.{ChangeDeadlineFormProvider, ChangeDeadlineReason}
import uk.gov.hmrc.sdecstridefrontend.views.html.changedeadline.ChangeDeadlineView

import java.time.LocalDate

class ChangeDeadlineViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val view         = app.injector.instanceOf[ChangeDeadlineView]
  private val request      = FakeRequest("GET", "/sdec-stride-frontend")
  private val messages     = app.injector.instanceOf[MessagesApi].preferred(request)
  private val formProvider = app.injector.instanceOf[ChangeDeadlineFormProvider]

  private def form: Form[ChangeDeadline] = formProvider()

  private val threadRef       = "KL897865432211"
  private val currentDeadline = LocalDate.of(2027, 1, 15)

  private lazy val page: Document =
    Jsoup.parse(view(form, threadRef, currentDeadline)(using request, messages).body)

  val pageTitle   = "Change deadline"
  val serviceName = "sdec-stride-frontend"

  "ChangeDeadlineView" should {

    "have the Change deadline title" in {
      page.title() mustBe s"$pageTitle - $serviceName - GOV.UK"
    }

    "have a unique H1 heading" in {
      val h1Elements: Elements = page.getElementsByTag("h1")
      h1Elements.size() mustBe 1
      h1Elements.text() mustBe pageTitle
    }

    "display the current deadline" in {
      page.select(".govuk-inset-text").text() mustBe
        "The deadline is currently 15 January 2027"
    }

    "display the new deadline date fields" in {
      page.select("input[name=newDeadline.day]").size() mustBe 1
      page.select("input[name=newDeadline.month]").size() mustBe 1
      page.select("input[name=newDeadline.year]").size() mustBe 1
    }

    "show the new deadline label and hint" in {
      page.select("fieldset:has(#newDeadline) legend").text() mustBe
        messages("label.what_is_the_new_deadline")

      page.select("#newDeadline-hint").text() mustBe
        messages("label.for_example_26_4_2026")
    }

    "display five reason radio buttons" in {
      val radioButtons = page.select("input[type=radio][name=reason]")

      radioButtons.size() mustBe 5

      radioButtons.eachAttr("value").toArray.toSeq mustBe
        ChangeDeadlineReason.values.toSeq.map(_.toString)
    }

    "display the reason question and hint" in {
      page.select("fieldset").select("legend").text() should include(
        messages("label.why_are_you_changing_the_deadline")
      )

      page.select("#reason-hint").text() mustBe
        messages("label.this_will_be_recorded_in_the_thread")
    }

    "display the Yes and No radio buttons" in {
      val radioButtons = page.select("input[type=radio][name=addMessage]")

      radioButtons.size() mustBe 2
      radioButtons.get(0).attr("value") mustBe "true"
      radioButtons.get(1).attr("value") mustBe "false"
    }

    "display the conditional message section beneath Yes" in {
      val conditionalSection = page.select("#conditional-addMessage")

      conditionalSection.size() mustBe 1
      conditionalSection.select("textarea#message").size() mustBe 1
    }

    "display the message field and label" in {
      val textArea = page.select("textarea#message")

      textArea.size() mustBe 1
      textArea.attr("name") mustBe "message"

      page.select("label[for=message]").text() mustBe
        messages("label.write_your_message_or_note")
    }

    "show the explanatory message hint" in {
      page.select("#message-hint").text() mustBe
        messages("label.this_will_be_recorded_in_the_thread_and_visible_to_the_customer")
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

    "post the form to the Change Deadline endpoint" in {
      page.select("#main-content form").attr("action") mustBe
        uk.gov.hmrc.sdecstridefrontend.controllers.changedeadline.routes.ChangeDeadlineController
          .onSubmit(threadRef)
          .url
    }

    "show a Continue button" in {
      val button = page.select("#main-content .govuk-button")

      button.size() mustBe 1
      button.first().text() mustBe "Continue"
      button.first().attr("type") mustBe "submit"
    }

    "retain entered values when the form is populated" in {
      val populatedForm =
        form.fill(
          ChangeDeadline(
            newDeadline = LocalDate.of(2027, 2, 15),
            reason = ChangeDeadlineReason.CustomerRequest,
            addMessage = true,
            message = Some("Additional time requested")
          )
        )

      val populatedPage =
        Jsoup.parse(
          view(populatedForm, threadRef, currentDeadline)(using request, messages).body
        )

      populatedPage.select("input[name=newDeadline.day]").attr("value") mustBe "15"
      populatedPage.select("input[name=newDeadline.month]").attr("value") mustBe "2"
      populatedPage.select("input[name=newDeadline.year]").attr("value") mustBe "2027"

      populatedPage
        .select("input[type=radio][name=reason][value=CustomerRequest]")
        .hasAttr("checked") mustBe true

      populatedPage
        .select("input[type=radio][name=addMessage][value=true]")
        .hasAttr("checked") mustBe true

      populatedPage.select("textarea#message").text() mustBe
        "Additional time requested"
    }

    "display an error summary when the form is invalid" in {
      val formWithErrors = form.bind(Map.empty[String, String])

      val errorPage =
        Jsoup.parse(
          view(formWithErrors, threadRef, currentDeadline)(using request, messages).body
        )

      errorPage.select(".govuk-error-summary").size() mustBe 1
    }
  }
}
