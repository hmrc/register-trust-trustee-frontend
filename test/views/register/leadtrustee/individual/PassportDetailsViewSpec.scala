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

package views.register.leadtrustee.individual

import forms.PassportOrIdCardFormProvider
import models.core.pages.FullName
import models.registration.pages.PassportOrIdCardDetails
import play.api.data.Form
import play.twirl.api.HtmlFormat
import utils.InputOption
import utils.countryOptions.{CountryOptions, CountryOptionsNonUK}
import views.behaviours.QuestionViewBehaviours
import views.html.register.leadtrustee.individual.PassportDetailsView

class PassportDetailsViewSpec extends QuestionViewBehaviours[PassportOrIdCardDetails] {

  val messageKeyPrefix = "leadTrustee.individual.passportDetails"

  val name: FullName = FullName("First", None, "last")

  override val form: Form[PassportOrIdCardDetails] =
    injector.instanceOf[PassportOrIdCardFormProvider].apply("leadTrustee.individual.passportDetails")

  lazy val countryOptions: Seq[InputOption] = injector.instanceOf[CountryOptions].options()

  "PassportDetailsView view" must {

    val view = viewFor[PassportDetailsView](Some(emptyUserAnswers))

    val countryOptions: Seq[InputOption] = app.injector.instanceOf[CountryOptionsNonUK].options()

    def applyView(form: Form[?]): HtmlFormat.Appendable =
      view.apply(form, countryOptions, draftId, 0, name.toString)(using fakeRequest, messages)

    behave like normalPage(applyView(form), messageKeyPrefix)

    behave like pageWithTitle(applyView(form), messageKeyPrefix, name)

    behave like pageWithBackLink(applyView(form))

    behave like pageWithPassportOrIDCardDetailsFields(
      form,
      applyView,
      messageKeyPrefix,
      Seq(("country", None), ("number", None)),
      "expiryDate",
      name.toString
    )

    behave like pageWithASubmitButton(applyView(form))

  }

}
