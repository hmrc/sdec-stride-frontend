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

package uk.gov.hmrc.sdecstridefrontend.repositories

import org.mongodb.scala.model.Filters
import org.scalatest.OptionValues
import org.scalatest.concurrent.{IntegrationPatience, ScalaFutures}
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.Configuration
import play.api.libs.json.Json
import uk.gov.hmrc.mongo.test.DefaultPlayMongoRepositorySupport
import uk.gov.hmrc.sdecstridefrontend.config.AppConfig
import uk.gov.hmrc.sdecstridefrontend.forms.UserAnswers

import java.time.temporal.ChronoUnit
import java.time.{Clock, Instant, ZoneOffset}
import scala.concurrent.ExecutionContext.Implicits.global

class SessionRepositorySpec
    extends AnyWordSpec
    with Matchers
    with ScalaFutures
    with IntegrationPatience
    with OptionValues
    with DefaultPlayMongoRepositorySupport[UserAnswers] {

  private val now:   Instant = Instant.now().truncatedTo(ChronoUnit.MILLIS)
  private val clock: Clock   = Clock.fixed(now, ZoneOffset.UTC)

  private val userAnswers: UserAnswers = UserAnswers(
    id = "test-id",
    data = Json.obj("some-key" -> "some value"),
    lastUpdated = Instant.ofEpochSecond(1)
  )

  override protected val databaseName: String = "test-sdec-stride-frontend-SessionRepositorySpec"

  override protected val repository: SessionRepository =
    SessionRepository(mongoComponent, AppConfig(Configuration("mongodb.timeToLiveInSeconds" -> 900)), clock)

  private def storedUserAnswers(id: String): Option[UserAnswers] =
    find(Filters.equal("_id", id)).futureValue.headOption

  "SessionRepository.set" must {
    "save the user answers and stamp lastUpdated with 'now'" in {
      repository.set(userAnswers).futureValue mustBe true

      storedUserAnswers(userAnswers.id).value mustBe userAnswers.copy(lastUpdated = now)
    }

    "replace the user answers already saved for the same id" in {
      insert(userAnswers).futureValue

      val updatedUserAnswers = userAnswers.copy(data = Json.obj("some-key" -> "another value"))

      repository.set(updatedUserAnswers).futureValue mustBe true

      storedUserAnswers(userAnswers.id).value mustBe updatedUserAnswers.copy(lastUpdated = now)
    }
  }

  "SessionRepository.get" must {
    "return the user answers and refresh lastUpdated to 'now'" in {
      insert(userAnswers).futureValue

      repository.get(userAnswers.id).futureValue.value mustBe userAnswers.copy(lastUpdated = now)
    }

    "return None when there is no record for the id" in {
      repository.get("non-existent-id").futureValue mustBe None
    }
  }

  "SessionRepository.keepAlive" must {
    "refresh lastUpdated to 'now' and return true" in {
      insert(userAnswers).futureValue

      repository.keepAlive(userAnswers.id).futureValue mustBe true

      storedUserAnswers(userAnswers.id).value mustBe userAnswers.copy(lastUpdated = now)
    }

    "return true when there is no record for the id" in {
      repository.keepAlive("non-existent-id").futureValue mustBe true
    }
  }

  "SessionRepository.clear" must {
    "remove the user answers and return true" in {
      insert(userAnswers).futureValue

      repository.clear(userAnswers.id).futureValue mustBe true

      storedUserAnswers(userAnswers.id) mustBe None
    }

    "return true when there is no record for the id" in {
      repository.clear("non-existent-id").futureValue mustBe true
    }
  }

}
