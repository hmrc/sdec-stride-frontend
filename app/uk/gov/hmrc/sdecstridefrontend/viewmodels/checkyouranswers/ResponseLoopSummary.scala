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

package uk.gov.hmrc.sdecstridefrontend.viewmodels.checkyouranswers

import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import uk.gov.hmrc.sdecstridefrontend.forms.{ResponseTypeOptions, ThreadDetails}
import uk.gov.hmrc.sdecstridefrontend.utils.DateTimeFormats.toDateFormat

object ResponseLoopSummary {

  def rows(
    responseType:  ResponseTypeOptions,
    threadDetails: ThreadDetails
  )(using messages: Messages): Seq[SummaryListRow] =
    responseType match {

      case ResponseTypeOptions.SendAndRequestAMessage =>
        Seq(
          SummaryRow("label.what_you_want_to_do", messages(responseType.messageKey)),
          SummaryRow.preservingLineBreaks("label.message_to_the_individual", threadDetails.message),
          SummaryRow("label.response_deadline", threadDetails.responseDate.toDateFormat)
        )

      case ResponseTypeOptions.Update =>
        Seq(
          SummaryRow("label.what_you_want_to_do", messages(responseType.messageKey)),
          SummaryRow.preservingLineBreaks("label.message_to_the_individual", threadDetails.message)
        )

      case _ =>
        Seq.empty
    }

  def updateRows(
    message: String
  )(using messages: Messages): Seq[SummaryListRow] =
    Seq(
      SummaryRow("label.what_you_want_to_do", messages(ResponseTypeOptions.Update.messageKey)),
      SummaryRow.preservingLineBreaks("label.message_to_the_individual", message)
    )

  def resolveRows(
    addMessage: Boolean,
    message:    Option[String]
  )(using messages: Messages): Seq[SummaryListRow] = {

    val commonRows = Seq(
      SummaryRow("label.what_you_want_to_do", messages(ResponseTypeOptions.Resolve.messageKey)),
      SummaryRow("label.include_your_own_message", if addMessage then messages("label.yes") else messages("label.no"))
    )

    val messageRow =
      if addMessage then
        Seq(
          SummaryRow.preservingLineBreaks("label.message_to_the_individual", message.getOrElse(""))
        )
      else
        Seq(
          SummaryRow("label.system_message", messages("label.the_request_is_now_complete_and_no_further_"))
        )

    commonRows ++ messageRow
  }
}
