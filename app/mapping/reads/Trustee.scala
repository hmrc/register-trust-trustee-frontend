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

package mapping.reads

import mapping.registration.IdentificationMapper.buildAddress
import models.AddressType
import models.core.pages.{Address, UKAddress}
import play.api.libs.json.{JsSuccess, Reads}

import scala.language.implicitConversions

trait Trustee {
  val isLead: Boolean = false
}

trait LeadTrustee extends Trustee {
  override val isLead: Boolean = true

  val address: Address
  def hasUkAddress: Boolean    = address.isInstanceOf[UKAddress]
  def addressType: AddressType = buildAddress(address)

  val telephoneNumber: String
}

object Trustee {

  given reads: Reads[Trustee] =
    TrusteeIndividual.reads
      .widen[Trustee]
      .orElse(LeadTrusteeIndividual.reads.widen[Trustee])
      .orElse(TrusteeOrganisation.reads.widen[Trustee])
      .orElse(LeadTrusteeOrganisation.reads.widen[Trustee])

  given optionalReads: Reads[Option[Trustee]] =
    reads
      .map[Option[Trustee]](Some(_))
      .orElse(Reads[Option[Trustee]](_ => JsSuccess(None)))

}
