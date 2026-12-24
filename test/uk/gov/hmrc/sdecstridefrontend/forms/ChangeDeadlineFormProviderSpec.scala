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

package uk.gov.hmrc.sdecstridefrontend.forms

import org.scalatest.OptionValues.convertOptionToValuable
import org.scalatest.matchers.must.Matchers.mustBe
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.i18n.{Lang, MessagesImpl}
import play.api.test.Helpers.stubMessagesApi
import uk.gov.hmrc.sdecstridefrontend.forms.models.ChangeDeadline

import java.time.LocalDate

class ChangeDeadlineFormProviderSpec extends AnyWordSpec with Matchers {

  given messages: play.api.i18n.Messages = MessagesImpl(Lang("en"), stubMessagesApi())

  private val form = new ChangeDeadlineFormProvider()()

  private val tomorrow = LocalDate.now().plusDays(1)

  private def validData: Map[String, String] =
    Map(
      "newDeadline.day"   -> tomorrow.getDayOfMonth.toString,
      "newDeadline.month" -> tomorrow.getMonthValue.toString,
      "newDeadline.year"  -> tomorrow.getYear.toString,
      "reason"            -> ChangeDeadlineReason.InternalProcess.toString,
      "addMessage"        -> "true",
      "message"           -> "Valid message"
    )

  "ChangeDeadlineFormProvider" should {

    "bind valid data when Yes is selected with a message" in {
      val result = form.bind(validData)

      result.hasErrors mustBe false
      result.get mustBe ChangeDeadline(
        newDeadline = tomorrow,
        reason = ChangeDeadlineReason.InternalProcess,
        addMessage = true,
        message = Some("Valid message")
      )
    }

    "bind valid data when No is selected without a message" in {
      val result =
        form.bind(
          validData.updated("addMessage", "false") - "message"
        )

      result.hasErrors mustBe false
      result.get.message mustBe None
    }

    "fail when the new deadline is missing" in {
      val result =
        form.bind(
          validData -- Seq(
            "newDeadline.day",
            "newDeadline.month",
            "newDeadline.year"
          )
        )

      result.hasErrors mustBe true
      result.error("newDeadline").value.message mustBe
        "label.enter_the_day_month_and_year"
    }

    "fail when the new deadline is invalid" in {
      val result =
        form.bind(
          validData
            .updated("newDeadline.day", "31")
            .updated("newDeadline.month", "2")
        )

      result.hasErrors mustBe true
      result.error("newDeadline.day").value.message mustBe
        "label.enter_a_valid_new_deadline"
    }

    "fail when the new deadline is in the past" in {
      val yesterday = LocalDate.now().minusDays(1)

      val result =
        form.bind(
          validData
            .updated("newDeadline.day", yesterday.getDayOfMonth.toString)
            .updated("newDeadline.month", yesterday.getMonthValue.toString)
            .updated("newDeadline.year", yesterday.getYear.toString)
        )

      result.hasErrors mustBe true
      result.errors.map(_.message) should contain(
        "label.the_new_deadline_must_be_in_the_future"
      )
    }

    "fail when the new deadline is today" in {
      val today = LocalDate.now()

      val result =
        form.bind(
          validData
            .updated("newDeadline.day", today.getDayOfMonth.toString)
            .updated("newDeadline.month", today.getMonthValue.toString)
            .updated("newDeadline.year", today.getYear.toString)
        )

      result.hasErrors mustBe true
      result.errors.map(_.message) should contain(
        "label.the_new_deadline_must_be_in_the_future"
      )
    }

    "allow tomorrow as the new deadline" in {
      val result = form.bind(validData)

      result.hasErrors mustBe false
    }

    "fail when no reason is selected" in {
      val result = form.bind(validData - "reason")

      result.hasErrors mustBe true
      result.error("reason").isDefined mustBe true
    }

    "fail when an invalid reason is selected" in {
      val result = form.bind(validData.updated("reason", "InvalidReason"))

      result.hasErrors mustBe true
      result.error("reason").isDefined mustBe true
    }

    "fail when neither Yes nor No is selected" in {
      val result = form.bind(validData - "addMessage")

      result.hasErrors mustBe true
      result.error("addMessage").value.message mustBe
        "label.select_whether_to_add_a_message"
    }

    "fail when Yes is selected and message is missing" in {
      val result = form.bind(validData - "message")

      result.hasErrors mustBe true
      result.errors.map(_.message) should contain(
        "label.enter_a_message"
      )
    }

    "fail when Yes is selected and message is empty" in {
      val result = form.bind(validData.updated("message", ""))

      result.hasErrors mustBe true
      result.errors.map(_.message) should contain(
        "label.enter_a_message"
      )
    }

    "fail when Yes is selected and message contains only whitespace" in {
      val result = form.bind(validData.updated("message", " "))

      result.hasErrors mustBe true
      result.errors.map(_.message) should contain(
        "label.enter_a_message"
      )
    }

    "fail when Yes is selected and message exceeds 1000 characters" in {
      val result = form.bind(validData.updated("message", "a" * 1001))

      result.hasErrors mustBe true
      result.errors.map(_.message) should contain(
        "label.message_must_be_1000_characters_or_less"
      )
    }

    "allow a message containing exactly 1000 characters" in {
      val message = "a" * 1000

      val result = form.bind(validData.updated("message", message))

      result.hasErrors mustBe false
      result.get.message mustBe Some(message)
    }

    "allow No to be selected when a message is provided" in {
      val result =
        form.bind(
          validData
            .updated("addMessage", "false")
            .updated("message", "Some message")
        )

      result.hasErrors mustBe false
    }

    "allow No to be selected when the message exceeds 1000 characters" in {
      val result =
        form.bind(
          validData
            .updated("addMessage", "false")
            .updated("message", "a" * 1001)
        )

      result.hasErrors mustBe false
    }

    "unbind a valid ChangeDeadline instance" in {
      val bound =
        form.fill(
          ChangeDeadline(
            newDeadline = tomorrow,
            reason = ChangeDeadlineReason.InternalProcess,
            addMessage = true,
            message = Some("Hello")
          )
        )

      bound("newDeadline.day").value mustBe Some(tomorrow.getDayOfMonth.toString)
      bound("newDeadline.month").value mustBe Some(tomorrow.getMonthValue.toString)
      bound("newDeadline.year").value mustBe Some(tomorrow.getYear.toString)
      bound("reason").value mustBe Some("InternalProcess")
      bound("addMessage").value mustBe Some("true")
      bound("message").value mustBe Some("Hello")
    }
  }
}
