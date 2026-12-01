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

package uk.gov.hmrc.sdecstridefrontend.forms

import play.api.data.Forms.*
import play.api.data.format.Formatter
import play.api.data.validation.Constraint
import play.api.data.{Form, FormError, Mapping}
import uk.gov.hmrc.sdecstridefrontend.forms.mappings.Mappings
import uk.gov.hmrc.sdecstridefrontend.forms.models.SendUpdate
import uk.gov.hmrc.sdecstridefrontend.forms.validators.Validation
import uk.gov.hmrc.sdecstridefrontend.models.RecipientDetails

import javax.inject.Inject

class SendUpdateFormProvider @Inject extends Mappings {

  def apply(): Form[SendUpdate] = Form(
    mapping(
      "message" -> text("label.enter_a_message")
        .verifying(maxLength(500, "label.message_must_be_500_characters_or_less"))
    )(SendUpdate.apply)(su => Some(su.message))
  )

}
