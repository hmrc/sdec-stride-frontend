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

package uk.gov.hmrc.sdecstridefrontend.controllers.actions

import org.scalatest.concurrent.ScalaFutures
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.http.Status
import play.api.test.FakeRequest
import play.api.test.Helpers.LOCATION
import uk.gov.hmrc.sdecstridefrontend.controllers.routes
import uk.gov.hmrc.sdecstridefrontend.fixtures.ThreadFixtures
import uk.gov.hmrc.sdecstridefrontend.models.requests.OptionalDataRequest

import scala.concurrent.ExecutionContext

class DataRequiredActionSpec extends AnyWordSpec with Matchers with ScalaFutures {

  private given ExecutionContext = ExecutionContext.global

  private val action = DataRequiredActionImpl()

  "requireData" should {
    "build a data request with the answers when there are answers in the request" in {
      val request = OptionalDataRequest(FakeRequest(), ThreadFixtures.userAnswers.id, Some(ThreadFixtures.userAnswers))

      val result = action.requireData(request).futureValue

      result.map(_.userAnswers) mustBe Right(ThreadFixtures.userAnswers)
    }

    "redirect to journey recovery when there are no answers in the request" in {
      val request = OptionalDataRequest(FakeRequest(), ThreadFixtures.userAnswers.id, None)

      val result = action.requireData(request).futureValue

      result.left.map(redirect => (redirect.header.status, redirect.header.headers.get(LOCATION))) mustBe
        Left((Status.SEE_OTHER, Some(routes.JourneyRecoveryController.onPageLoad().url)))
    }
  }

}
