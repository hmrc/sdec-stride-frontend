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
import play.api.Application
import play.api.http.Status
import play.api.inject.bind
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.sdecstridefrontend.fixtures.ThreadFixtures
import uk.gov.hmrc.sdecstridefrontend.forms.{StaffAuth, ThreadTypeOptions}
import uk.gov.hmrc.sdecstridefrontend.infrastructure.{TestSessionRepository, TestStrideAuth}
import uk.gov.hmrc.sdecstridefrontend.models.TestStaff
import uk.gov.hmrc.sdecstridefrontend.pages.ThreadTypePage
import uk.gov.hmrc.sdecstridefrontend.repositories.SessionRepositoryAlgebra
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra

class ThreadTypeControllerSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite with ScalaFutures {

  val sessionRepository: TestSessionRepository = new TestSessionRepository(Some(ThreadFixtures.userAnswers))

  val application: Application = new GuiceApplicationBuilder()
    .overrides(
      bind[SessionRepositoryAlgebra].toInstance(sessionRepository),
      bind[StrideAuthAlgebra].to[TestStrideAuth],
      bind[StaffAuth].toInstance(TestStaff.standardStaff)
    )
    .build()

  val controller: ThreadTypeController = application.injector.instanceOf[ThreadTypeController]

  "onPageLoad" should {
    "return the thread type page" in {
      val result = controller.onPageLoad(FakeRequest("GET", "/create-thread/thread-type"))

      status(result) mustBe Status.OK
      contentType(result) mustBe Some("text/html")
      charset(result) mustBe Some("utf-8")
    }
  }

  "onSubmit" should {
    "save the answer and redirect to the thread details when Request is selected" in {
      val request =
        FakeRequest("POST", "/create-thread/thread-type").withFormUrlEncodedBody("threadType" -> "Request")

      val result = controller.onSubmit(request)

      status(result) mustBe Status.SEE_OTHER
      redirectLocation(result) mustBe Some(routes.ThreadDetailsController.onPageLoad().url)

      whenReady(sessionRepository.setCalled.future) { userAnswers =>
        userAnswers.get(ThreadTypePage) mustBe Some(ThreadTypeOptions.Request)
      }
    }

    Seq("Send", "SendAndRequest").foreach { threadType =>
      s"redirect back to the thread type selection when $threadType is selected" in {
        val request =
          FakeRequest("POST", "/create-thread/thread-type").withFormUrlEncodedBody("threadType" -> threadType)

        val result = controller.onSubmit(request)

        status(result) mustBe Status.SEE_OTHER
        redirectLocation(result) mustBe Some(routes.ThreadTypeController.onPageLoad().url)
      }
    }

    "return 400 when no thread type is selected" in {
      val request = FakeRequest("POST", "/create-thread/thread-type").withFormUrlEncodedBody()
      val result  = controller.onSubmit(request)

      status(result) mustBe Status.BAD_REQUEST
    }
  }

}
