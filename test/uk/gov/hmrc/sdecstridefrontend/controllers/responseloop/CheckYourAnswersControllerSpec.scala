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
import uk.gov.hmrc.sdecstridefrontend.controllers.routes as appRoutes
import uk.gov.hmrc.sdecstridefrontend.forms.ResponseTypeOptions
import uk.gov.hmrc.sdecstridefrontend.forms.StaffAuth
import uk.gov.hmrc.sdecstridefrontend.forms.ThreadDetails
import uk.gov.hmrc.sdecstridefrontend.infrastructure.TestStrideAuth
import uk.gov.hmrc.sdecstridefrontend.models.TestStaff
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra
import uk.gov.hmrc.sdecstridefrontend.session.CreateThreadSession

import java.time.LocalDate

class CheckYourAnswersControllerSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  override def fakeApplication(): Application =
    new GuiceApplicationBuilder()
      .overrides(
        bind[StrideAuthAlgebra].to[TestStrideAuth],
        bind[StaffAuth].toInstance(TestStaff.standardStaff)
      )
      .build()

  private val controller = app.injector.instanceOf[CheckYourAnswersController]

  private val threadRef    = "KL897865432211"
  private val path         = s"/threads/$threadRef/check-your-answers"
  private val validSession =
    CreateThreadSession.responseTypeEntries(
      ResponseTypeOptions.SendAndRequestAMessage
    ) ++
      CreateThreadSession.threadDetailsEntries(
        ThreadDetails(
          "Test message",
          LocalDate.of(2027, 1, 1)
        )
      )

  "onPageLoad" should {

    "return 200 when session data exists" in {

      val request = FakeRequest("GET", path).withSession(validSession*)

      val result = controller.onPageLoad(threadRef)(request)

      status(result) mustBe Status.OK
    }

    "return 200 for Update response type when session data exists" in {

      val request = FakeRequest("GET", path)
        .withSession(
          CreateThreadSession.responseTypeEntries(ResponseTypeOptions.Update) ++
            CreateThreadSession.updateMessageEntries("Update message"): _*
        )

      val result = controller.onPageLoad(threadRef)(request)

      status(result) mustBe Status.OK
    }

    "redirect to Workspace when response type is unsupported" in {

      val request =
        FakeRequest("GET", path).withSession(CreateThreadSession.responseTypeEntries(ResponseTypeOptions.Resolve)*)

      val result = controller.onPageLoad(threadRef)(request)

      status(result) mustBe Status.SEE_OTHER

      redirectLocation(result) mustBe Some(appRoutes.WorkspaceController.onPageLoad.url)
    }

    "redirect to Workspace when required session data is missing" in {

      val result = controller.onPageLoad(threadRef)(FakeRequest("GET", path))

      status(result) mustBe Status.SEE_OTHER

      redirectLocation(result) mustBe Some(appRoutes.WorkspaceController.onPageLoad.url)
    }

    "return HTML" in {

      val request =
        FakeRequest("GET", path).withSession(validSession*)

      val result = controller.onPageLoad(threadRef)(request)

      contentType(result) mustBe Some("text/html")
      charset(result) mustBe Some("utf-8")
    }
  }

  "onSubmit" should {

    "redirect to Development In Progress" in {

      val result = controller.onSubmit(threadRef)(FakeRequest("POST", path).withSession(validSession*))

      status(result) mustBe Status.SEE_OTHER

      redirectLocation(result) mustBe Some(
        appRoutes.ThreadViewController
          .onPageLoad(threadRef)
          .url
      )
    }
  }
}
