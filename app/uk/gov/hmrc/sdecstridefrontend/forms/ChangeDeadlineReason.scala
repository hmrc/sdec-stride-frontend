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

import play.api.i18n.Messages
import play.api.libs.json.*
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.radios.RadioItem
import uk.gov.hmrc.sdecstridefrontend.forms.Enumerable
import uk.gov.hmrc.sdecstridefrontend.viewmodels.govuk.all.HintViewModel

enum ChangeDeadlineReason(val messageKey: String, val hintKey: String) {

  case InternalProcess
      extends ChangeDeadlineReason(
        "label.internal_process",
        "label.including_new_updates_changes_or_error_amends_to_internal_process"
      )

  case CustomerRequest
      extends ChangeDeadlineReason(
        "label.customer_request",
        "label.for_example_general_requests_for_additional_time"
      )

  case ExtraSupportRequirements
      extends ChangeDeadlineReason(
        "label.extra_support_requirements",
        "label.including_health_related_circumstances"
      )

  case CustomerLivingAbroad
      extends ChangeDeadlineReason(
        "label.customer_living_abroad",
        "label.this_could_include_additional_time_required_for_overseas_customers"
      )

  case LegalReasons
      extends ChangeDeadlineReason(
        "label.legal_reasons",
        "label.such_as_ongoing_legal_proceedings_or_other_legal_circumstances"
      )
}

object ChangeDeadlineReason {

  def options(using messages: Messages): Seq[RadioItem] =
    values.toSeq.zipWithIndex.map { (option, index) =>
      RadioItem(
        id = Some(if index == 0 then "reason" else s"reason_$index"),
        value = Some(option.toString),
        content = Text(messages(option.messageKey)),
        hint = Some(HintViewModel(Text(messages(option.hintKey))))
      )
    }

  given Enumerable[ChangeDeadlineReason] = Enumerable(
    ChangeDeadlineReason.values.map(reason => reason.toString -> reason).toSeq*
  )

  given Format[ChangeDeadlineReason] = Format(
    Reads {
      case JsString(value) =>
        ChangeDeadlineReason.values
          .find(_.toString.equalsIgnoreCase(value))
          .map(JsSuccess(_))
          .getOrElse(JsError("error.invalid"))

      case _ =>
        JsError("error.invalid")
    },
    Writes(reason => JsString(reason.toString))
  )
}
