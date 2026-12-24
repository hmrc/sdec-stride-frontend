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

package uk.gov.hmrc.sdecstridefrontend.controllers.changedeadline

import jakarta.inject.{Inject, Singleton}
import play.api.Logging
import play.api.data.Form
import play.api.i18n.I18nSupport
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import uk.gov.hmrc.sdecstridefrontend.controllers.routes as appRoutes
import uk.gov.hmrc.sdecstridefrontend.forms.ChangeDeadlineFormProvider
import uk.gov.hmrc.sdecstridefrontend.forms.models.ChangeDeadline
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra
import uk.gov.hmrc.sdecstridefrontend.session.CreateThreadSession
import uk.gov.hmrc.sdecstridefrontend.views.html.changedeadline.ChangeDeadlineView

import java.time.LocalDate
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class ChangeDeadlineController @Inject() (
  val controllerComponents:   MessagesControllerComponents,
  strideAuth:                 StrideAuthAlgebra,
  changeDeadlineFormProvider: ChangeDeadlineFormProvider,
  changeDeadlineView:         ChangeDeadlineView
)(using ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  private val changeDeadlineForm: Form[ChangeDeadline] = changeDeadlineFormProvider()

  // TODO: Replace with the actual deadline retrieved using threadRef
  private def currentDeadline(threadRef: String): LocalDate = LocalDate.now().plusDays(14)

  def onPageLoad(threadRef: String): Action[AnyContent] =
    strideAuth.authorisedFromStride { (_, request) =>
      given Request[AnyContent] = request

      Future.successful(
        Ok(
          changeDeadlineView(
            changeDeadlineForm,
            threadRef,
            currentDeadline(threadRef)
          )
        )
      )
    }

  def onSubmit(threadRef: String): Action[AnyContent] =
    strideAuth.authorisedFromStride { (_, request) =>
      given Request[AnyContent] = request

      logger.info("Handling Change Deadline Submission")

      changeDeadlineForm
        .bindFromRequest()
        .fold(
          formWithErrors =>
            Future.successful(
              BadRequest(
                changeDeadlineView(
                  formWithErrors,
                  threadRef,
                  currentDeadline(threadRef)
                )
              )
            ),
          changeDeadline =>
            Future.successful(
              Redirect(
                appRoutes.DevelopmentInProgressController.onPageLoad()
              ).addingToSession(
                CreateThreadSession.changeDeadlineEntries(changeDeadline)*
              )
            )
        )
    }
}
