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

import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.Application
import play.api.http.Status
import play.api.inject.bind
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.sdecstridefrontend.controllers.routes as appRoutes
import uk.gov.hmrc.sdecstridefrontend.fixtures.ThreadFixtures
import uk.gov.hmrc.sdecstridefrontend.forms.StaffAuth
import uk.gov.hmrc.sdecstridefrontend.infrastructure.{TestSessionRepository, TestStrideAuth}
import uk.gov.hmrc.sdecstridefrontend.models.TestStaff
import uk.gov.hmrc.sdecstridefrontend.repositories.SessionRepositoryAlgebra
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra

class CheckYourAnswersControllerSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  val sessionRepository: TestSessionRepository =
    new TestSessionRepository(Some(ThreadFixtures.userAnswersWithAllPages()))

  val application: Application = new GuiceApplicationBuilder()
    .overrides(
      bind[SessionRepositoryAlgebra].toInstance(sessionRepository),
      bind[StrideAuthAlgebra].to[TestStrideAuth],
      bind[StaffAuth].toInstance(TestStaff.standardStaff)
    )
    .build()

  val controller: CheckYourAnswersController = application.injector.instanceOf[CheckYourAnswersController]

  val sessionRepositoryWithMissingAnswers: TestSessionRepository =
    new TestSessionRepository(Some(ThreadFixtures.userAnswersWithRecipient))

  val applicationWithMissingAnswers: Application = new GuiceApplicationBuilder()
    .overrides(
      bind[SessionRepositoryAlgebra].toInstance(sessionRepositoryWithMissingAnswers),
      bind[StrideAuthAlgebra].to[TestStrideAuth],
      bind[StaffAuth].toInstance(TestStaff.standardStaff)
    )
    .build()

  val controllerWithMissingAnswers: CheckYourAnswersController =
    applicationWithMissingAnswers.injector.instanceOf[CheckYourAnswersController]

  "onPageLoad" when {
    "return the check your answers page" in {
      val result = controller.onPageLoad(FakeRequest("GET", "/create-thread/check-your-answers"))

      status(result) mustBe Status.OK
      contentType(result) mustBe Some("text/html")
      charset(result) mustBe Some("utf-8")
    }

    "redirect to journey recovery when an answer is missing" in {
      val result = controllerWithMissingAnswers.onPageLoad(FakeRequest("GET", "/create-thread/check-your-answers"))

      status(result) mustBe Status.SEE_OTHER
      redirectLocation(result) mustBe Some(appRoutes.JourneyRecoveryController.onPageLoad().url)
    }
  }

  "onSubmit" must {
    "redirect to the Thread View page with example threadRef until the countdown page and backend exists" in {
      val result = controller.onSubmit(FakeRequest("POST", "/create-thread/check-your-answers"))

      status(result) mustBe Status.SEE_OTHER
      redirectLocation(result) mustBe Some(appRoutes.ThreadViewController.onPageLoad("KL897865432211").url)
    }
  }

}
