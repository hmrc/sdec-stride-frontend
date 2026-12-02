package uk.gov.hmrc.sdecstridefrontend.controllers

import org.jsoup.Jsoup
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.test.FakeRequest
import play.api.test.Helpers.*

class DevelopmentInProgressControllerSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val controller = app.injector.instanceOf[DevelopmentInProgressController]
  private val request    = FakeRequest(routes.DevelopmentInProgressController.onPageLoad())

  "onPageLoad" must {
    "return 200 with HTML" in {
      val result = controller.onPageLoad()(request)

      status(result) mustBe OK
      contentType(result) mustBe Some("text/html")
      charset(result) mustBe Some("utf-8")
    }

    "tell the user that development is in progress" in {
      val page = Jsoup.parse(contentAsString(controller.onPageLoad()(request)))

      page.title() must startWith("Development in progress")
      page.getElementsByTag("h1").text() mustBe "Development in progress"
    }
  }

}
