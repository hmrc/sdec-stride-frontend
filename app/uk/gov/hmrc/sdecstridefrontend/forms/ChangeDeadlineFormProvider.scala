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
import uk.gov.hmrc.sdecstridefrontend.forms.models.ChangeDeadline

import java.time.LocalDate

class ChangeDeadlineFormProvider @Inject() extends Mappings {

  private val messageMaxLength = 1000

  private val deadlineMustBeFuture: Constraint[LocalDate] =
    Constraint {
      case date if date.isAfter(LocalDate.now()) =>
        Valid

      case _ =>
        Invalid("label.the_new_deadline_must_be_in_the_future")
    }

  private val validMessage: Constraint[ChangeDeadline] =
    Constraint {

      case ChangeDeadline(_, _, false, _) =>
        Valid

      case ChangeDeadline(_, _, true, None) =>
        Invalid("label.enter_a_message")

      case ChangeDeadline(_, _, true, Some(message)) if message.trim.isEmpty =>
        Invalid("label.enter_a_message")

      case ChangeDeadline(_, _, true, Some(message)) if message.length > messageMaxLength =>
        Invalid("label.message_must_be_1000_characters_or_less")

      case _ =>
        Valid
    }

  def apply(): Form[ChangeDeadline] =
    Form(
      mapping(
        "newDeadline" ->
          threadDetailsDate(
            invalidKey = "label.enter_a_valid_new_deadline",
            allRequiredKey = "label.enter_the_day_month_and_year",
            twoRequiredKey = "label.enter_the_missing_parts_of_the_date",
            requiredKey = "label.enter_the_missing_part_of_the_date"
          ).verifying(deadlineMustBeFuture),

        "reason" ->
          enumerable[ChangeDeadlineReason](),

        "addMessage" ->
          boolean("label.select_whether_to_add_a_message"),

        "message" ->
          optional(text("label.enter_a_message"))
      )(ChangeDeadline.apply)(changeDeadline =>
        Some(
          (
            changeDeadline.newDeadline,
            changeDeadline.reason,
            changeDeadline.addMessage,
            changeDeadline.message
          )
        )
      ).verifying(validMessage)
    )
}
