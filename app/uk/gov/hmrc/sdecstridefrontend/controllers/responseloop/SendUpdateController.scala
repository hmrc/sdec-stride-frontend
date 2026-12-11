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

import jakarta.inject.Inject
import play.api.Logging
import play.api.data.Form
import play.api.i18n.I18nSupport
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import uk.gov.hmrc.sdecstridefrontend.controllers.responseloop.routes as responseRoutes
import uk.gov.hmrc.sdecstridefrontend.forms.SendUpdateFormProvider
import uk.gov.hmrc.sdecstridefrontend.forms.models.SendUpdate
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra
import uk.gov.hmrc.sdecstridefrontend.session.CreateThreadSession
import uk.gov.hmrc.sdecstridefrontend.views.html.responseloop.SendUpdateView

import scala.concurrent.{ExecutionContext, Future}

class SendUpdateController @Inject() (
  val controllerComponents: MessagesControllerComponents,
  strideAuth:               StrideAuthAlgebra,
  sendUpdateFormProvider:   SendUpdateFormProvider,
  sendUpdateView:           SendUpdateView
)(using ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  private val sendUpdateForm: Form[SendUpdate] = sendUpdateFormProvider()

  // TODO - replace with a lookup of the customer name using threadRef once Mongo is in place
  private def recipientName(threadRef: String) = "Hunter Sage"

  def onPageLoad(threadRef: String): Action[AnyContent] =
    strideAuth.authorisedFromStride { (_, request) =>
      given Request[AnyContent] = request
      Future.successful(Ok(sendUpdateView(sendUpdateForm, threadRef, recipientName(threadRef))))
    }

  def onSubmit(threadRef: String): Action[AnyContent] =
    strideAuth.authorisedFromStride { (_, request) =>
      given Request[AnyContent] = request
      logger.info("Handling Send Update Submission")

      sendUpdateForm
        .bindFromRequest()
        .fold(
          formWithErrors =>
            Future.successful(
              BadRequest(sendUpdateView(formWithErrors, threadRef, recipientName(threadRef)))
            ),
          sendUpdate =>
            Future.successful(
              Redirect(responseRoutes.CheckYourAnswersController.onPageLoad(threadRef))
                .addingToSession(CreateThreadSession.updateMessageEntries(sendUpdate.message)*)
            )
        )

    }

}
