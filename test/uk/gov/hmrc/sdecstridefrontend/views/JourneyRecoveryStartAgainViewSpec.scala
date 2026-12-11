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
import org.scalatest.matchers.must.Matchers.mustBe
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.i18n.MessagesApi
import play.api.test.FakeRequest
import uk.gov.hmrc.sdecstridefrontend.controllers.routes as appRoutes
import uk.gov.hmrc.sdecstridefrontend.views.html.JourneyRecoveryStartAgainView

class JourneyRecoveryStartAgainViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val view     = app.injector.instanceOf[JourneyRecoveryStartAgainView]
  private val request  = FakeRequest("GET", "/there-is-a-problem")
  private val messages = app.injector.instanceOf[MessagesApi].preferred(request)

  private val page: Document = Jsoup.parse(view()(using request, messages).body)

  val pageTitle = "Sorry, there is a problem with the service"

  "JourneyRecoveryStartAgainView" should {
    "have the title in the page" in {
      page.title() mustBe s"$pageTitle - sdec-stride-frontend - GOV.UK"
    }

    "have a unique H1 heading" in {
      val h1Elements = page.getElementsByTag("h1")

      h1Elements.size() mustBe 1
      h1Elements.text() mustBe pageTitle
    }

    "have a start again button that links to the workspace" in {
      val button = page.select("a.govuk-button")

      button.text() mustBe "Start again"
      button.attr("href") mustBe appRoutes.WorkspaceController.onPageLoad.url
    }
  }

}
