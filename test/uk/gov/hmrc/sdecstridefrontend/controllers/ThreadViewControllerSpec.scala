package uk.gov.hmrc.sdecstridefrontend.controllers

import org.scalatest.matchers.must.Matchers.mustBe
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.Application
import play.api.http.Status
import play.api.inject.bind
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.sdecstridefrontend.forms.StaffAuth
import uk.gov.hmrc.sdecstridefrontend.infrastructure.TestStrideAuth
import uk.gov.hmrc.sdecstridefrontend.models.TestStaff
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra

class ThreadViewControllerSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  override def fakeApplication(): Application =
    new GuiceApplicationBuilder()
      .overrides(
        bind[StrideAuthAlgebra].to[TestStrideAuth],
        bind[StaffAuth].toInstance(TestStaff.standardStaff)
      )
      .build()

  private val controller = app.injector.instanceOf[ThreadViewController]

  private val threadRef = "KL897865432211"
  private val path      = s"/threads/$threadRef"

  "onPageLoad" should {

    "return 200" in {
      val result = controller.onPageLoad(threadRef)(FakeRequest("GET", path))
      status(result) mustBe Status.OK
    }

    "return HTML" in {
      val result = controller.onPageLoad(threadRef)(FakeRequest("GET", path))
      contentType(result) mustBe Some("text/html")
      charset(result) mustBe Some("utf-8")
    }

  }

}
