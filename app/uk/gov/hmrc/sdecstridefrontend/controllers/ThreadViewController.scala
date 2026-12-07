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

package uk.gov.hmrc.sdecstridefrontend.controllers

import play.api.Logging
import play.api.i18n.I18nSupport
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import uk.gov.hmrc.sdecstridefrontend.models.thread.CustomerReplyOptions.All
import uk.gov.hmrc.sdecstridefrontend.models.thread.CustomerResponseType.ReplyReceived
import uk.gov.hmrc.sdecstridefrontend.models.thread.SystemResponseType.ResponseDateApproaching
import uk.gov.hmrc.sdecstridefrontend.models.thread.{HmrcResponseType, ThreadEvent}
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra
import uk.gov.hmrc.sdecstridefrontend.viewmodels.thread.{ThreadHistoryTimeline, ThreadSidebarDetails}
import uk.gov.hmrc.sdecstridefrontend.views.html.ThreadView

import java.time.{LocalDate, LocalDateTime}
import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class ThreadViewController @Inject() (
  val controllerComponents: MessagesControllerComponents,
  strideAuth:               StrideAuthAlgebra,
  threadView:               ThreadView
)(using ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  // TODO - replace with a lookup of the customer name by threadRef once Mongo is in place
  private def recipientName(threadRef: String) = "Hunter Sage"

  // TODO - replace this with a lookup of the actual threadHistory once available
  private def getThreadHistory: Future[List[ThreadEvent]] =
    Future.successful(
      List(
        ThreadEvent.HmrcResponse(
          timestamp = LocalDateTime.of(2026, 12, 2, 16, 24),
          responseType = HmrcResponseType.SendAndRequest,
          message = Some("Example message"),
          attachments = Some(List("hello.pdf", "information.docx")),
          dueDate = Some(LocalDate.of(2027, 1, 1)),
          requestedItems = Some(List("P45", "P60"))
        ),

        ThreadEvent.SystemResponse(
          timestamp = LocalDateTime.of(2026, 12, 2, 16, 24),
          responseType = ResponseDateApproaching
        ),

        ThreadEvent.CustomerResponse(
          timestamp = LocalDateTime.of(2026, 12, 2, 16, 24),
          responseType = ReplyReceived,
          replyOption = All,
          message = Some("Please find my p45 attached"),
          attachments = Some(List("p45.pdf"))
        ),

        ThreadEvent.HmrcResponse(
          timestamp = LocalDateTime.of(2026, 12, 2, 16, 24),
          responseType = HmrcResponseType.SendAndRequest,
          message = Some("Example message"),
          attachments = None,
          dueDate = Some(LocalDate.of(2027, 1, 1)),
          requestedItems = Some(List("Proof of ID"))
        )
      )
    )

  private def sidebar(threadRef: String): ThreadSidebarDetails =
    ThreadSidebarDetails(
      status = "Reply received",
      overdue = true,
      nextResponseDue = Some(LocalDate.of(2027, 1, 1)),
      changeDeadlineLink = Some(routes.DevelopmentInProgressController.onPageLoad().url),
      relatedReference = None,
      copyThreadLink = "",
      created = LocalDate.of(2026, 11, 1),
      recipientName = recipientName(threadRef),
      removeAccessLink = Some(routes.DevelopmentInProgressController.onPageLoad().url)
    )

  private def splitLatest[A](items: List[A]): (Option[A], List[A]) =
    items match {
      case latest :: rest => (Some(latest), rest)
      case Nil            => (None, Nil)
    }

  private def justResponded: Option[String] = Some(HmrcResponseType.Request.timelineTitleKey)

  // TODO - replace this using thread lookup once available (needs Assignee name, recipient name & reason for being locked)
  private def isLocked: Option[String] = None

  def onPageLoad(threadRef: String): Action[AnyContent] =
    strideAuth.authorisedFromStride { (_, request) =>
      given Request[AnyContent] = request

      for {
        history <- getThreadHistory
        (latestUpdate, threadHistory) = splitLatest(history)
      } yield Ok(
        threadView(
          threadRef,
          recipientName(threadRef),
          ThreadHistoryTimeline(latestUpdate.toList, recipientName(threadRef)),
          ThreadHistoryTimeline(threadHistory, recipientName(threadRef)),
          justResponded,
          isLocked,
          sidebar(threadRef)
        )
      )
    }

}
