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
import play.api.test.FakeRequest
import uk.gov.hmrc.sdecstridefrontend.controllers.routes
import uk.gov.hmrc.sdecstridefrontend.models.thread.*
import uk.gov.hmrc.sdecstridefrontend.viewmodels.thread.{ThreadHistoryTimeline, ThreadSidebarDetails}
import uk.gov.hmrc.sdecstridefrontend.views.html.ThreadView

import java.time.{LocalDate, LocalDateTime}

class ThreadViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val view       = app.injector.instanceOf[ThreadView]
  private val request    = FakeRequest("GET", "/sdec-stride-frontend")
  private val messages   = app.injector.instanceOf[MessagesApi].preferred(request)
  private given Messages = messages

  val pageTitle   = "Your thread timeline"
  val serviceName = "sdec-stride-frontend"

  private val threadRef     = "KL897865432211"
  private val recipientName = "Hunter Sage"

  private val lockedMessage    = "John Test is currently replying to Hunter Sage"
  private val respondedMessage = HmrcResponseType.SendAndRequest.timelineTitleKey

  private val threadHistoryMultiple: List[ThreadEvent] =
    List(
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.of(2026, 12, 2, 16, 24),
        responseType = HmrcResponseType.SendAndRequest,
        message = Some("Example message"),
        attachments = Some(List("test.pdf", "information.docx")),
        dueDate = Some(LocalDate.of(2027, 1, 1)),
        requestedItems = Some(List("P45", "P60"))
      ),

      ThreadEvent.SystemResponse(
        timestamp = LocalDateTime.of(2026, 12, 2, 16, 24),
        responseType = SystemResponseType.ResponseDateApproaching
      ),

      ThreadEvent.CustomerResponse(
        timestamp = LocalDateTime.of(2026, 12, 2, 16, 24),
        responseType = CustomerResponseType.ReplyReceived,
        replyOption = CustomerReplyOptions.All,
        message = Some("Example message"),
        attachments = Some(List("p45.pdf"))
      ),

      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.of(2026, 12, 2, 16, 24),
        responseType = HmrcResponseType.SendAndRequest,
        message = Some("Example message"),
        attachments = None,
        dueDate = Some(LocalDate.of(2027, 1, 1)),
        requestedItems = Some(List("Proof of ID"))
      )
    )

  private val threadHistoryOneEntry: List[ThreadEvent] =
    List(
      ThreadEvent.HmrcResponse(
        timestamp = LocalDateTime.of(2026, 12, 2, 16, 24),
        responseType = HmrcResponseType.SendAndRequest,
        message = Some("Example message"),
        attachments = Some(List("test.pdf", "information.docx")),
        dueDate = Some(LocalDate.of(2027, 1, 1)),
        requestedItems = Some(List("P45", "P60"))
      )
    )

  private def splitLatest[A](items: List[A]): (Option[A], List[A]) =
    items match {
      case latest :: rest => (Some(latest), rest)
      case Nil            => (None, Nil)
    }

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
    events:        List[ThreadEvent],
    justResponded: Option[String] = None,
    isLocked:      Option[String] = None,
    sidebar:       ThreadSidebarDetails = defaultSidebar
  ): Document =
    val (latestUpdate, threadHistory) = splitLatest(events)
    Jsoup.parse(
      view(
        threadRef,
        recipientName,
        ThreadHistoryTimeline(latestUpdate.toList, recipientName),
        ThreadHistoryTimeline(threadHistory, recipientName),
        justResponded,
        isLocked,
        sidebar
      )(using request, messages).body
    )

  "ThreadView" should {

    "Always" should {
      lazy val page = render(threadHistoryOneEntry)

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
    }

    "When locked, with multiple history entries, and just updated/responded" should {
      lazy val page = render(
        threadHistoryMultiple,
        isLocked = Some(lockedMessage),
        justResponded = Some(respondedMessage)
      )

      "show the just responded panel" in {
        page.select("#just-responded-panel").text() mustBe "File(s) sent and reply requested"
      }

      "show the locked heading and reason " in {
        val inset      = page.select(".govuk-inset-text")
        val paragraphs = inset.select("p")
        paragraphs.size() mustBe 2
        paragraphs.get(0).text() mustBe "This thread is currently locked"
        paragraphs.get(1).text() mustBe lockedMessage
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
        page.select("#thread-history-accordion .hmrc-timeline__event").size() mustBe (threadHistoryMultiple.size - 1)
      }
    }

    "When not locked, with one history entry, and not just updated/responded" should {
      lazy val page = render(threadHistoryOneEntry)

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

      "Always" should {
        lazy val page = render(threadHistoryOneEntry, sidebar = defaultSidebar)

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
      }

      "When overdue" should {
        lazy val page = render(threadHistoryOneEntry, sidebar = defaultSidebar.copy(overdue = true))

        "show the overdue tag" in {
          val tag = page.select("#sidebar-status .govuk-tag")
          tag.size() mustBe 1
          tag.text() mustBe "Overdue"
        }
      }

      "When not overdue" should {
        "not show the overdue tag" in {
          lazy val page = render(threadHistoryOneEntry, sidebar = defaultSidebar.copy(overdue = false))
          page.select("#sidebar-status .govuk-tag").size() mustBe 0
        }
      }

      "When there is a next response due date and change deadline is available" should {
        lazy val page = render(
          threadHistoryOneEntry,
          sidebar = defaultSidebar.copy(
            nextResponseDue = Some(LocalDate.of(2027, 1, 1)),
            changeDeadlineLink = Some("")
          )
        )

        "Show the formatted date" in {
          page.select("#sidebar-deadlines strong").text() mustBe "1 January 2027"
        }

        "Show the deadline link" in {
          // TODO - test the href once link is implemented
          val deadlineLink = page.select("#change-deadline a")
          deadlineLink.size() mustBe 1
          deadlineLink.text() mustBe "Change deadline"
          page.select("#change-deadline-unavailable").size() mustBe 0
        }
      }

      "When there is no next response due date and change deadline isn't available" should {
        lazy val page = render(
          threadHistoryOneEntry,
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
            threadHistoryOneEntry,
            sidebar = defaultSidebar.copy(
              relatedReference = Some(threadRef)
            )
          ).select("#sidebar-related-reference strong").text() mustBe "KL897865432211"
        }

        "show N/A when there isn't one" in {
          render(
            threadHistoryOneEntry,
            sidebar = defaultSidebar.copy(
              relatedReference = None
            )
          ).select("#sidebar-related-reference strong").text() mustBe "N/A"
        }
      }

      "When remove customer access is available" should {
        lazy val page = render(
          threadHistoryOneEntry,
          sidebar = defaultSidebar.copy(
            removeAccessLink = Some(routes.DevelopmentInProgressController.onPageLoad().url)
          )
        )

        "show the description text including the recipient name" in {
          val desc = page.select("#sidebar-remove-customer-access")
          desc.text() must include("This removes Hunter Sage’s access to the whole thread.")
        }

        // TODO - test href once remove access is implemented
        "show the Remove access button" in {
          val button = page.select("#sidebar-remove-customer-access .govuk-button--warning")
          button.size() mustBe 1
          button.text() mustBe "Remove access"
        }
      }

      "When remove customer access is not available" should {
        lazy val page = render(
          threadHistoryOneEntry,
          sidebar = defaultSidebar.copy(
            removeAccessLink = None
          )
        )

        "show remove access unavailable text" in {
          val desc = page.select("#sidebar-remove-customer-access")
          desc.text() must include("Remove access currently unavailable.")
        }

        "not show the remove access button" in {
          page.select("#sidebar-remove-customer-access .govuk-button--warning").size() mustBe 0
        }
      }
    }
  }

}
