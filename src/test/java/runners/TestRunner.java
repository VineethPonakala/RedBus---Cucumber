package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Entry point. Cucumber finds the .feature files, matches every step to a Java method
 * in the "glue" packages, and runs the scenarios selected by "tags".
 *
 * Default: run scenarios that are automated and not marked manual.
 * Override from the command line, e.g.:
 *   mvn test -Dcucumber.filter.tags="@SU-001"
 *   mvn test -Dcucumber.filter.tags="@Signup and @automated"
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"stepdefinitions", "hooks"},
        tags = "@automated and not @manual",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/report.html",
                "json:target/cucumber-reports/cucumber.json"
        },
        monochrome = true
)
public class TestRunner extends AbstractTestNGCucumberTests {
}
