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

package uk.gov.hmrc.sdecstridefrontend.infrastructure

import uk.gov.hmrc.sdecstridefrontend.forms.UserAnswers
import uk.gov.hmrc.sdecstridefrontend.repositories.SessionRepositoryAlgebra

import scala.concurrent.{Future, Promise}

class TestSessionRepository(draft: Option[UserAnswers] = None) extends SessionRepositoryAlgebra {

  val setCalled:   Promise[UserAnswers] = Promise[UserAnswers]()
  val clearCalled: Promise[Unit]        = Promise[Unit]()

  override def get(id: String): Future[Option[UserAnswers]] = Future.successful(draft)

  override def set(answers: UserAnswers): Future[Boolean] = {
    setCalled.trySuccess(answers)
    Future.successful(true)
  }

  override def clear(id: String): Future[Boolean] = {
    clearCalled.trySuccess(())
    Future.successful(true)
  }

  override def keepAlive(id: String): Future[Boolean] = ???

}
