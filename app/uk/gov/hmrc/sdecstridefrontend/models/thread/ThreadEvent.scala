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

import uk.gov.hmrc.sdecstridefrontend.forms.ResponseTypeOptions

import java.time.{LocalDate, LocalDateTime}

enum EventAuthor {
  case Hmrc
  case System
  case Customer
}

sealed trait ThreadEvent {
  def timestamp: LocalDateTime
  def author:    EventAuthor
}

object ThreadEvent {

  final case class HmrcResponse(
    timestamp:      LocalDateTime,
    author:         EventAuthor,
    responseType:   ResponseTypeOptions,
    message:        Option[String],
    attachments:    Option[List[String]],
    dueDate:        Option[LocalDate],
    requestedItems: Option[List[String]]
  ) extends ThreadEvent

  final case class SystemResponse(
    timestamp:    LocalDateTime,
    author:       EventAuthor = EventAuthor.System,
    responseType: SystemResponseType
  ) extends ThreadEvent

  final case class CustomerResponse(
    timestamp:    LocalDateTime,
    author:       EventAuthor,
    responseType: CustomerResponseType
  ) extends ThreadEvent

}
