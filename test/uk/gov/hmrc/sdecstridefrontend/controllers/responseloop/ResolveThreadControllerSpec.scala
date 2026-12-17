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
import uk.gov.hmrc.sdecstridefrontend.controllers.responseloop.routes
import uk.gov.hmrc.sdecstridefrontend.forms.StaffAuth
import uk.gov.hmrc.sdecstridefrontend.infrastructure.TestStrideAuth
import uk.gov.hmrc.sdecstridefrontend.models.TestStaff
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra

class ResolveThreadControllerSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  override def fakeApplication(): Application =
    new GuiceApplicationBuilder()
      .overrides(
        bind[StrideAuthAlgebra].to[TestStrideAuth],
        bind[StaffAuth].toInstance(TestStaff.standardStaff)
      )
      .build()

  private val controller = app.injector.instanceOf[ResolveThreadController]

  private val threadRef = "KL897865432211"
  private val path      = s"/threads/$threadRef/resolve-thread"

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

    "return BAD_REQUEST when neither Yes nor No is selected" in {
      val result = controller.onSubmit(threadRef)(FakeRequest("POST", path))

      status(result) mustBe Status.BAD_REQUEST
    }

    "return BAD_REQUEST when Yes is selected without a message" in {
      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody("addMessage" -> "true")
        )

      status(result) mustBe Status.BAD_REQUEST
    }

    "return BAD_REQUEST when Yes is selected with an empty message" in {
      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody(
              "addMessage" -> "true",
              "message"    -> ""
            )
        )

      status(result) mustBe Status.BAD_REQUEST
    }

    "return BAD_REQUEST when Yes is selected with a message exceeding 1000 characters" in {
      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody(
              "addMessage" -> "true",
              "message"    -> ("a" * 1001)
            )
        )

      status(result) mustBe Status.BAD_REQUEST
    }

    "redirect to Check Your Answers Page when Yes is selected with a valid message" in {
      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody(
              "addMessage" -> "true",
              "message"    -> "Example resolve thread message"
            )
        )

      status(result) mustBe Status.SEE_OTHER
      redirectLocation(result) mustBe Some(routes.CheckYourAnswersController.onPageLoad(threadRef).url)
    }

    "redirect to Check Your Answers Page when No is selected" in {
      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody("addMessage" -> "false")
        )

      status(result) mustBe Status.SEE_OTHER
      redirectLocation(result) mustBe Some(routes.CheckYourAnswersController.onPageLoad(threadRef).url)
    }

  }
}
