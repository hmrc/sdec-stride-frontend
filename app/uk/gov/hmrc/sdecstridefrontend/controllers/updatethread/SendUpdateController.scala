package uk.gov.hmrc.sdecstridefrontend.controllers.updatethread

import play.api.Logging
import play.api.data.Form
import play.api.i18n.I18nSupport
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import uk.gov.hmrc.sdecstridefrontend.forms.SendUpdateFormProvider
import uk.gov.hmrc.sdecstridefrontend.forms.models.SendUpdate
import uk.gov.hmrc.sdecstridefrontend.security.action.StrideAuthAlgebra
import uk.gov.hmrc.sdecstridefrontend.views.html.threadRespond.SendUpdateView

import javax.inject.Inject
import scala.concurrent.ExecutionContext

class SendUpdateController @Inject() (
  val controllerComponents: MessagesControllerComponents,
  strideAuth:    StrideAuthAlgebra,
  sendUpdateFormProvider:   SendUpdateFormProvider,
  sendUpdateView:           SendUpdateView
)(using ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {
  
  private val form: Form[SendUpdate] = sendUpdateFormProvider()
  
  
  def onPageLoad: Action[AnyContent]  =
    strideAuth.authorisedFromStride { (staff, request) =>
      logger.info(s"Staff: $staff")
    
    
    
    }
  
  
}
