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
import play.api.i18n.I18nSupport
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents, Request}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController
import uk.gov.hmrc.sdecstridefrontend.controllers.actions.DataRetrievalAction
import uk.gov.hmrc.sdecstridefrontend.forms.{RecipientDetails, RecipientDetailsFormProvider, UserAnswers}
import uk.gov.hmrc.sdecstridefrontend.models.requests.IdentifierRequest.identifierRequest
import uk.gov.hmrc.sdecstridefrontend.pages.RecipientDetailsPage
import uk.gov.hmrc.sdecstridefrontend.repositories.SessionRepositoryAlgebra
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra
import uk.gov.hmrc.sdecstridefrontend.views.html.createthread.RecipientDetailsView

import scala.concurrent.{ExecutionContext, Future}

@Singleton
class RecipientDetailsController @Inject() (
  strideAuth:                   StrideAuthAlgebra,
  recipientDetailsFormProvider: RecipientDetailsFormProvider,
  mcc:                          MessagesControllerComponents,
  dataRetrievalAction:          DataRetrievalAction,
  sessionRepository:            SessionRepositoryAlgebra,
  recipientDetailsView:         RecipientDetailsView
)(using ExecutionContext)
    extends FrontendController(mcc)
    with I18nSupport
    with Logging {

  private val recipientDetailsForm: Form[RecipientDetails] = recipientDetailsFormProvider()

  def onPageLoad: Action[AnyContent] =
    strideAuth.authorisedFromStride { (staffAuth, request) =>
      given Request[AnyContent] = request

      val idRequest = identifierRequest(staffAuth, request)

      dataRetrievalAction.retrieve(idRequest).map { optionalDataRequest =>
        val userAnswers = optionalDataRequest.userAnswers.getOrElse(UserAnswers(idRequest.userId))

        val preparedForm: Form[RecipientDetails] =
          userAnswers
            .get(RecipientDetailsPage)
            .fold(recipientDetailsForm)(recipientDetailsForm.fill)

        Ok(recipientDetailsView(preparedForm))
      }
    }

  def onSubmit(): Action[AnyContent] =
    strideAuth.authorisedFromStride { (staffAuth, request) =>
      given Request[AnyContent] = request

      logger.info("Handling Recipient Details Submission")
      val idRequest = identifierRequest(staffAuth, request)

      recipientDetailsForm
        .bindFromRequest()
        .fold(
          formWithErrors => Future.successful(BadRequest(recipientDetailsView(formWithErrors))),
          recipient =>
            for {
              optionalDataRequest <- dataRetrievalAction.retrieve(idRequest)
              userAnswers = optionalDataRequest.userAnswers.getOrElse(UserAnswers(idRequest.userId))
              updatedUserAnswers <- Future.fromTry(userAnswers.set(RecipientDetailsPage, recipient))
              _                  <- sessionRepository.set(updatedUserAnswers)
            } yield Redirect(routes.ThreadTypeController.onPageLoad())
        )
    }

}
