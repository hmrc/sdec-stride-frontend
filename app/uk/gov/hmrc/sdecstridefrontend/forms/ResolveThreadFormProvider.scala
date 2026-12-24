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

import jakarta.inject.Inject
import play.api.data.Form
import play.api.data.Forms.*
import play.api.data.validation.{Constraint, Invalid, Valid}
import uk.gov.hmrc.sdecstridefrontend.forms.mappings.Mappings
import uk.gov.hmrc.sdecstridefrontend.forms.models.ResolveThread

class ResolveThreadFormProvider @Inject() extends Mappings {

  private val MaximumLength = 1000

  private val validMessage: Constraint[ResolveThread] =
    Constraint {

      case ResolveThread(false, _) =>
        Valid

      case ResolveThread(true, None) =>
        Invalid("label.enter_a_message")

      case ResolveThread(true, Some(message)) if message.trim.isEmpty =>
        Invalid("label.enter_a_message")

      case ResolveThread(true, Some(message)) if message.length > MaximumLength =>
        Invalid("label.message_must_be_1000_characters_or_less")

      case _ =>
        Valid
    }

  def apply(): Form[ResolveThread] =
    Form(
      mapping(
        "addMessage" -> boolean("label.select_whether_to_add_a_message"),
        "message"    -> optional(text("label.enter_a_message"))
      )(ResolveThread.apply)(form => Some((form.addMessage, form.message))).verifying(validMessage)
    )
}
