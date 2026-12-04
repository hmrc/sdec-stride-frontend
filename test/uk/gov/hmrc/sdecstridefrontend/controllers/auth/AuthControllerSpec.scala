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

package uk.gov.hmrc.sdecstridefrontend.controllers.auth

import org.scalatest.concurrent.ScalaFutures
import org.scalatest.matchers.should.Matchers
import org.scalatest.time.{Millis, Seconds, Span}
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.Application
import play.api.inject.bind
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.test.*
import play.api.test.Helpers.*
import uk.gov.hmrc.sdecstridefrontend.forms.*
import uk.gov.hmrc.sdecstridefrontend.infrastructure.TestStrideAuth
import uk.gov.hmrc.sdecstridefrontend.models.{StaffAuth, TestStaff}
import uk.gov.hmrc.sdecstridefrontend.repositories.SessionRepositoryAlgebra
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra

import scala.concurrent.{Future, Promise}

class AuthControllerSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite with ScalaFutures {
  implicit override val patienceConfig: PatienceConfig =
    PatienceConfig(timeout = Span(5, Seconds), interval = Span(100, Millis))

  val sessionRepository = new TestSessionRepository()

  val application: Application = new GuiceApplicationBuilder()
    .overrides(
      bind[SessionRepositoryAlgebra].toInstance(sessionRepository),
      bind[StrideAuthAlgebra].to[TestStrideAuth],
      bind[StaffAuth].toInstance(TestStaff.standardStaff)
    )
    .build()

  val controller: AuthController = application.injector.instanceOf[AuthController]

  "Auth Controller" should {
    "SignOut with survey" in {
      val request = FakeRequest(GET, routes.AuthController.signOut().url)
      val result  = controller.signOut()(request)
      status(result) shouldBe SEE_OTHER
      whenReady(sessionRepository.clearCalled.future) { _ =>
        succeed
      }
    }

    "SignOut without survey" in {
      val request = FakeRequest(GET, routes.AuthController.signOutNoSurvey().url)
      val result  = controller.signOutNoSurvey()(request)
      status(result) shouldBe SEE_OTHER
      whenReady(sessionRepository.clearCalled.future) { _ =>
        succeed
      }
    }
  }

}

private class TestSessionRepository extends SessionRepositoryAlgebra {
  val clearCalled: Promise[Unit] = Promise[Unit]()

  override def clear(id: String): scala.concurrent.Future[Boolean] = {
    clearCalled.trySuccess(())
    Future.successful(true)
  }

  override def get(id: String): Future[Option[UserAnswers]] = ???

  override def keepAlive(id: String): scala.concurrent.Future[Boolean] = ???

  override def set(answers: UserAnswers): Future[Boolean] = ???
}
