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

package uk.gov.hmrc.sdecstridefrontend.session

import play.api.mvc.Session
import uk.gov.hmrc.sdecstridefrontend.forms.{ChangeDeadlineReason, RecipientDetails, ResponseTypeOptions, ThreadDetails, ThreadTypeOptions}
import uk.gov.hmrc.sdecstridefrontend.forms.models.ChangeDeadline

import java.time.LocalDate
import scala.util.Try

@deprecated("Use SessionRepository")
object CreateThreadSession {

  private val FirstName                = "firstName"
  private val LastName                 = "lastName"
  private val Email                    = "email"
  private val PhoneNumber              = "phoneNumber"
  private val NationalInsuranceNumber  = "nationalInsuranceNumber"
  private val HasRelatedCase           = "hasRelatedCase"
  private val CaseReferenceNumber      = "caseReferenceNumber"
  private val SelectedThreadType       = "threadType"
  private val ThreadMessage            = "threadMessage"
  private val ThreadResponseDate       = "threadResponseDate"
  private val SelectedResponseType     = "responseType"
  private val UpdateMessage            = "updateMessage"
  private val ResolveAddMessage        = "resolveAddMessage"
  private val ResolveMessage           = "resolveMessage"
  private val ChangeDeadlineDateKey    = "changeDeadlineDate"
  private val ChangeDeadlineReasonKey  = "changeDeadlineReason"
  private val ChangeDeadlineAddMessage = "changeDeadlineAddMessage"
  private val ChangeDeadlineMessageKey = "changeDeadlineMessage"

  def recipientEntries(recipient: RecipientDetails): Seq[(String, String)] =
    Seq(
      FirstName               -> recipient.firstName,
      LastName                -> recipient.lastName,
      Email                   -> recipient.email,
      PhoneNumber             -> recipient.phoneNumber,
      NationalInsuranceNumber -> recipient.nationalInsuranceNumber,
      HasRelatedCase          -> recipient.hasRelatedCase.toString,
      CaseReferenceNumber     -> recipient.caseReferenceNumber.getOrElse("")
    )

  def threadTypeEntries(threadType: ThreadTypeOptions): Seq[(String, String)] =
    Seq(SelectedThreadType -> threadType.toString)

  def threadDetailsEntries(threadDetails: ThreadDetails): Seq[(String, String)] =
    Seq(
      ThreadMessage      -> threadDetails.message,
      ThreadResponseDate -> threadDetails.responseDate.toString
    )

  def recipient(session: Session): Option[RecipientDetails] =
    for {
      firstName               <- session.get(FirstName)
      lastName                <- session.get(LastName)
      email                   <- session.get(Email)
      phoneNumber             <- session.get(PhoneNumber)
      nationalInsuranceNumber <- session.get(NationalInsuranceNumber)
      hasRelatedCase          <- session.get(HasRelatedCase).flatMap(_.toBooleanOption)
    } yield RecipientDetails(
      firstName = firstName,
      lastName = lastName,
      email = email,
      phoneNumber = phoneNumber,
      nationalInsuranceNumber = nationalInsuranceNumber,
      hasRelatedCase = hasRelatedCase,
      caseReferenceNumber = session.get(CaseReferenceNumber).filter(_.nonEmpty)
    )

  def threadType(session: Session): Option[ThreadTypeOptions] =
    session.get(SelectedThreadType).flatMap(ThreadTypeOptions.parseTypeOption)

  def threadDetails(session: Session): Option[ThreadDetails] =
    for {
      message      <- session.get(ThreadMessage)
      responseDate <- session.get(ThreadResponseDate).flatMap(date => Try(LocalDate.parse(date)).toOption)
    } yield ThreadDetails(message = message, responseDate = responseDate)

  def responseTypeEntries(responseType: ResponseTypeOptions): Seq[(String, String)] =
    Seq(
      SelectedResponseType -> responseType.toString
    )

  def responseType(session: Session): Option[ResponseTypeOptions] =
    session
      .get(SelectedResponseType)
      .flatMap(ResponseTypeOptions.parseTypeOption)

  def updateMessageEntries(message: String): Seq[(String, String)] =
    Seq(UpdateMessage -> message)

  def updateMessage(session: Session): Option[String] =
    session.get(UpdateMessage)

  def resolveThreadEntries(
    addMessage: Boolean,
    message:    Option[String]
  ): Seq[(String, String)] =
    Seq(
      ResolveAddMessage -> addMessage.toString,
      ResolveMessage    -> message.filter(_ => addMessage).getOrElse("")
    )

  def resolveThread(session: Session): Option[(Boolean, Option[String])] =
    session
      .get(ResolveAddMessage)
      .flatMap(_.toBooleanOption)
      .map { addMessage =>
        val message =
          if addMessage then session.get(ResolveMessage).filter(_.nonEmpty)
          else None

        (addMessage, message)
      }

  def changeDeadlineEntries(
    changeDeadline: ChangeDeadline
  ): Seq[(String, String)] =
    Seq(
      ChangeDeadlineDateKey    -> changeDeadline.newDeadline.toString,
      ChangeDeadlineReasonKey  -> changeDeadline.reason.toString,
      ChangeDeadlineAddMessage -> changeDeadline.addMessage.toString,
      ChangeDeadlineMessageKey ->
        (if changeDeadline.addMessage then changeDeadline.message.getOrElse("") else "")
    )

  def changeDeadline(session: Session): Option[ChangeDeadline] =
    for {
      dateString       <- session.get(ChangeDeadlineDateKey)
      date             <- scala.util.Try(LocalDate.parse(dateString)).toOption
      reasonString     <- session.get(ChangeDeadlineReasonKey)
      reason           <- ChangeDeadlineReason.values.find(_.toString == reasonString)
      addMessageString <- session.get(ChangeDeadlineAddMessage)
      addMessage       <- addMessageString.toBooleanOption
      message =
        if addMessage then session.get(ChangeDeadlineMessageKey).filter(_.nonEmpty)
        else None
      if !addMessage || message.isDefined
    } yield ChangeDeadline(
      newDeadline = date,
      reason = reason,
      addMessage = addMessage,
      message = message
    )
}
