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

package uk.gov.hmrc.sdecstridefrontend.utils

import uk.gov.hmrc.sdecstridefrontend.models.thread.CustomerStatusUpdateType.ThreadReadByCustomer
import uk.gov.hmrc.sdecstridefrontend.models.thread.ThreadEvent.HmrcResponse
import uk.gov.hmrc.sdecstridefrontend.models.thread.{CustomerReplyOptions, CustomerResponseType, DeadlineChangedType, HmrcResponseType, ThreadEvent}

import java.time.{LocalDate, LocalDateTime}

@deprecated("Fetch from stub")
object ThreadHistoryProvider {

  private val dueDate = LocalDate.now().plusDays(14)

  val FilesRequestedNoHistory: List[HmrcResponse] =
    List(
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now(),
        responseType = HmrcResponseType.Request,
        message = Some(
          "Please provide the following:\n P60 for the current tax year, along with your birth certificate and driving licence."
        ),
        attachments = None,
        dueDate = Some(dueDate),
        requestedItems = Some(List("P60", "Birth certificate", "Driving licence"))
      )
    )

  val RequestReadByCustomer: List[ThreadEvent] =
    List(
      ThreadEvent.CustomerStatusUpdate(
        timestamp = LocalDateTime.now(),
        responseType = ThreadReadByCustomer
      ),
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now().minusDays(1),
        responseType = HmrcResponseType.Request,
        message = Some(
          "Please provide proof of your current address"
        ),
        attachments = None,
        dueDate = Some(dueDate),
        requestedItems = Some(List("Proof of address"))
      )
    )

  val FilesReqestedWithHistory: List[HmrcResponse] =
    List(
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now(),
        responseType = HmrcResponseType.Request,
        message = Some(
          "Please provide your P45 for the current tax year."
        ),
        attachments = None,
        dueDate = Some(dueDate),
        requestedItems = Some(List("P45"))
      ),
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now().minusDays(1),
        responseType = HmrcResponseType.Request,
        message = Some(
          "Please provide proof of your current address"
        ),
        attachments = None,
        dueDate = Some(dueDate),
        requestedItems = Some(List("Proof of address"))
      )
    )

  val MessageSentReplyRequested: List[HmrcResponse] =
    List(
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now(),
        responseType = HmrcResponseType.SendAndRequestAMessage,
        message = Some(
          "Please respond with a message."
        ),
        attachments = None,
        dueDate = Some(dueDate),
        requestedItems = None
      ),
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now().minusDays(1),
        responseType = HmrcResponseType.Request,
        message = Some(
          "Please provide proof of your current address"
        ),
        attachments = None,
        dueDate = Some(dueDate),
        requestedItems = Some(List("Proof of address"))
      )
    )

  val UpdateSent: List[ThreadEvent] =
    List(
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now(),
        responseType = HmrcResponseType.Update,
        message = Some("Hi, we are currently processing your response"),
        attachments = None,
        dueDate = None,
        requestedItems = None
      ),
      ThreadEvent.CustomerResponse(
        timestamp = LocalDateTime.now().minusDays(1),
        responseType = CustomerResponseType.ReplyReceived,
        replyOption = CustomerReplyOptions.Partial,
        message = Some("Here are the files I can provide"),
        attachments = Some(List("P45.pdf"))
      ),
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now().minusDays(2),
        responseType = HmrcResponseType.Request,
        message = Some(
          "Please provide proof of your current address"
        ),
        attachments = None,
        dueDate = Some(dueDate),
        requestedItems = Some(List("Proof of address"))
      )
    )

  val ResolvedDefaultMessage: List[ThreadEvent] =
    List(
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now(),
        responseType = HmrcResponseType.Resolve,
        message = Some("The request is now complete and no further action is required from you at this time."),
        attachments = None,
        dueDate = None,
        requestedItems = None
      ),
      ThreadEvent.CustomerResponse(
        timestamp = LocalDateTime.now().minusDays(1),
        responseType = CustomerResponseType.ReplyReceived,
        replyOption = CustomerReplyOptions.Partial,
        message = Some("Here are the files I can provide"),
        attachments = Some(List("P45.pdf"))
      ),
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now().minusDays(2),
        responseType = HmrcResponseType.Request,
        message = Some(
          "Please provide proof of your current address"
        ),
        attachments = None,
        dueDate = Some(dueDate),
        requestedItems = Some(List("Proof of address"))
      )
    )

  val ResolvedCustomMessage: List[ThreadEvent] =
    List(
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now(),
        responseType = HmrcResponseType.Resolve,
        message = Some("Thank you for your response, the request is complete and nothing further is needed from you."),
        attachments = None,
        dueDate = None,
        requestedItems = None
      ),
      ThreadEvent.CustomerResponse(
        timestamp = LocalDateTime.now().minusDays(1),
        responseType = CustomerResponseType.ReplyReceived,
        replyOption = CustomerReplyOptions.Partial,
        message = Some("Here are the files I can provide"),
        attachments = Some(List("P45.pdf"))
      ),
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now().minusDays(2),
        responseType = HmrcResponseType.Request,
        message = Some(
          "Please provide proof of your current address"
        ),
        attachments = None,
        dueDate = Some(dueDate),
        requestedItems = Some(List("Proof of address"))
      )
    )

  val DeadLineChanged: List[ThreadEvent] =
    List(
      ThreadEvent.DeadlineChange(
        timestamp = LocalDateTime.now(),
        responseType = DeadlineChangedType.DeadlineChanged,
        additionalMessage = Some("This is an additional message"),
        dueDate = dueDate.plusDays(10),
        reasonOption = "sadfasdf",
        prevDeadline = dueDate
      ),
      ThreadEvent.CustomerResponse(
        timestamp = LocalDateTime.now().minusDays(1),
        responseType = CustomerResponseType.ReplyReceived,
        replyOption = CustomerReplyOptions.Partial,
        message = Some("Here are the files I can provide"),
        attachments = Some(List("P45.pdf"))
      ),
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.now().minusDays(2),
        responseType = HmrcResponseType.Request,
        message = Some(
          "Please provide proof of your current address"
        ),
        attachments = None,
        dueDate = Some(dueDate),
        requestedItems = Some(List("Proof of address"))
      )
    )

}
