import sbt.Setting
import scoverage.ScoverageKeys

object CodeCoverageSettings {

  private val excludedPackages: Seq[String] = Seq(
    "<empty>",
    "Reverse.*",
    "app.*",
    "uk.gov.hmrc.BuildInfo",
    "prod.*",
    ".*Routes.*",
    "testOnly.*",
    "testOnlyDoNotUseInAppConf.*",
    ".*.models.*",
    ".*.viewsmodels.*",
    ".*.validators.*",
    ".*.pages.*"
  )

  private val excludedFiles: Seq[String] = Seq(
    ".*Algebra",
    ".*ViewUtils",
    ".*Heading",
    ".*ThreadTypeFormProvider",
    ".*ThreadTypeOptions",
    ".*ResponseTypeOptions",
    ".*Constraints",
    ".*Formatters",
    ".*Query",
    ".*Implicits",
    ".*UserAnswers",
    ".*CreateThreadSession",
    ".*ThreadHistoryProvider"
  )

  val settings: Seq[Setting[_]] = Seq(
    ScoverageKeys.coverageExcludedPackages := excludedPackages.mkString(";"),
    ScoverageKeys.coverageExcludedFiles := excludedFiles.mkString(";"),
    ScoverageKeys.coverageMinimumStmtTotal := 91,
    ScoverageKeys.coverageFailOnMinimum := true,
    ScoverageKeys.coverageHighlighting := true
  )

}
