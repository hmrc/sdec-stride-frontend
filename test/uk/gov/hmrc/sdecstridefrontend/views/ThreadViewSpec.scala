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

package uk.gov.hmrc.sdecstridefrontend.views

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.i18n.{Messages, MessagesApi}
import play.api.mvc.Flash
import play.api.test.FakeRequest
import uk.gov.hmrc.sdecstridefrontend.controllers.routes
import uk.gov.hmrc.sdecstridefrontend.fixtures.ThreadFixtures
import uk.gov.hmrc.sdecstridefrontend.models.thread.*
import uk.gov.hmrc.sdecstridefrontend.viewmodels.thread.{ThreadHistoryTimeline, ThreadSidebarDetails}
import uk.gov.hmrc.sdecstridefrontend.views.html.ThreadView

import java.time.LocalDate

class ThreadViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val view       = app.injector.instanceOf[ThreadView]
  private val request    = FakeRequest("GET", "/sdec-stride-frontend")
  private val messages   = app.injector.instanceOf[MessagesApi].preferred(request)
  private given Messages = messages

  val pageTitle   = "Your thread timeline"
  val serviceName = "sdec-stride-frontend"

  private val threadRef     = "KL897865432211"
  private val recipientName = "Hunter Sage"

  private val defaultSidebar: ThreadSidebarDetails =
    ThreadSidebarDetails(
      status = "Reply received",
      overdue = true,
      nextResponseDue = Some(LocalDate.of(2027, 1, 1)),
      changeDeadlineLink = Some(routes.DevelopmentInProgressController.onPageLoad().url),
      relatedReference = None,
      copyThreadLink = "",
      created = LocalDate.of(2026, 11, 1),
      recipientName = recipientName,
      removeAccessLink = Some(routes.DevelopmentInProgressController.onPageLoad().url)
    )

  private def render(
    events:             List[ThreadEvent],
    isLocked:           Option[String] = None,
    sidebar:            ThreadSidebarDetails = defaultSidebar,
    justRespondedFlash: Flash = Flash(Map.empty)
  ): Document =
    val (latestUpdate, threadHistory) = ThreadFixtures.splitLatest(events)
    val isResolved: Boolean = latestUpdate.exists(event => event.responseType == HmrcResponseType.Resolve)
    Jsoup.parse(
      view(
        threadRef,
        recipientName,
        ThreadHistoryTimeline(latestUpdate.toList, recipientName),
        ThreadHistoryTimeline(threadHistory, recipientName),
        isLocked,
        isResolved,
        sidebar
      )(using request, messages, justRespondedFlash).body
    )

  "ThreadView" should {
    lazy val page = render(ThreadFixtures.threadHistoryOneEntry)

    "have the correct page title" in {
      page.title() mustBe s"$pageTitle - $serviceName - GOV.UK"
    }

    "show the thread reference caption" in {
      page.select(".govuk-caption-l").text() mustBe s"Thread reference number: $threadRef"
    }

    "show the recipient name as the h1 heading" in {
      val h1Elements: Elements = page.getElementsByTag("h1")
      h1Elements.size() mustBe 1
      h1Elements.text() mustBe recipientName
    }

    "show the sidebar" in {
      page.select("#thread-sidebar").size() mustBe 1
    }

    "When locked, with multiple history entries, and just updated/responded" should {
      lazy val page = render(
        ThreadFixtures.threadHistoryMultiple,
        isLocked = Some(ThreadFixtures.lockedMessage),
        justRespondedFlash = Flash(Map("updatedMessage" -> ThreadFixtures.respondedMessage))
      )

      "show the just responded panel" in {
        page.select("#just-responded-panel").text() mustBe "File(s) sent and reply requested"
      }

      "show the locked heading and reason " in {
        val inset      = page.select(".govuk-inset-text")
        val paragraphs = inset.select("p")
        paragraphs.size() mustBe 2
        paragraphs.get(0).text() mustBe "This thread is currently locked"
        paragraphs.get(1).text() mustBe ThreadFixtures.lockedMessage
      }

      "show reply action unavailable instead of reply button" in {
        page.select("#reply-button").size() mustBe 0
        page.select("#reply-unavailable").text() mustBe "Reply action currently unavailable"
      }

      "show the latest thread update" in {
        page.select("#latest-update").size() mustBe 1
      }

      "show the Thread History accordion" in {
        page.select("#thread-history-accordion").size() mustBe 1
      }

      "show the correct amount of thread history events in the accordion" in {
        page
          .select("#thread-history-accordion .hmrc-timeline__event")
          .size() mustBe (ThreadFixtures.threadHistoryMultiple.size - 1)
      }
    }

    "When not locked, with one history entry, and not just updated/responded" should {
      lazy val page = render(ThreadFixtures.threadHistoryOneEntry)

      "not show the just responded panel" in {
        page.select("#just-responded-panel").size() mustBe 0
      }

      "not show the locked message" in {
        page.select(".govuk-inset-text").size() mustBe 0
      }

      "show the reply button" in {
        page.select("#reply-button").size() mustBe 1
        page.select("#reply-button").text() mustBe "Reply"
        page.select("#reply-unavailable").size() mustBe 0
      }

      "show the latest thread update" in {
        page.select("#latest-update").size() mustBe 1
      }

      "not show the Thread History accordion (no history exists)" in {
        page.select("#thread-history-accordion").size() mustBe 0
      }
    }

    "The sidebar" should {
      lazy val page = render(ThreadFixtures.threadHistoryOneEntry, sidebar = defaultSidebar)

      "show the copy thread link" in {
        val copyThread = page.select("#sidebar-copy-thread-link a")
        copyThread.size() mustBe 1
        copyThread.text() mustBe "Copy thread link"
      }

      "show the created date" in {
        val created = page.select("#sidebar-thread-created-date strong")
        created.size() mustBe 1
        created.text() mustBe "1 November 2026"
      }

      "When overdue" should {
        lazy val page = render(ThreadFixtures.threadHistoryOneEntry, sidebar = defaultSidebar.copy(overdue = true))

        "show the overdue tag" in {
          val tag = page.select("#sidebar-status .govuk-tag")
          tag.size() mustBe 1
          tag.text() mustBe "Overdue"
        }
      }

      "When not overdue" should {
        "not show the overdue tag" in {
          lazy val page = render(ThreadFixtures.threadHistoryOneEntry, sidebar = defaultSidebar.copy(overdue = false))
          page.select("#sidebar-status .govuk-tag").size() mustBe 0
        }
      }

      "When there is a next response due date and change deadline is available" should {
        lazy val page = render(
          ThreadFixtures.threadHistoryOneEntry,
          sidebar = defaultSidebar.copy(
            nextResponseDue = Some(LocalDate.of(2027, 1, 1)),
            changeDeadlineLink = Some(routes.DevelopmentInProgressController.onPageLoad().url)
          )
        )

        "Show the formatted date" in {
          page.select("#sidebar-deadlines strong").text() mustBe "1 January 2027"
        }

        "Show the deadline link" in {
          val deadlineLink = page.select("#change-deadline a")
          deadlineLink.size() mustBe 1
          deadlineLink.attr("href") mustBe routes.DevelopmentInProgressController.onPageLoad().url
          deadlineLink.text() mustBe "Change deadline"
          page.select("#change-deadline-unavailable").size() mustBe 0
        }
      }

      "When there is no next response due date and change deadline isn't available" should {
        lazy val page = render(
          ThreadFixtures.threadHistoryOneEntry,
          sidebar = defaultSidebar.copy(
            nextResponseDue = None,
            changeDeadlineLink = None
          )
        )

        "not show a date" in {
          page.select("#sidebar-deadlines strong").size() mustBe 0
        }

        "show change deadline unavailable text with no link" in {
          page.select("#change-deadline a").size() mustBe 0
          val changeUnavailable = page.select("#change-deadline-unavailable")
          changeUnavailable.size() mustBe 1
          changeUnavailable.text() mustBe "Change deadline currently unavailable"
        }
      }

      "Related reference" should {

        "show the reference when there is one" in {
          render(
            ThreadFixtures.threadHistoryOneEntry,
            sidebar = defaultSidebar.copy(
              relatedReference = Some(threadRef)
            )
          ).select("#sidebar-related-reference strong").text() mustBe "KL897865432211"
        }

        "show N/A when there isn't one" in {
          render(
            ThreadFixtures.threadHistoryOneEntry,
            sidebar = defaultSidebar.copy(
              relatedReference = None
            )
          ).select("#sidebar-related-reference strong").text() mustBe "N/A"
        }
      }

      "When remove customer access is available" should {
        lazy val page = render(
          ThreadFixtures.threadHistoryOneEntry,
          sidebar = defaultSidebar.copy(
            removeAccessLink = Some(routes.DevelopmentInProgressController.onPageLoad().url)
          )
        )

        "show the description text including the recipient name" in {
          val paragraphs = page.select("#sidebar-remove-customer-access p")
          paragraphs.size() mustBe 2
          paragraphs.get(0).text() mustBe "Remove customer’s access:"
          paragraphs.get(1).text() mustBe "This removes Hunter Sage’s access to the whole thread."
        }

        "show the Remove access button" in {
          val button = page.select("#sidebar-remove-customer-access .govuk-button--warning")
          button.attr("href") mustBe routes.DevelopmentInProgressController.onPageLoad().url
          button.size() mustBe 1
          button.text() mustBe "Remove access"
        }
      }

      "When remove customer access is not available" should {
        lazy val page = render(
          ThreadFixtures.threadHistoryOneEntry,
          sidebar = defaultSidebar.copy(
            removeAccessLink = None
          )
        )

        "show remove access unavailable text" in {
          val paragraphs = page.select("#sidebar-remove-customer-access p")
          paragraphs.size() mustBe 2
          paragraphs.get(0).text() mustBe "Remove customer’s access:"
          paragraphs.get(1).text() mustBe "Remove access currently unavailable."

        }

        "not show the remove access button" in {
          page.select("#sidebar-remove-customer-access .govuk-button--warning").size() mustBe 0
        }
      }
    }
  }

}
