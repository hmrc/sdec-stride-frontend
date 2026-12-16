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

package uk.gov.hmrc.sdecstridefrontend

import play.api.inject.{Binding, Module as AppModule}
import play.api.{Configuration, Environment}
import uk.gov.hmrc.sdecstridefrontend.controllers.actions.{DataRequiredAction, DataRequiredActionImpl, DataRetrievalAction, DataRetrievalActionImpl}
import uk.gov.hmrc.sdecstridefrontend.repositories.{SessionRepository, SessionRepositoryAlgebra}
import uk.gov.hmrc.sdecstridefrontend.security.action.{StrideAuth, StrideAuthAlgebra}
import uk.gov.hmrc.sdecstridefrontend.security.service.{EnrolmentService, EnrolmentServiceAlgebra}

import java.time.Clock

class Module extends AppModule {

  override def bindings(
    environment:   Environment,
    configuration: Configuration
  ): Seq[Binding[?]] =
    Seq(
      bind[EnrolmentServiceAlgebra].to[EnrolmentService],
      bind[StrideAuthAlgebra].to[StrideAuth],
      bind[SessionRepositoryAlgebra].to[SessionRepository],
      bind[DataRetrievalAction].to[DataRetrievalActionImpl],
      bind[DataRequiredAction].to[DataRequiredActionImpl],
      bind[Clock].toInstance(Clock.systemDefaultZone) // inject if current time needs to be controlled in unit tests
    )

}
