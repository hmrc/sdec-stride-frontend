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
import uk.gov.hmrc.sdecstridefrontend.utils.DateTimeFormats.toDateFormat

import java.time.LocalDate

object ThreadEventPanel {

  def apply(contentHtml: String): String =
    s"""<div class="sdec-event-panel">$contentHtml</div>"""

  def requestedItems(dueDate: Option[LocalDate], items: List[String])(using messages: Messages): String =
    val intro = dueDate.fold(messages("label.requested_items")) { date =>
      messages(
        "label.the_following_must_be_provided_by_",
        s"<strong>${HtmlFormat.escape(date.toDateFormat).body}</strong>"
      )
    }
    val listItems = items.map(item => s"<li><strong>${HtmlFormat.escape(item).body}</strong></li>").mkString
    apply(
      s"""<p class="govuk-body">$intro</p>
      |<ul class="govuk-list govuk-list--bullet">$listItems</ul>""".stripMargin
    )

  def labelledValue(labelKey: String, value: String)(using messages: Messages): String =
    val label  = HtmlFormat.escape(messages(labelKey)).body
    val answer = HtmlFormat.escape(value).body
    apply(s"""<p class="govuk-body">$label <strong>$answer</strong></p>""")

  def deadlineChangedPanel(labelKey: String, value: String, labelKey2: String, value2: String)(using
    messages: Messages
  ): String =
    val label   = HtmlFormat.escape(messages(labelKey)).body
    val answer  = HtmlFormat.escape(value).body
    val label2  = HtmlFormat.escape(messages(labelKey2)).body
    val answer2 = HtmlFormat.escape(value2).body
    apply(s"""<p class="govuk-body">$label <strong>$answer</strong></p>
         |<p class="govuk-body">$label2 $answer2</p>""".stripMargin)

}
