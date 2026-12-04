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
import uk.gov.hmrc.hmrcfrontend.views.viewmodels.timeline.Timeline
import uk.gov.hmrc.sdecstridefrontend.models.thread.ThreadEvent

object ThreadHistoryTimeline {

  def apply(events: List[ThreadEvent], recipientName: String, headingLevel: Int = 2)(using Messages): Timeline =
    Timeline(
      headingLevel = headingLevel,
      events = events.map(ThreadHistoryTimelineEvent(_, recipientName))
    )

}
