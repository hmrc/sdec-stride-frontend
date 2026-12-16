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

package uk.gov.hmrc.sdecstridefrontend.controllers.responseloop

import jakarta.inject.{Inject, Singleton}
import play.api.Logging
import play.api.data.Form
import play.api.i18n.I18nSupport
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import uk.gov.hmrc.sdecstridefrontend.controllers.responseloop.routes
import uk.gov.hmrc.sdecstridefrontend.forms.ResolveThreadFormProvider
import uk.gov.hmrc.sdecstridefrontend.forms.models.ResolveThread
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra
import uk.gov.hmrc.sdecstridefrontend.session.CreateThreadSession
import uk.gov.hmrc.sdecstridefrontend.views.html.responseloop.ResolveThreadView

import scala.concurrent.{ExecutionContext, Future}

@Singleton
class ResolveThreadController @Inject() (
  val controllerComponents:  MessagesControllerComponents,
  strideAuth:                StrideAuthAlgebra,
  resolveThreadFormProvider: ResolveThreadFormProvider,
  resolveThreadView:         ResolveThreadView
)(using ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  private val resolveThreadForm: Form[ResolveThread] = resolveThreadFormProvider()

  // TODO: Replace with recipient lookup using threadRef
  private def recipientName(threadRef: String): String = "Hunter Sage"

  def onPageLoad(threadRef: String): Action[AnyContent] =
    strideAuth.authorisedFromStride { (_, request) =>
      given Request[AnyContent] = request

      Future.successful(
        Ok(
          resolveThreadView(
            resolveThreadForm,
            threadRef,
            recipientName(threadRef)
          )
        )
      )
    }

  def onSubmit(threadRef: String): Action[AnyContent] =
    strideAuth.authorisedFromStride { (_, request) =>
      given Request[AnyContent] = request

      logger.info("Handling Resolve Thread Submission")

      resolveThreadForm
        .bindFromRequest()
        .fold(
          formWithErrors =>
            Future.successful(
              BadRequest(
                resolveThreadView(
                  formWithErrors,
                  threadRef,
                  recipientName(threadRef)
                )
              )
            ),
          resolveThread => {

            if resolveThread.addMessage then resolveThread.message.getOrElse("")
            else ""

            Future.successful(
              Redirect(routes.CheckYourAnswersController.onPageLoad(threadRef))
                .addingToSession(
                  CreateThreadSession.resolveThreadEntries(
                    resolveThread.addMessage,
                    resolveThread.message
                  )*
                )
            )
          }
        )
    }
}
