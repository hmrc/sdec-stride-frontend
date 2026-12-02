package uk.gov.hmrc.sdecstridefrontend.controllers.responseloop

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
import uk.gov.hmrc.sdecstridefrontend.controllers.routes as appRoutes
import uk.gov.hmrc.sdecstridefrontend.forms.StaffAuth
import uk.gov.hmrc.sdecstridefrontend.infrastructure.TestStrideAuth
import uk.gov.hmrc.sdecstridefrontend.models.TestStaff
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra

class SendUpdateControllerSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  override def fakeApplication(): Application =
    new GuiceApplicationBuilder()
      .overrides(
        bind[StrideAuthAlgebra].to[TestStrideAuth],
        bind[StaffAuth].toInstance(TestStaff.standardStaff)
      )
      .build()

  private val controller = app.injector.instanceOf[SendUpdateController]

  private val threadRef = "KL897865432211"
  private val path      = s"/threads/$threadRef/send-update"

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

  "onSubmit" should {

    "return BAD_REQUEST when no update message is given" in {
      val result = controller.onSubmit(threadRef)(FakeRequest("POST", path))
      status(result) mustBe Status.BAD_REQUEST
    }

    "redirect to Check Your Answers Page" in {
      val message = "Example update message"

      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody("message" -> message)
        )

      status(result) mustBe Status.SEE_OTHER
      // TODO - redirect to the responseloop/CheckYourAnswersView Page when it is built
      redirectLocation(result) mustBe Some(appRoutes.DevelopmentInProgressController.onPageLoad().url)
    }
  }

}
