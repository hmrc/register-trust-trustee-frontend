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

package controllers.register.leadtrustee.individual

import base.SpecBase
import config.annotations.LeadTrusteeIndividual
import controllers.register.IndexValidation
import forms.YesNoFormProvider
import models.UserAnswers
import models.core.pages.FullName
import navigation.{FakeNavigator, Navigator}
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito
import org.mockito.Mockito.when
import org.scalacheck.Arbitrary.arbitrary
import pages.register.leadtrustee.individual.*
import play.api.data.Form
import play.api.inject.bind
import play.api.mvc.{AnyContentAsEmpty, AnyContentAsFormUrlEncoded}
import play.api.test.FakeRequest
import play.api.test.Helpers.{route, *}
import services.TrustsIndividualCheckService
import views.html.register.leadtrustee.individual.NinoYesNoView

import scala.concurrent.Future

class NinoYesNoControllerSpec extends SpecBase with IndexValidation {

  val messagePrefix       = "trustee.individual.ninoYesNo"
  val formProvider        = new YesNoFormProvider()
  val form: Form[Boolean] = formProvider.withPrefix(messagePrefix)

  val index                 = 0
  val trusteeName: FullName = FullName("FirstName", None, "LastName")

  lazy val ninoYesNo: String = routes.NinoYesNoController.onPageLoad(index, fakeDraftId).url

  val baseAnswers: UserAnswers = emptyUserAnswers
    .set(TrusteesNamePage(index), trusteeName)
    .success
    .value

  private val mockService            = Mockito.mock(classOf[TrustsIndividualCheckService])
  val numberOfFailedAttempts: Int    = 1
  val maxNumberOfFailedAttempts: Int = 3

  when(mockService.failedAttempts(any())(using any(), any()))
    .thenReturn(Future.successful(numberOfFailedAttempts))

  "ninoYesNo Controller" must {

    "return OK and the correct view for a GET" in {

      val application = applicationBuilder(userAnswers = Some(baseAnswers))
        .overrides(bind[TrustsIndividualCheckService].toInstance(mockService))
        .build()

      val request = FakeRequest(GET, ninoYesNo)

      val result = route(application, request).value

      val view = application.injector.instanceOf[NinoYesNoView]

      status(result) mustEqual OK

      contentAsString(result) mustEqual
        view(form, fakeDraftId, index, trusteeName.toString, disabled = false)(using request, messages).toString

      application.stop()
    }

    "return OK and the correct view for a GET when lead trustee matched" in {

      val userAnswers = baseAnswers
        .set(MatchedYesNoPage(index), true)
        .success
        .value

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[TrustsIndividualCheckService].toInstance(mockService))
        .build()

      val request = FakeRequest(GET, ninoYesNo)

      val result = route(application, request).value

      val view = application.injector.instanceOf[NinoYesNoView]

      status(result) mustEqual OK

      contentAsString(result) mustEqual
        view(form, fakeDraftId, index, trusteeName.toString, disabled = true)(using request, messages).toString

      application.stop()
    }

    "populate the view correctly on a GET when the question has previously been answered" in {

      val userAnswers = baseAnswers
        .set(TrusteeNinoYesNoPage(index), true)
        .success
        .value

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[TrustsIndividualCheckService].toInstance(mockService))
        .build()

      val request = FakeRequest(GET, ninoYesNo)

      val view = application.injector.instanceOf[NinoYesNoView]

      val result = route(application, request).value

      status(result) mustEqual OK

      contentAsString(result) mustEqual
        view(form.fill(true), fakeDraftId, index, trusteeName.toString, disabled = false)(using
          request,
          messages
        ).toString

      application.stop()
    }

    "redirect to the next page when valid data is submitted" in {

      val application =
        applicationBuilder(userAnswers = Some(baseAnswers))
          .overrides(
            bind[Navigator]
              .qualifiedWith(classOf[LeadTrusteeIndividual])
              .toInstance(new FakeNavigator())
          )
          .build()

      val request =
        FakeRequest(POST, ninoYesNo)
          .withFormUrlEncodedBody(("value", "true"))

      val result = route(application, request).value

      status(result) mustEqual SEE_OTHER

      redirectLocation(result).value mustEqual fakeNavigator.desiredRoute.url

      application.stop()
    }

    "redirect to matching locked page if lead trustee not matched 3 or more times" in {

      when(mockService.failedAttempts(any())(using any(), any()))
        .thenReturn(Future.successful(maxNumberOfFailedAttempts))

      val application =
        applicationBuilder(userAnswers = Some(baseAnswers))
          .overrides(bind[TrustsIndividualCheckService].toInstance(mockService))
          .build()

      val request = FakeRequest(GET, ninoYesNo)

      val result = route(application, request).value

      status(result) mustEqual SEE_OTHER

      redirectLocation(
        result
      ).value mustEqual controllers.register.leadtrustee.individual.routes.MatchingLockedController
        .onPageLoad(0, "draftId")
        .url

      application.stop()
    }

    "return a Bad Request and errors when invalid data is submitted" in {

      val application = applicationBuilder(userAnswers = Some(baseAnswers)).build()

      val request =
        FakeRequest(POST, ninoYesNo)
          .withFormUrlEncodedBody(("value", "invalid value"))

      val boundForm = form.bind(Map("value" -> "invalid value"))

      val view = application.injector.instanceOf[NinoYesNoView]

      val result = route(application, request).value

      status(result) mustEqual BAD_REQUEST

      contentAsString(result) mustEqual
        view(boundForm, fakeDraftId, index, trusteeName.toString, disabled = false)(using request, messages).toString

      application.stop()
    }

    "redirect to Session Expired for a GET if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      val request = FakeRequest(GET, ninoYesNo)

      val result = route(application, request).value

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual controllers.routes.SessionExpiredController.onPageLoad.url

      application.stop()
    }

    "redirect to Session Expired for a POST if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      val request =
        FakeRequest(POST, ninoYesNo)

      val result = route(application, request).value

      status(result) mustEqual SEE_OTHER

      redirectLocation(result).value mustEqual controllers.routes.SessionExpiredController.onPageLoad.url

      application.stop()
    }

    "for a GET" must {

      def getForIndex(index: Int): FakeRequest[AnyContentAsEmpty.type] = {
        val route = routes.NinoYesNoController.onPageLoad(index, fakeDraftId).url

        FakeRequest(GET, route)
      }

      validateIndex(
        arbitrary[Boolean],
        TrusteeNinoYesNoPage.apply,
        getForIndex
      )

    }

    "for a POST" must {

      def postForIndex(index: Int): FakeRequest[AnyContentAsFormUrlEncoded] = {

        val route =
          routes.NinoYesNoController.onPageLoad(index, fakeDraftId).url

        FakeRequest(POST, route)
          .withFormUrlEncodedBody(("value", "true"))
      }

      validateIndex(
        arbitrary[Boolean],
        TrusteeNinoYesNoPage.apply,
        postForIndex
      )
    }
  }

}
