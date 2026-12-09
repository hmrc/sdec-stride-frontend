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

package uk.gov.hmrc.sdecstridefrontend.controllers.createthread

import jakarta.inject.{Inject, Singleton}
import play.api.Logging
import play.api.data.Form
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController
import uk.gov.hmrc.sdecstridefrontend.forms.ThreadTypeFormProvider
import uk.gov.hmrc.sdecstridefrontend.forms.ThreadTypeOptions
import uk.gov.hmrc.sdecstridefrontend.forms.models.ThreadType
import uk.gov.hmrc.sdecstridefrontend.session.CreateThreadSession
import uk.gov.hmrc.sdecstridefrontend.views.html.createthread.ThreadTypeView

import scala.concurrent.{ExecutionContext, Future}

@Singleton
class ThreadTypeController @Inject() (
  override val messagesApi: MessagesApi,
  threadTypeFormProvider:   ThreadTypeFormProvider,
  mcc:                      MessagesControllerComponents,
  threadTypeView:           ThreadTypeView
)(using ExecutionContext)
    extends FrontendController(mcc)
    with I18nSupport
    with Logging {

  private val threadTypeForm: Form[ThreadType] = threadTypeFormProvider()

  def onPageLoad: Action[AnyContent] =
    Action: request =>
      given Request[AnyContent] = request

      Ok(threadTypeView(threadTypeForm))

  def onSubmit: Action[AnyContent] =
    logger.info(s"Handling Thread Type Submission")
    Action.async: request =>
      given Request[AnyContent] = request

      threadTypeForm
        .bindFromRequest()
        .fold(
          formWithErrors =>
            Future.successful(
              BadRequest(threadTypeView(formWithErrors))
            ),
          threadType => {
            val redirect = threadType.options match {
              case ThreadTypeOptions.Request =>
                Redirect(routes.ThreadDetailsController.onPageLoad())

              case ThreadTypeOptions.Send =>
                Redirect(routes.ThreadTypeController.onPageLoad())

              case ThreadTypeOptions.SendAndRequest =>
                Redirect(routes.ThreadTypeController.onPageLoad())
            }

            Future.successful(
              redirect.addingToSession(CreateThreadSession.threadTypeEntries(threadType.options)*)
            )
          }
        )

}
