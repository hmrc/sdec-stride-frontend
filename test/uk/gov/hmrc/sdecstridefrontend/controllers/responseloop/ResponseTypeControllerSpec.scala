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
import uk.gov.hmrc.sdecstridefrontend.controllers.responseloop.routes as responseRoutes
import uk.gov.hmrc.sdecstridefrontend.controllers.routes as appRoutes
import uk.gov.hmrc.sdecstridefrontend.forms.StaffAuth
import uk.gov.hmrc.sdecstridefrontend.infrastructure.TestStrideAuth
import uk.gov.hmrc.sdecstridefrontend.models.TestStaff
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra

class ResponseTypeControllerSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  override def fakeApplication(): Application =
    new GuiceApplicationBuilder()
      .overrides(
        bind[StrideAuthAlgebra].to[TestStrideAuth],
        bind[StaffAuth].toInstance(TestStaff.standardStaff)
      )
      .build()

  private val controller = app.injector.instanceOf[ResponseTypeController]

  private val threadRef = "KL897865432211"
  private val path      = s"/threads/$threadRef/response-type"

  private val devInProgress = appRoutes.DevelopmentInProgressController.onPageLoad().url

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

    "return BAD_REQUEST when no response type is selected" in {
      val result = controller.onSubmit(threadRef)(FakeRequest("POST", path))

      status(result) mustBe Status.BAD_REQUEST
    }

    val sendAndRequestMessage = responseRoutes.SendAndRequestMessageController.onPageLoad(threadRef).url

    // TODO: point each option at its real page as those pages are built
    Seq(
      "Send"                   -> devInProgress,
      "Request"                -> appRoutes.ThreadViewController.onPageLoad("KL897865432213").url,
      "SendAndRequest"         -> devInProgress,
      "Update"                 -> responseRoutes.SendUpdateController.onPageLoad(threadRef).url,
      "SendAndRequestAMessage" -> sendAndRequestMessage,
      "Resolve"                -> responseRoutes.ResolveThreadController.onPageLoad(threadRef).url
    ).foreach { (option, expectedRedirect) =>
      s"redirect to the correct page when $option is selected" in {
        val result =
          controller.onSubmit(threadRef)(
            FakeRequest("POST", path)
              .withFormUrlEncodedBody("responseType" -> option)
          )

        status(result) mustBe Status.SEE_OTHER
        redirectLocation(result) mustBe Some(expectedRedirect)
      }
    }

  }
}
