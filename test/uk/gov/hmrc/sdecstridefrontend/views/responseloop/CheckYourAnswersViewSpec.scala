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
import play.api.i18n.MessagesApi
import play.api.test.FakeRequest
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryList
import uk.gov.hmrc.sdecstridefrontend.controllers.responseloop.routes
import uk.gov.hmrc.sdecstridefrontend.forms.ResponseTypeOptions
import uk.gov.hmrc.sdecstridefrontend.forms.ThreadDetails
import uk.gov.hmrc.sdecstridefrontend.viewmodels.checkyouranswers.ResponseLoopSummary
import uk.gov.hmrc.sdecstridefrontend.viewmodels.govuk.all.SummaryListViewModel
import uk.gov.hmrc.sdecstridefrontend.views.html.responseloop.CheckYourAnswersView

import java.time.LocalDate

class CheckYourAnswersViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val view         = app.injector.instanceOf[CheckYourAnswersView]
  private val request      = FakeRequest("GET", "/sdec-stride-frontend")
  private val messages     = app.injector.instanceOf[MessagesApi].preferred(request)
  private val threadRef    = "KL897865432211"
  private val responseType = ResponseTypeOptions.SendAndRequestAMessage

  private val summaryList: SummaryList =
    SummaryListViewModel(
      ResponseLoopSummary.rows(
        responseType,
        ThreadDetails(
          "Test message",
          LocalDate.of(2027, 1, 1)
        )
      )(using messages)
    )

  private lazy val page: Document =
    Jsoup.parse(
      view(
        summaryList,
        threadRef,
        responseType
      )(using request, messages).body
    )

  private val pageTitle   = "Check your answers"
  private val serviceName = "sdec-stride-frontend"

  "CheckYourAnswersView" should {

    "have the Check your answers page title" in {
      page.title() mustBe s"$pageTitle - $serviceName - GOV.UK"
    }

    "have a unique H1 heading" in {
      val h1Elements: Elements = page.getElementsByTag("h1")
      h1Elements.size() mustBe 1
      h1Elements.text() mustBe pageTitle
    }

    "display the response type caption" in {
      page.select(".govuk-caption-l").text() mustBe "Send and request a message"
    }

    "display the thread details heading" in {
      page.select("h2").text() mustBe "Thread details Support links"
    }

    "display the summary list" in {
      page.select(".govuk-summary-list").size() mustBe 1
    }

    "display the warning text" in {
      val warning = page.select(".govuk-warning-text")

      warning.size() mustBe 1
    }

    "post to the submit route" in {
      page.select("#main-content form").attr("action") mustBe
        routes.CheckYourAnswersController.onSubmit(threadRef).url
    }

    "display a Confirm and send button" in {
      val button = page.select(".govuk-button")

      button.size() mustBe 1
      button.first().text() mustBe "Confirm and send"
      button.first().attr("type") mustBe "submit"
    }
  }
}
