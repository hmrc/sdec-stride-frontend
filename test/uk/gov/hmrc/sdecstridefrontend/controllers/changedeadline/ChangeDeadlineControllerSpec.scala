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

package uk.gov.hmrc.sdecstridefrontend.controllers.changedeadline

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
import uk.gov.hmrc.sdecstridefrontend.forms.{ChangeDeadlineReason, StaffAuth}
import uk.gov.hmrc.sdecstridefrontend.infrastructure.TestStrideAuth
import uk.gov.hmrc.sdecstridefrontend.models.TestStaff
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra

import java.time.LocalDate

class ChangeDeadlineControllerSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  override def fakeApplication(): Application =
    new GuiceApplicationBuilder()
      .overrides(
        bind[StrideAuthAlgebra].to[TestStrideAuth],
        bind[StaffAuth].toInstance(TestStaff.standardStaff)
      )
      .build()

  private val controller = app.injector.instanceOf[ChangeDeadlineController]

  private val threadRef = "KL897865432211"
  private val path      = s"/threads/$threadRef/change-deadline"

  private val tomorrow = LocalDate.now().plusDays(1)

  private def validData: Seq[(String, String)] =
    Seq(
      "newDeadline.day"   -> tomorrow.getDayOfMonth.toString,
      "newDeadline.month" -> tomorrow.getMonthValue.toString,
      "newDeadline.year"  -> tomorrow.getYear.toString,
      "reason"            -> ChangeDeadlineReason.InternalProcess.toString,
      "addMessage"        -> "true",
      "message"           -> "Valid message"
    )

  "onPageLoad" should {

    "return 200 with HTML content" in {
      val result = controller.onPageLoad(threadRef)(FakeRequest("GET", path))

      status(result) mustBe Status.OK
      contentType(result) mustBe Some("text/html")
      charset(result) mustBe Some("utf-8")
    }
  }

  "onSubmit" should {

    "return BAD_REQUEST when no form data is provided" in {
      val result = controller.onSubmit(threadRef)(FakeRequest("POST", path))

      status(result) mustBe Status.BAD_REQUEST
    }

    "return BAD_REQUEST when the new deadline is missing" in {
      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody(
              validData.filterNot(_._1.startsWith("newDeadline"))*
            )
        )

      status(result) mustBe Status.BAD_REQUEST
    }

    "return BAD_REQUEST when the new deadline is today" in {
      val today = LocalDate.now()

      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody(
              validData.map {
                case ("newDeadline.day", _)   => "newDeadline.day"   -> today.getDayOfMonth.toString
                case ("newDeadline.month", _) => "newDeadline.month" -> today.getMonthValue.toString
                case ("newDeadline.year", _)  => "newDeadline.year"  -> today.getYear.toString
                case entry                    => entry
              }*
            )
        )

      status(result) mustBe Status.BAD_REQUEST
    }

    "return BAD_REQUEST when no reason is selected" in {
      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody(
              validData.filterNot(_._1 == "reason")*
            )
        )

      status(result) mustBe Status.BAD_REQUEST
    }

    "return BAD_REQUEST when neither Yes nor No is selected" in {
      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody(
              validData.filterNot(_._1 == "addMessage")*
            )
        )

      status(result) mustBe Status.BAD_REQUEST
    }

    "return BAD_REQUEST when Yes is selected without a message" in {
      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody(
              validData.filterNot(_._1 == "message")*
            )
        )

      status(result) mustBe Status.BAD_REQUEST
    }

    "return BAD_REQUEST when Yes is selected with a message exceeding 1000 characters" in {
      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody(
              validData.map {
                case ("message", _) => "message" -> ("a" * 1001)
                case entry          => entry
              }*
            )
        )

      status(result) mustBe Status.BAD_REQUEST
    }

    "redirect to Development In Progress when Yes is selected with valid data" in {
      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody(validData*)
        )

      status(result) mustBe Status.SEE_OTHER
      redirectLocation(result) mustBe Some(
        appRoutes.DevelopmentInProgressController.onPageLoad().url
      )
    }

    "redirect to Development In Progress when No is selected" in {
      val result =
        controller.onSubmit(threadRef)(
          FakeRequest("POST", path)
            .withFormUrlEncodedBody(
              validData
                .map {
                  case ("addMessage", _) => "addMessage" -> "false"
                  case entry             => entry
                }
                .filterNot(_._1 == "message")*
            )
        )

      status(result) mustBe Status.SEE_OTHER
      redirectLocation(result) mustBe Some(
        appRoutes.DevelopmentInProgressController.onPageLoad().url
      )
    }
  }
}
