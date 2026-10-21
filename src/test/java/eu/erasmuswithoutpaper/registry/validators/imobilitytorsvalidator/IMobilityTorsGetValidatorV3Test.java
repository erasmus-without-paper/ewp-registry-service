package eu.erasmuswithoutpaper.registry.validators.imobilitytorsvalidator;


import static eu.erasmuswithoutpaper.registry.validators.TestValidationReportAsset.assertThat;

import java.util.ArrayList;

import eu.erasmuswithoutpaper.registry.validators.ApiValidator;
import eu.erasmuswithoutpaper.registry.validators.TestValidationReport;
import eu.erasmuswithoutpaper.registry.validators.imobilitytorsvalidator.get.IMobilityTorsGetValidator;
import org.springframework.beans.factory.annotation.Autowired;

import org.junit.jupiter.api.Test;

public class IMobilityTorsGetValidatorV3Test extends IMobilityTorsValidatorTestBaseV3 {
  @Autowired
  protected IMobilityTorsGetValidator validator;

  @Override
  protected ApiValidator<IMobilityTorsSuiteState> getValidator() {
    return validator;
  }

  @Override
  protected String getUrl() {
    return omobilityTorsGetUrl;
  }

  @Test
  public void testValidationOnValidServiceIsSuccessful() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(omobilityTorsIndexUrl,
        omobilityTorsGetUrl, this.client);
    TestValidationReport report = this.getRawReport(service);
    assertThat(report).isCorrect();
  }

  @Test
  public void testNotValidatingIMobilityTorsIdListIsDetected() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(omobilityTorsIndexUrl,
        omobilityTorsGetUrl, this.client) {
      @Override
      protected void errorMaxOMobilityIdsExceeded(RequestData requestData)
          throws ErrorResponseException {
        //Do nothing
      }
    };
    TestValidationReport report = this.getRawReport(service);
    assertThat(report)
        .containsFailure("Request more than <max-omobility-ids> known omobility_ids, expect 400.");
  }

  @Test
  public void testNotReportingMissingRequiredParametersAsAnErrorIsDetected() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(omobilityTorsIndexUrl,
        omobilityTorsGetUrl, this.client) {
      @Override
      protected void errorNoParams(RequestData requestData)
          throws ErrorResponseException {
        throw new ErrorResponseException(createIMobilityTorsGetResponse(new ArrayList<>()));
      }
    };
    TestValidationReport report = this.getRawReport(service);
    assertThat(report)
        .containsFailure("Request without parameters, expect 400.");
  }

  @Test
  public void testReturningWrongIMobilityTorIsDetected() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(omobilityTorsIndexUrl,
        omobilityTorsGetUrl, this.client) {
      @Override
      protected boolean filterIMoblityTorForGet(IMobilityTorEntry tor, RequestData requestData) {
        return !requestData.omobilityIds.contains(tor.tor.getOmobilityId());
      }
    };
    TestValidationReport report = this.getRawReport(service);
    assertThat(report)
        .containsFailure("Request one known and one unknown omobility_id, expect 200 and only "
            + "one omobility in response.");
  }

  @Test
  public void testReturningDataForUnknownOMobilityIdIsDetected() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(omobilityTorsIndexUrl,
        omobilityTorsGetUrl, this.client) {
      @Override
      protected boolean filterIMoblityTorForGet(IMobilityTorEntry tor, RequestData requestData) {
        return true;
      }
    };
    TestValidationReport report = this.getRawReport(service);
    assertThat(report)
        .containsFailure("Request one unknown omobility_id, expect 200 and empty response.");
  }

  @Test
  public void testSendingDataThatCallerHasNoAccessToIsDetected() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(omobilityTorsIndexUrl,
        omobilityTorsGetUrl, this.client) {
      @Override
      protected boolean filterIMoblityTorForGet(IMobilityTorEntry tor, RequestData requestData) {
        return requestData.omobilityIds.contains(tor.tor.getOmobilityId());
      }
    };
    TestValidationReport report = this.getRawReport(service);
    assertThat(report).containsFailure(
        "Request for one known omobility_id as other EWP participant, expect 200 OK and empty "
            + "response.");
  }

  @Test
  public void testTooLargeMaxIMobilityTorsIdsInManifestIsDetected() {
    IMobilityTorsServiceV3Valid service = new IMobilityTorsServiceV3Valid(omobilityTorsIndexUrl,
        omobilityTorsGetUrl, this.client) {
      @Override
      protected int getMaxOmobilityIds() {
        return super.getMaxOmobilityIds() - 1;
      }
    };
    TestValidationReport report = this.getRawReport(service);
    assertThat(report)
        .containsFailure("Request exactly <max-omobility-ids> known omobility_ids, "
            + "expect 200 and non-empty response.");
  }
}
