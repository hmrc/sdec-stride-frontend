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

package uk.gov.hmrc.sdecstridefrontend.controllers.createthread

import org.scalatest.matchers.must.Matchers.mustBe
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.data.Forms.{text as mappingText, *}
import play.api.data.{Form, Forms}
import play.api.http.Status
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.api.{Application, inject}
import uk.gov.hmrc.sdecstridefrontend.forms.RecipientDetails
import uk.gov.hmrc.sdecstridefrontend.forms.RecipientDetailsFormProvider

class RecipientDetailsControllerSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  override def fakeApplication(): Application = new GuiceApplicationBuilder().build()

//<<<<<<< HEAD
//  private val fakeRequest = FakeRequest("GET", "/sdec-stride-frontend")
//    .withFormUrlEncodedBody(
//      "firstName" -> "John",
//      "lastName"  -> "Doe"
//    )
//  private val controller = app.injector.instanceOf[RecipientDetailsController]
//
//  "onPageLoad" should {
//
//    "return 200 with html response when sent GET" in {
//      val result = controller.onPageLoad(fakeRequest)
//      status(result) mustBe Status.OK
//      contentType(result) mustBe Some("text/html")
//      charset(result) mustBe Some("utf-8")
//=======

  private val controller = app.injector.instanceOf[RecipientDetailsController]

  "GET /create-thread/recipient-details" should {
    "return the recipient details page" in {
      val result = controller.onPageLoad(FakeRequest("GET", "/create-thread/recipient-details"))

      status(result)        shouldBe Status.OK
      contentType(result)   shouldBe Some("text/html")
      charset(result)       shouldBe Some("utf-8")
      contentAsString(result) should include("Recipient details")
    }
  }

  "POST /create-thread/recipient-details" should {
    "redirect to thread type when the form is valid" in {
      val request =
        FakeRequest("POST", "/create-thread/recipient-details").withFormUrlEncodedBody(
          "firstName"               -> "Jane",
          "lastName"                -> "Doe",
          "email"                   -> "jane.doe@example.com",
          "phoneNumber"             -> "07000000000",
          "nationalInsuranceNumber" -> "AA123456A",
          "hasRelatedCase"          -> "true",
          "caseReferenceNumber"     -> "CS1234567TF890"
        )

      val result = controller.onSubmit()(request)

      status(result)           shouldBe Status.SEE_OTHER
      redirectLocation(result) shouldBe Some(routes.ThreadTypeController.onPageLoad().url)
    }

    "return 400 when the form is invalid" in {
      val request = FakeRequest("POST", "/create-thread/recipient-details").withFormUrlEncodedBody()
      val result  = controller.onSubmit()(request)

      status(result) shouldBe Status.BAD_REQUEST
    }

    Seq(
      "the case reference is missing"             -> "",
      "the case reference has invalid characters" -> "CS-123!"
    ).foreach { (scenario, reference) =>
      s"return 400 when $scenario" in {
        val request =
          FakeRequest("POST", "/create-thread/recipient-details").withFormUrlEncodedBody(
            "firstName"               -> "Jane",
            "lastName"                -> "Doe",
            "email"                   -> "jane.doe@example.com",
            "phoneNumber"             -> "07000000000",
            "nationalInsuranceNumber" -> "AA123456A",
            "hasRelatedCase"          -> "true",
            "caseReferenceNumber"     -> reference
          )

        status(controller.onSubmit()(request)) shouldBe Status.BAD_REQUEST
      }
    }
  }

  "onSubmit" should {
    val fakeRequest = FakeRequest("POST", "/sdec-stride-frontend")

    "return 303 See Other when sent a POST with valid form" in {
      val fakeRequestWithFormData = fakeRequest
        .withFormUrlEncodedBody(
          "firstName"               -> "John",
          "lastName"                -> "Doe",
          "email"                   -> "john.doe@example.com",
          "phoneNumber"             -> "07777777777",
          "nationalInsuranceNumber" -> "AB123456C",
          "hasRelatedCase"          -> "false"
        )
      val result = controller.onSubmit()(fakeRequestWithFormData)
      status(result) mustBe Status.SEE_OTHER
      redirectLocation(result) mustBe Some(routes.ThreadTypeController.onPageLoad().url)
    }

    "return 400 if RecipientDetailsFormProvider fails to validate form provided" in {
      val failingRecipientDetailsFormProvider = new RecipientDetailsFormProvider {
        override def apply(): Form[RecipientDetails] = Form(
          mapping(
            "firstName"               -> mappingText,
            "lastName"                -> mappingText,
            "email"                   -> mappingText,
            "phoneNumber"             -> mappingText,
            "nationalInsuranceNumber" -> mappingText,
            "hasRelatedCase"          -> Forms.boolean,
            "caseReferenceNumber"     -> optional(mappingText)
          )(RecipientDetails.apply)(rd =>
            Some(
              (
                rd.firstName,
                rd.lastName,
                rd.email,
                rd.phoneNumber,
                rd.nationalInsuranceNumber,
                rd.hasRelatedCase,
                rd.caseReferenceNumber
              )
            )
          ).verifying("error.always_fails", _ => false)
        )
      }

      val alwaysFailingApp = new GuiceApplicationBuilder()
        .overrides(inject.bind[RecipientDetailsFormProvider].toInstance(failingRecipientDetailsFormProvider))
        .build()

      val alwaysFailingController = alwaysFailingApp.injector.instanceOf[RecipientDetailsController]

      val fakeRequestWithFormData = fakeRequest
        .withFormUrlEncodedBody(
          "firstName"               -> "John",
          "lastName"                -> "Doe",
          "email"                   -> "john.doe@example.com",
          "phoneNumber"             -> "07777777777",
          "nationalInsuranceNumber" -> "AB123456C"
        )
      val result = alwaysFailingController.onSubmit()(fakeRequestWithFormData)
      status(result) mustBe Status.BAD_REQUEST
    }
  }

}
