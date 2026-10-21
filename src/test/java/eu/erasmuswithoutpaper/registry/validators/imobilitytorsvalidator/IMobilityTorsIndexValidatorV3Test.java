package eu.erasmuswithoutpaper.registry.validators.imobilitytorsvalidator;

import static eu.erasmuswithoutpaper.registry.validators.TestValidationReportAsset.assertThat;

import java.util.ArrayList;
import java.util.List;

import eu.erasmuswithoutpaper.registry.internet.Request;
import eu.erasmuswithoutpaper.registry.internet.Response;
import eu.erasmuswithoutpaper.registry.validators.ApiValidator;
import eu.erasmuswithoutpaper.registry.validators.TestValidationReport;
import eu.erasmuswithoutpaper.registry.validators.imobilitytorsvalidator.index.IMobilityTorsIndexValidator;
import org.springframework.beans.factory.annotation.Autowired;

import org.junit.jupiter.api.Test;

public class IMobilityTorsIndexValidatorV3Test extends IMobilityTorsValidatorTestBaseV3 {
  @Autowired
  protected IMobilityTorsIndexValidator validator;

  @Override
  protected ApiValidator<IMobilityTorsSuiteState> getValidator() {
    return validator;
  }

  @Override
  protected String getUrl() {
    return omobilityTorsIndexUrl;
  }

  @Test
  public void testValidationOnValidServiceIsSuccessful() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(
        omobilityTorsIndexUrl, omobilityTorsGetUrl, this.client);
    TestValidationReport report = this.getRawReport(service);
    assertThat(report).isCorrect();
  }

  @Test
  public void testReturningAnErrorWhenNoParamsAreProvidedIsDetected() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(
        omobilityTorsIndexUrl, omobilityTorsGetUrl, this.client) {
      @Override
      protected Response handleIMobilityTorsIndexRequest(
          Request request) throws ErrorResponseException {
        throw new ErrorResponseException(
            createErrorResponse(request, 400, "No parameters provided")
        );
      }
    };
    TestValidationReport report = this.getRawReport(service);
    assertThat(report).containsFailure(
        "Request without parameters, expect 200 OK.");
  }

  @Test
  public void testIgnoringMultipleModifiedSinceIsDetected() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(
        omobilityTorsIndexUrl, omobilityTorsGetUrl, this.client) {
      @Override
      protected void errorMultipleModifiedSince(
          RequestData requestData) throws ErrorResponseException {
        //Ignore
      }
    };
    TestValidationReport report = this.getRawReport(service);
    assertThat(report).containsFailure(
        "Request with multiple modified_since parameters, expect 400.");
  }

  @Test
  public void testNotUsingModifiedSinceIsDetected() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(
        omobilityTorsIndexUrl, omobilityTorsGetUrl, this.client) {
      @Override
      protected List<IMobilityTorEntry> filterIMobilityTorsByModifiedSince(
          List<IMobilityTorEntry> selectedIMobilityTors, RequestData requestData) {
        return selectedIMobilityTors;
      }
    };
    TestValidationReport report = this.getRawReport(service);
    assertThat(report).containsWarning(
        "Request with modified_since in the future, expect 200 OK and empty response");
  }

  @Test
  public void testReturnsEmptyResponseWhenModifiedSinceIsUsed() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(
        omobilityTorsIndexUrl, omobilityTorsGetUrl, this.client) {
      @Override
      protected List<IMobilityTorEntry> filterIMobilityTorsByModifiedSince(
          List<IMobilityTorEntry> selectedIMobilityTors, RequestData requestData) {
        if (requestData.modifiedSince != null) {
          return new ArrayList<>();
        }
        return selectedIMobilityTors;
      }
    };
    TestValidationReport report = this.getRawReport(service);
    assertThat(report).containsFailure(
        "Request with modified_since far in the past, expect 200 OK and non-empty response.");
  }

  @Test
  public void testEmptyIndexResponseReportsFailureAndExplainsSkippedChecks() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(
        omobilityTorsIndexUrl, omobilityTorsGetUrl, this.client) {
      @Override
      protected List<IMobilityTorEntry> filterNotPermittedIMobilityTors(
          List<IMobilityTorEntry> selectedIMobilityTors, RequestData requestData) {
        return new ArrayList<>();
      }
    };
    TestValidationReport report = this.getRawReport(service);
    assertThat(report).containsFailure("Request without parameters, expect 200 OK.");
    assertThat(report).containsText(
        "The index response was empty, so checks that depend on ToR identifiers could not be "
            + "performed.");
    org.assertj.core.api.Assertions.assertThat(report.toString()).doesNotContain(
        "provide parameters that will allow us to receive omobility-ids");
  }

  @Test
  public void testSendingDataThatCallerHasNoAccessToIsDetected() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(
        omobilityTorsIndexUrl, omobilityTorsGetUrl, this.client) {
      @Override
      protected boolean isCallerPermittedToSeeSendingHeiId(
          RequestData requestData, String sendingHeiId) {
        return true;
      }
    };
    TestValidationReport report = this.getRawReport(service);
    assertThat(report).containsFailure(
        "Request without parameters as other EWP participant, expect 200 OK and empty response.");
  }
}
