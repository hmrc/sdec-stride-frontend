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

import java.time.{LocalDate, LocalDateTime}

sealed trait ThreadEvent {
  def timestamp: LocalDateTime
}

object ThreadEvent {

  // TODO - on Response Deadline Changed it gives a reason, with 'Reason:' in bold/strong
  // will also need to build the Panel for Response Deadline Changed (see prototype)
  // TODO - in the timeline event builder... check for responseType == that -> add the reason etc
  final case class HmrcResponse(
    timestamp:      LocalDateTime,
    responseType:   HmrcResponseType,
    message:        Option[String],
    attachments:    Option[List[String]],
    dueDate:        Option[LocalDate],
    requestedItems: Option[List[String]]
  ) extends ThreadEvent

  // TODO - some system responses have messages (overdue shows how many days overdue so needs some logic)
  // they would then also have old response date + new response date + reason
  final case class SystemResponse(
    timestamp:    LocalDateTime,
    responseType: SystemResponseType
  ) extends ThreadEvent

  final case class CustomerResponse(
    timestamp:    LocalDateTime,
    responseType: CustomerResponseType,
    replyOption:  CustomerReplyOptions,
    message:      Option[String],
    attachments:  Option[List[String]]
  ) extends ThreadEvent

}
