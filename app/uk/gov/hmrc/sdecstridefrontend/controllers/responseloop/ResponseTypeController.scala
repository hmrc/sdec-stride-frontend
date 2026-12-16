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
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController
import uk.gov.hmrc.sdecstridefrontend.controllers.responseloop.routes as responseRoutes
import uk.gov.hmrc.sdecstridefrontend.controllers.routes
import uk.gov.hmrc.sdecstridefrontend.forms.models.ResponseType
import uk.gov.hmrc.sdecstridefrontend.forms.{ResponseTypeFormProvider, ResponseTypeOptions}
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra
import uk.gov.hmrc.sdecstridefrontend.session.CreateThreadSession
import uk.gov.hmrc.sdecstridefrontend.views.html.responseloop.ResponseTypeView

import scala.concurrent.{ExecutionContext, Future}

@Singleton
class ResponseTypeController @Inject() (
  responseTypeFormProvider: ResponseTypeFormProvider,
  mcc:                      MessagesControllerComponents,
  strideAuth:               StrideAuthAlgebra,
  responseTypeView:         ResponseTypeView
)(using ExecutionContext)
    extends FrontendController(mcc)
    with I18nSupport
    with Logging {

  private val responseTypeForm: Form[ResponseType] = responseTypeFormProvider()

  // TODO: replace with a lookup of the customer name by threadRef once Mongo is in place
  private def recipientName(threadRef: String): String = "Hunter Sage"

  def onPageLoad(threadRef: String): Action[AnyContent] =
    strideAuth.authorisedFromStride { (_, request) =>
      given Request[AnyContent] = request

      Future.successful(Ok(responseTypeView(responseTypeForm, threadRef, recipientName(threadRef))))
    }

  def onSubmit(threadRef: String): Action[AnyContent] =
    strideAuth.authorisedFromStride { (_, request) =>
      given Request[AnyContent] = request

      logger.info("Handling Response Type Submission")

      responseTypeForm
        .bindFromRequest()
        .fold(
          formWithErrors =>
            Future.successful(
              BadRequest(responseTypeView(formWithErrors, threadRef, recipientName(threadRef)))
            ),
          responseType =>
            // TODO: replace each redirect with the real next page for that option once it exists
            // Currently skipping to Thread View page to allow testing of updated Banner
            Future.successful(
              responseType.options match {
                case ResponseTypeOptions.Request =>
                  Redirect(routes.ThreadViewController.onPageLoad("KL897865432213"))
                    .flashing("updatedMessage" -> "File(s) requested")

                case ResponseTypeOptions.Send =>
                  Redirect(routes.DevelopmentInProgressController.onPageLoad())

                case ResponseTypeOptions.SendAndRequest =>
                  Redirect(routes.DevelopmentInProgressController.onPageLoad())

                case ResponseTypeOptions.Update =>
                  Redirect(responseRoutes.SendUpdateController.onPageLoad(threadRef))
                    .addingToSession(CreateThreadSession.responseTypeEntries(responseType.options)*)

                case ResponseTypeOptions.SendAndRequestAMessage =>
                  Redirect(responseRoutes.SendAndRequestMessageController.onPageLoad(threadRef))
                    .addingToSession(CreateThreadSession.responseTypeEntries(responseType.options)*)

                case ResponseTypeOptions.Resolve =>
                  Redirect(responseRoutes.ResolveThreadController.onPageLoad(threadRef))
                    .addingToSession(CreateThreadSession.responseTypeEntries(responseType.options)*)
              }
            )
        )
    }

}
