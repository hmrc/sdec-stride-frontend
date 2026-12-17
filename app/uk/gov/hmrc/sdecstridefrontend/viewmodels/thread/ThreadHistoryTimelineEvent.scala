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

import play.api.i18n.Messages
import play.twirl.api.HtmlFormat
import uk.gov.hmrc.govukfrontend.views.html.components.GovukSummaryList
import uk.gov.hmrc.hmrcfrontend.views.viewmodels.timeline.Event
import uk.gov.hmrc.sdecstridefrontend.models.thread.{HmrcResponseType, ThreadEvent}
import uk.gov.hmrc.sdecstridefrontend.utils.DateTimeFormats.{toDateAndTimeFormat, toDateFormat}
import uk.gov.hmrc.sdecstridefrontend.viewmodels.govuk.all.SummaryListViewModel

object ThreadHistoryTimelineEvent {

  private val govukSummaryList = new GovukSummaryList()

  def apply(event: ThreadEvent, recipientName: String)(using messages: Messages): Event =
    event match {
      case e: ThreadEvent.HmrcResponse         => hmrcResponse(e)
      case e: ThreadEvent.SystemResponse       => systemResponse(e)
      case e: ThreadEvent.CustomerResponse     => customerResponse(e, recipientName)
      case e: ThreadEvent.CustomerStatusUpdate => customerUpdateStatus(e, recipientName)
      case e: ThreadEvent.DeadlineChange       => responseDeadlineChanged(e, recipientName)
    }

  private def preservingLineBreaks(text: String)(using messages: Messages): String =
    s"""<p class="govuk-body sdec-preserve-line-breaks">${HtmlFormat.escape(text).body}</p>"""

  private def buildTitle(action: String, authorLine: String)(using messages: Messages): String =
    val titleAction = HtmlFormat.escape(messages(action)).body
    val titleAuthor = HtmlFormat.escape(messages(authorLine)).body
    s"""$titleAction <span class="govuk-body">$titleAuthor</span>"""

  private def buildAttachments(attachments: List[String])(using messages: Messages): String =
    val heading = s"""<h3 class="govuk-heading-s">${HtmlFormat.escape(messages("label.attachments")).body}</h3>"""
    val list    = SummaryListViewModel(ThreadEventAttachmentsSummary.rows(attachments))
    heading + govukSummaryList(list).body

  private def buildDeadlineChangedContent(event: ThreadEvent.DeadlineChange, recipientName: String)(using
    messages: Messages
  ): String =
    val defaultMessage = HtmlFormat
      .escape(
        messages(
          "label.the_deadline_to_respond_to_this_request_has_been_changed_from_",
          event.prevDeadline.toDateFormat,
          event.dueDate.toDateFormat,
          recipientName
        )
      )
      .body
    val reason =
      s"""<p class="govuk-body"><strong>Reason: </strong>${HtmlFormat.escape(event.reasonOption).body}</p>"""
    s"""<p class="govuk-body">$defaultMessage</p>""" + reason + event.additionalMessage.fold("")(preservingLineBreaks)

  private def hmrcResponse(event: ThreadEvent.HmrcResponse)(using messages: Messages): Event = {
    val panel =
      event.requestedItems
        .filter(_.nonEmpty)
        .map(items => ThreadEventPanel.requestedItems(event.dueDate, items))
        .getOrElse {
          if event.responseType == HmrcResponseType.SendAndRequestAMessage then
            ThreadEventPanel.labelledValue(
              "label.response_required_by",
              event.dueDate.get.toDateFormat
            )
          else ""
        }
    val attachments = event.attachments.filter(_.nonEmpty).fold("")(buildAttachments)
    Event(
      title = buildTitle(event.responseType.timelineTitleKey, "label.by_hmrc"),
      time = event.timestamp.toDateAndTimeFormat,
      content = panel + event.message.fold("")(preservingLineBreaks) + attachments,
      datetime = Some(event.timestamp.toString)
    )
  }

  private def systemResponse(event: ThreadEvent.SystemResponse)(using messages: Messages): Event =
    Event(
      title = buildTitle(event.responseType.timelineTitleKey, "label.by_system_hmrc"),
      time = event.timestamp.toDateAndTimeFormat,
      content = "",
      datetime = Some(event.timestamp.toString)
    )

  private def customerResponse(event: ThreadEvent.CustomerResponse, recipientName: String)(using
    messages: Messages
  ): Event = {
    val panel       = ThreadEventPanel.labelledValue("label.files_provided", messages(event.replyOption.messageKey))
    val attachments = event.attachments.filter(_.nonEmpty).fold("")(buildAttachments)
    Event(
      title = buildTitle(event.responseType.timelineTitleKey, messages("label.from_recipient", recipientName)),
      time = event.timestamp.toDateAndTimeFormat,
      content = panel + event.message.fold("")(preservingLineBreaks) + attachments,
      datetime = Some(event.timestamp.toString)
    )
  }

  private def customerUpdateStatus(event: ThreadEvent.CustomerStatusUpdate, customerName: String)(using
    messages: Messages
  ): Event =
    Event(
      title = buildTitle(event.responseType.timelineTitleKey, messages("label.by_customer", customerName)),
      time = event.timestamp.toDateAndTimeFormat,
      content = "",
      datetime = Some(event.timestamp.toString)
    )

  private def responseDeadlineChanged(event: ThreadEvent.DeadlineChange, recipientName: String)(using
    messages: Messages
  ): Event = {
    val panel = ThreadEventPanel.deadlineChangedPanel(
      "label.response_now_required_by",
      event.dueDate.toDateFormat,
      "label.previous_deadline_colon",
      event.prevDeadline.toDateFormat
    )
    val content = buildDeadlineChangedContent(event, recipientName)
    Event(
      title = buildTitle(event.responseType.timelineTitleKey, "label.by_hmrc"),
      time = event.timestamp.toDateAndTimeFormat,
      content = panel + content,
      datetime = Some(event.timestamp.toString)
    )
  }

}
