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

package uk.gov.hmrc.sdecstridefrontend.viewmodels.thread

import play.twirl.api.HtmlFormat
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.{Empty, HtmlContent}
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import uk.gov.hmrc.sdecstridefrontend.controllers.routes as appRoutes
import uk.gov.hmrc.sdecstridefrontend.viewmodels.govuk.all.{KeyViewModel, SummaryListRowViewModel, ValueViewModel, withCssClass}

object ThreadEventAttachmentsSummary {

  def rows(attachments: List[String]): Seq[SummaryListRow] =
    attachments.map(row)

  private def row(filename: String): SummaryListRow =
    SummaryListRowViewModel(
      key = KeyViewModel(Empty).withCssClass("govuk-!-display-none"),
      value = ValueViewModel(
        HtmlContent(
          HtmlFormat.raw(
            s"""<a class="govuk-link" href="${appRoutes.DevelopmentInProgressController.onPageLoad().url}">${HtmlFormat
                .escape(filename)
                .body}</a>"""
          )
        )
      ).withCssClass("govuk-!-width-full")
    )

}
