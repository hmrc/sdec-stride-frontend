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
import play.api.data.Form
import play.api.i18n.I18nSupport
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import uk.gov.hmrc.sdecstridefrontend.controllers.routes as appRoutes
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra
import uk.gov.hmrc.sdecstridefrontend.views.html.ThreadView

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

  // !! things to pass into the view that are needed (maybe not rn but will be)
  // ! some placeholder stuff for now...
  // TODO - replace with a lookup of the customer name by threadRef once Mongo is in place
  private def recipientName(threadRef: String) = "Hunter Sage"

  // TODO - replace this with a lookup of the actual threadHistory... no idea what this will look like
  // TODO - and move it into a service not in the controller
  private def getThreadHistory(threadRef: String): Future[List[String]] =
    Future.successful(
      List(
        "hello",
        "hello11",
        "hello2"
      )
    )

  private def splitLatest[A](items: List[A]): (Option[A], List[A]) =
    items match {
      case latest :: rest => (Some(latest), rest)
      case Nil            => (None, Nil)
    }

  // TODO... this can be passed in from wherever we've routed from... and mapped to ResponseTypeOptions (SDEC-1612)
  private def justResponded: Option[String] = Some("File(s) requested!")
//  private def justResponded: Option[String] = None

  // TODO - this will need it's own builder for if its locked & why (names etc : X is responding to Y)
  private def isLocked(threadRef: String): Option[String] = Some("locked because it is!!")
//  private def isLocked(threadRef: String): Option[String] = None

  def onPageLoad(threadRef: String): Action[AnyContent] =
    strideAuth.authorisedFromStride { (_, request) =>
      given Request[AnyContent] = request

      for {
        history <- getThreadHistory(threadRef)
        (latestUpdate, threadHistory) = splitLatest(history)
      } yield Ok(
        threadView(threadRef, recipientName(threadRef), latestUpdate, threadHistory, justResponded, isLocked(threadRef))
      )
    }

}
