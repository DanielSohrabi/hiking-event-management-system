package seg3102.carhms.contracts

import io.cucumber.junit.platform.engine.Constants
import org.junit.platform.suite.api.ConfigurationParameter
import org.junit.platform.suite.api.IncludeEngines
import org.junit.platform.suite.api.SelectClasspathResource
import org.junit.platform.suite.api.Suite

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("contracts/create_hike.feature")
@SelectClasspathResource("contracts/cancel_hike.feature")
@SelectClasspathResource("contracts/close_hike.feature")
@SelectClasspathResource("contracts/send_hike_reminder.feature")
@SelectClasspathResource("contracts/sign_up_for_hike.feature")
@SelectClasspathResource("contracts/cancel_signup.feature")
@ConfigurationParameter(
    key = Constants.GLUE_PROPERTY_NAME,
    value = "seg3102.carhms.contracts"
)
class CucumberContracts
