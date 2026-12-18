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
import uk.gov.hmrc.sdecstridefrontend.forms.models.ResolveThread

class ResolveThreadFormProviderSpec extends AnyWordSpec with Matchers {

  given messages: play.api.i18n.Messages =
    MessagesImpl(Lang("en"), stubMessagesApi())

  private val form = new ResolveThreadFormProvider()()

  "ResolveThreadFormProvider" should {

    "bind valid data when Yes is selected with a message" in {
      val result =
        form.bind(
          Map(
            "addMessage" -> "true",
            "message"    -> "Valid message"
          )
        )

      result.hasErrors mustBe false
      result.get mustBe ResolveThread(
        addMessage = true,
        message = Some("Valid message")
      )
    }

    "bind valid data when No is selected without a message" in {
      val result =
        form.bind(
          Map(
            "addMessage" -> "false"
          )
        )

      result.hasErrors mustBe false
      result.get mustBe ResolveThread(
        addMessage = false,
        message = None
      )
    }

    "fail when neither Yes nor No is selected" in {
      val result =
        form.bind(
          Map.empty[String, String]
        )

      result.hasErrors mustBe true

      result.error("addMessage").value.message mustBe
        "label.select_whether_to_add_a_message"
    }

    "fail when Yes is selected and message is missing" in {
      val result =
        form.bind(
          Map(
            "addMessage" -> "true"
          )
        )

      result.hasErrors mustBe true

      result.errors.map(_.message) should contain(
        "label.enter_a_message"
      )
    }

    "fail when Yes is selected and message is empty" in {
      val result =
        form.bind(
          Map(
            "addMessage" -> "true",
            "message"    -> ""
          )
        )

      result.hasErrors mustBe true

      result.errors.map(_.message) should contain(
        "label.enter_a_message"
      )
    }

    "fail when Yes is selected and message contains only whitespace" in {
      val result =
        form.bind(
          Map(
            "addMessage" -> "true",
            "message"    -> "   "
          )
        )

      result.hasErrors mustBe true

      result.errors.map(_.message) should contain(
        "label.enter_a_message"
      )
    }

    "fail when Yes is selected and message exceeds 1000 characters" in {
      val result =
        form.bind(
          Map(
            "addMessage" -> "true",
            "message"    -> ("a" * 1001)
          )
        )

      result.hasErrors mustBe true

      result.errors.map(_.message) should contain(
        "label.message_must_be_1000_characters_or_less"
      )
    }

    "allow a message containing exactly 1000 characters" in {
      val message = "a" * 1000

      val result =
        form.bind(
          Map(
            "addMessage" -> "true",
            "message"    -> message
          )
        )

      result.hasErrors mustBe false
      result.get.message mustBe Some(message)
    }

    "allow No to be selected when a message is provided" in {
      val result =
        form.bind(
          Map(
            "addMessage" -> "false",
            "message"    -> "Some message"
          )
        )

      result.hasErrors mustBe false
    }

    "allow No to be selected when the message exceeds 1000 characters" in {
      val result =
        form.bind(
          Map(
            "addMessage" -> "false",
            "message"    -> ("a" * 1001)
          )
        )

      result.hasErrors mustBe false
    }

    "unbind a valid ResolveThread instance with a message" in {
      val bound =
        form.fill(
          ResolveThread(
            addMessage = true,
            message = Some("Hello")
          )
        )

      bound("addMessage").value mustBe Some("true")
      bound("message").value mustBe Some("Hello")
    }

    "unbind a valid ResolveThread instance without a message" in {
      val bound =
        form.fill(
          ResolveThread(
            addMessage = false,
            message = None
          )
        )

      bound("addMessage").value mustBe Some("false")
      bound("message").value mustBe None
    }
  }
}
