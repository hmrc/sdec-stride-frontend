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
import play.api.i18n.I18nSupport
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController
import uk.gov.hmrc.sdecstridefrontend.controllers.routes as appRoutes
import uk.gov.hmrc.sdecstridefrontend.models.thread.HmrcResponseType
import uk.gov.hmrc.sdecstridefrontend.pages.{RecipientDetailsPage, ThreadDetailsPage, ThreadTypePage}
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra
import uk.gov.hmrc.sdecstridefrontend.viewmodels.checkyouranswers.{RecipientDetailsSummary, ThreadDetailsSummary}
import uk.gov.hmrc.sdecstridefrontend.viewmodels.govuk.all.SummaryListViewModel
import uk.gov.hmrc.sdecstridefrontend.views.html.createthread.CheckYourAnswersView

import scala.concurrent.{ExecutionContext, Future}

@Singleton
class CheckYourAnswersController @Inject() (
  mcc:                  MessagesControllerComponents,
  strideAuth:           StrideAuthAlgebra,
  checkYourAnswersView: CheckYourAnswersView
)(using ExecutionContext)
    extends FrontendController(mcc)
    with I18nSupport {

  def onPageLoad: Action[AnyContent] =
    strideAuth.authorisedFromStrideWithData { (_, dataRequest) =>
      given Request[AnyContent] = dataRequest

      val userAnswers = dataRequest.userAnswers

      val page: Option[Result] =
        for {
          recipientDetails <- userAnswers.get(RecipientDetailsPage)
          threadType       <- userAnswers.get(ThreadTypePage)
          threadDetails    <- userAnswers.get(ThreadDetailsPage)
        } yield Ok(
          checkYourAnswersView(
            SummaryListViewModel(RecipientDetailsSummary.rows(recipientDetails)),
            SummaryListViewModel(ThreadDetailsSummary.rows(threadType, threadDetails))
          )
        )

      Future.successful(page.getOrElse(Redirect(appRoutes.JourneyRecoveryController.onPageLoad())))
    }

  def onSubmit: Action[AnyContent] =
    strideAuth.authorisedFromStrideWithData { (_, request) =>
      val result = for {
        threadType   <- request.userAnswers.get(ThreadTypePage)
        responseType <- HmrcResponseType.parseTypeOption(threadType.toString)
      } yield Redirect(appRoutes.ThreadViewController.onPageLoad("KL897865432211"))
        .flashing("updatedMessage" -> responseType.timelineTitleKey)
      Future.successful(result.getOrElse(Redirect(appRoutes.JourneyRecoveryController.onPageLoad())))
    }

}
