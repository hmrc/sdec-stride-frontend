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

package uk.gov.hmrc.sdecstridefrontend.models.thread

enum HmrcResponseType(val timelineTitleKey: String) extends ThreadResponseType {
  case Send
      extends HmrcResponseType(
        "label.files_sent"
      )
  case Request
      extends HmrcResponseType(
        "label.files_requested"
      )
  case SendAndRequest
      extends HmrcResponseType(
        "label.files_sent_and_reply_requested"
      )
  case Update
      extends HmrcResponseType(
        "label.update_sent"
      )
  case SendAndRequestAMessage
      extends HmrcResponseType(
        "label.message_sent_and_reply_requested"
      )
  case Resolve
      extends HmrcResponseType(
        "label.thread_resolved"
      )
  case DeadLineChanged
      extends HmrcResponseType(
        "label.response_deadline_changed"
      )

}

object HmrcResponseType {
  def parseTypeOption(value: String): Option[HmrcResponseType] =
    HmrcResponseType.values.find(_.toString.equalsIgnoreCase(value))

}
