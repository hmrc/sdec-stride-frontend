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
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController
import uk.gov.hmrc.sdecstridefrontend.controllers.createthread.routes as createThreadRoutes
import uk.gov.hmrc.sdecstridefrontend.forms.ThreadDetails
import uk.gov.hmrc.sdecstridefrontend.forms.validators.MessageRequestFormProvider
import uk.gov.hmrc.sdecstridefrontend.session.CreateThreadSession
import uk.gov.hmrc.sdecstridefrontend.views.html.SendAndRequestMessageView

import javax.inject.{Inject, Singleton}

@Singleton
class SendAndRequestMessageController @Inject() (
  override val messagesApi:  MessagesApi,
  formProvider:              MessageRequestFormProvider,
  mcc:                       MessagesControllerComponents,
  sendAndRequestMessageView: SendAndRequestMessageView
) extends FrontendController(mcc)
    with I18nSupport
    with Logging {

  private val form: Form[ThreadDetails] = formProvider()

  def onPageLoad(): Action[AnyContent] = Action { request =>
    given Request[AnyContent] = request

    Ok(sendAndRequestMessageView(form))
  }

  def onSubmit(): Action[AnyContent] = Action { request =>
    given Request[AnyContent] = request

    form
      .bindFromRequest()
      .fold(
        formWithErrors => BadRequest(sendAndRequestMessageView(formWithErrors)),
        messageRequest =>
          Redirect(createThreadRoutes.CheckYourAnswersController.onPageLoad())
            .addingToSession(
              CreateThreadSession.threadDetailsEntries(messageRequest)*
            )
      )
  }
}
