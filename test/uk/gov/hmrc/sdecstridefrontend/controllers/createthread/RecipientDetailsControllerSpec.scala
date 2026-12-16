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

package uk.gov.hmrc.sdecstridefrontend.controllers.createthread

import org.scalatest.concurrent.ScalaFutures
import org.scalatest.matchers.must.Matchers.mustBe
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.http.Status
import play.api.inject.bind
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.api.{Application, inject}
import uk.gov.hmrc.sdecstridefrontend.fixtures.ThreadFixtures
import uk.gov.hmrc.sdecstridefrontend.forms.{RecipientDetails, StaffAuth, UserAnswers}
import uk.gov.hmrc.sdecstridefrontend.infrastructure.{TestSessionRepository, TestStrideAuth}
import uk.gov.hmrc.sdecstridefrontend.models.TestStaff
import uk.gov.hmrc.sdecstridefrontend.pages.RecipientDetailsPage
import uk.gov.hmrc.sdecstridefrontend.repositories.SessionRepositoryAlgebra
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra

class RecipientDetailsControllerSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite with ScalaFutures {

  val sessionRepository: TestSessionRepository = new TestSessionRepository()

  val application: Application = new GuiceApplicationBuilder()
    .overrides(
      bind[SessionRepositoryAlgebra].toInstance(sessionRepository),
      bind[StrideAuthAlgebra].to[TestStrideAuth],
      bind[StaffAuth].toInstance(TestStaff.standardStaff)
    )
    .build()

  val controller: RecipientDetailsController = application.injector.instanceOf[RecipientDetailsController]

  "onPageLoad" should {
    "return the recipient details page" in {
      val result = controller.onPageLoad(FakeRequest("GET", "/create-thread/recipient-details"))

      status(result) mustBe Status.OK
      contentType(result) mustBe Some("text/html")
      charset(result) mustBe Some("utf-8")
    }
  }

  "onSubmit" should {
    "save the answers and redirect to the thread type selection when the form is valid" in {
      val request =
        FakeRequest("POST", "/create-thread/recipient-details")
          .withFormUrlEncodedBody(ThreadFixtures.recipientDetailsFormData()*)

      val result = controller.onSubmit()(request)

      status(result) mustBe Status.SEE_OTHER
      redirectLocation(result) mustBe Some(routes.ThreadTypeController.onPageLoad().url)

      whenReady(sessionRepository.setCalled.future) { userAnswers =>
        userAnswers.get(RecipientDetailsPage) mustBe Some(ThreadFixtures.recipientWithCase)
      }
    }

    "redirect to the thread type selection when there is no related case" in {
      val request =
        FakeRequest("POST", "/create-thread/recipient-details")
          .withFormUrlEncodedBody(ThreadFixtures.recipientDetailsFormData(ThreadFixtures.recipientWithoutCase)*)

      val result = controller.onSubmit()(request)

      status(result) mustBe Status.SEE_OTHER
      redirectLocation(result) mustBe Some(routes.ThreadTypeController.onPageLoad().url)
    }

    "return 400 when the form is invalid" in {
      val request = FakeRequest("POST", "/create-thread/recipient-details").withFormUrlEncodedBody()
      val result  = controller.onSubmit()(request)

      status(result) mustBe Status.BAD_REQUEST
    }

    Seq(
      "the case reference is missing"             -> "",
      "the case reference has invalid characters" -> "CS~123!#"
    ).foreach { (scenario, reference) =>
      s"return 400 when $scenario" in {
        val recipientDetails: RecipientDetails = ThreadFixtures.recipientWithCaseReference(reference)
        val request =
          FakeRequest("POST", "/create-thread/recipient-details")
            .withFormUrlEncodedBody(ThreadFixtures.recipientDetailsFormData(recipientDetails)*)

        status(controller.onSubmit()(request)) mustBe Status.BAD_REQUEST
      }
    }
  }

}
