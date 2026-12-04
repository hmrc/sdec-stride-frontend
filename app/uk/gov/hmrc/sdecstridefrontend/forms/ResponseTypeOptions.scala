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
import uk.gov.hmrc.sdecstridefrontend.viewmodels.govuk.all.HintViewModel

enum ResponseTypeOptions(val messageKey: String, val hintKey: String, val timelineTitleKey: String) {
  case Send
      extends ResponseTypeOptions(
        "label.send_files_only",
        "label.you_must_include_at_least_one_file_and_a_message_the_recipient_",
        "label.files_sent"
      )
  case Request
      extends ResponseTypeOptions(
        "label.request_files_only",
        "label.you_must_include_a_message_and_the_recipient_must_",
        "label.files_requested"
      )
  case SendAndRequest
      extends ResponseTypeOptions(
        "label.send_and_request_files",
        "label.you_must_include_a_file_and_a_message_and_the_recipient_",
        "label.files_sent_and_reply_requested"
      )
  case Update
      extends ResponseTypeOptions(
        "label.send_and_update",
        "label.add_an_update_in_the_thread_",
        "label.update_sent"
      )
  case SendAndRequestAMessage
      extends ResponseTypeOptions(
        "label.send_and_request_a_message",
        "label.you_must_include_a_message_and_the_recipient_",
        "label.message_sent_and_reply_requested"
      )
  case Resolve
      extends ResponseTypeOptions(
        "label.resolve_thread",
        "label.mark_the_thread_as_resolved_and_tell_them_no_further_action_",
        "label.thread_resolved"
      )
}

object ResponseTypeOptions {

  def options(using messages: Messages): Seq[RadioItem] =
    values.toSeq.zipWithIndex.map { (option, index) =>
      RadioItem(
        id = Some(if index == 0 then "responseType" else s"responseType_$index"),
        value = Some(option.toString),
        content = Text(messages(option.messageKey)),
        hint = Some(HintViewModel(Text(messages(option.hintKey))))
      )
    }

  def parseTypeOption(value: String): Option[ResponseTypeOptions] =
    ResponseTypeOptions.values.find(_.toString.equalsIgnoreCase(value))

  given Enumerable[ResponseTypeOptions] = Enumerable(
    ResponseTypeOptions.values.map(status => status.toString -> status).toSeq*
  )

  given Format[ResponseTypeOptions] = Format(
    Reads {
      case JsString(s) =>
        parseTypeOption(s)
          .map(JsSuccess(_))
          .getOrElse(JsError("error.invalid"))
      case _ => JsError("error.invalid")
    },
    Writes(o => JsString(o.toString))
  )
}
