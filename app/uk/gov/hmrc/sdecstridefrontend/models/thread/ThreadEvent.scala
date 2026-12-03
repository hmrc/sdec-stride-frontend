package uk.gov.hmrc.sdecstridefrontend.models.thread

import uk.gov.hmrc.sdecstridefrontend.forms.ResponseTypeOptions

import java.time.{Instant, LocalDate}

enum EventAuthor {
  case Hmrc
  case System
  case Customer
}

sealed trait ThreadEvent {
  def timestamp: Instant
  def author:    EventAuthor
}

object ThreadEvent {

  final case class HmrcResponse(
    timestamp:      Instant,
    author:         EventAuthor,
    responseType:   ResponseTypeOptions,
    message:        Option[String],
    attachments:    List[String],
    dueDate:        Option[LocalDate],
    requestedItems: List[String]
  ) extends ThreadEvent

}
