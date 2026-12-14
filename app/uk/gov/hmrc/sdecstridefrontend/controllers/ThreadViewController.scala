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

import jakarta.inject.Inject
import play.api.Logging
import play.api.i18n.I18nSupport
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import uk.gov.hmrc.sdecstridefrontend.models.thread.CustomerStatusUpdateType.ThreadReadByCustomer
import uk.gov.hmrc.sdecstridefrontend.models.thread.{HmrcResponseType, ThreadEvent}
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra
import uk.gov.hmrc.sdecstridefrontend.viewmodels.thread.{ThreadHistoryTimeline, ThreadSidebarDetails}
import uk.gov.hmrc.sdecstridefrontend.views.html.ThreadView

import java.time.{LocalDate, LocalDateTime}
import scala.concurrent.{ExecutionContext, Future}

class ThreadViewController @Inject() (
  val controllerComponents: MessagesControllerComponents,
  strideAuth:               StrideAuthAlgebra,
  threadView:               ThreadView
)(using ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  private def recipientName(threadRef: String) = "CustomerFirstname CustomerLastname"
  private val dueDate                          = LocalDate.now().plusDays(14)

  private def getThreadHistory: Future[List[ThreadEvent]] =
    Future.successful(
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
        ),
        ThreadEvent.CustomerStatusUpdate(
          timestamp = LocalDateTime.of(2026, 12, 2, 16, 24),
          responseType = ThreadReadByCustomer
        )
      )
    )

  private def sidebar(threadRef: String): ThreadSidebarDetails =
    ThreadSidebarDetails(
      status = "Waiting",
      overdue = false,
      nextResponseDue = Some(dueDate),
      changeDeadlineLink = Some(routes.DevelopmentInProgressController.onPageLoad().url),
      relatedReference = None,
      copyThreadLink = "",
      created = LocalDate.now(),
      recipientName = recipientName(threadRef),
      removeAccessLink = Some(routes.DevelopmentInProgressController.onPageLoad().url)
    )

  private def splitLatest[A](items: List[A]): (Option[A], List[A]) =
    items match {
      case latest :: rest => (Some(latest), rest)
      case Nil            => (None, Nil)
    }

  private def justResponded: Option[String] = Some(HmrcResponseType.Request.timelineTitleKey)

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
