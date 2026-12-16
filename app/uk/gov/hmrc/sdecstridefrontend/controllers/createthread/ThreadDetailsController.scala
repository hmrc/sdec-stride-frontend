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
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController
import uk.gov.hmrc.sdecstridefrontend.forms.{ThreadDetails, ThreadDetailsFormProvider}
import uk.gov.hmrc.sdecstridefrontend.pages.{RecipientDetailsPage, ThreadDetailsPage}
import uk.gov.hmrc.sdecstridefrontend.repositories.SessionRepositoryAlgebra
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra
import uk.gov.hmrc.sdecstridefrontend.views.html.createthread.ThreadDetailsView

import scala.concurrent.{ExecutionContext, Future}

@Singleton
class ThreadDetailsController @Inject() (
  threadDetailsFormProvider: ThreadDetailsFormProvider,
  mcc:                       MessagesControllerComponents,
  strideAuth:                StrideAuthAlgebra,
  threadDetailsView:         ThreadDetailsView,
  sessionRepository:         SessionRepositoryAlgebra
)(using ExecutionContext)
    extends FrontendController(mcc)
    with I18nSupport
    with Logging {

  private val threadDetailsForm: Form[ThreadDetails] = threadDetailsFormProvider()

  def onPageLoad: Action[AnyContent] =
    strideAuth.authorisedFromStrideWithData { (_, dataRequest) =>
      given Request[AnyContent] = dataRequest

      val userAnswers = dataRequest.userAnswers

      val preparedForm: Form[ThreadDetails] = userAnswers
        .get(ThreadDetailsPage)
        .fold(threadDetailsForm)(threadDetails => threadDetailsForm.fill(threadDetails))

      Future.successful(
        userAnswers
          .get(RecipientDetailsPage)
          .fold(Redirect(routes.RecipientDetailsController.onPageLoad())) { recipient =>
            Ok(threadDetailsView(preparedForm, recipient))
          }
      )
    }

  def onSubmit: Action[AnyContent] =
    strideAuth.authorisedFromStrideWithData { (_, dataRequest) =>
      given Request[AnyContent] = dataRequest
      logger.info("Handling Thread Details Submission")

      val userAnswers = dataRequest.userAnswers

      userAnswers
        .get(RecipientDetailsPage)
        .fold(Future.successful(Redirect(routes.RecipientDetailsController.onPageLoad()))) { recipientDetails =>
          threadDetailsForm
            .bindFromRequest()
            .fold(
              formWithErrors => Future.successful(BadRequest(threadDetailsView(formWithErrors, recipientDetails))),
              threadDetails =>
                for {
                  updatedAnswers <- Future.fromTry(userAnswers.set(page = ThreadDetailsPage, value = threadDetails))
                  _              <- sessionRepository.set(updatedAnswers)
                } yield Redirect(routes.CheckYourAnswersController.onPageLoad())
            )
        }
    }

}
