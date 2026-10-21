package eu.erasmuswithoutpaper.registry.validators.imobilitytorsvalidator.index;

import java.util.Collections;
import java.util.List;

import eu.erasmuswithoutpaper.registry.validators.ApiValidator;
import eu.erasmuswithoutpaper.registry.validators.HttpSecurityDescription;
import eu.erasmuswithoutpaper.registry.validators.ValidationParameter;
import eu.erasmuswithoutpaper.registry.validators.imobilitytorsvalidator.IMobilityTorsSuiteState;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

public class IMobilityTorsIndexSetupValidationSuiteV3
    extends IMobilityTorsIndexSetupValidationSuite {
  IMobilityTorsIndexSetupValidationSuiteV3(ApiValidator<IMobilityTorsSuiteState> validator,
      IMobilityTorsSuiteState state, ValidationSuiteConfig config, int version) {
    super(validator, state, config, version);
  }

  public static List<ValidationParameter> getParameters() {
    return Collections.emptyList();
  }

  //FindBugs is not smart enough to infer that actual type of this.currentState
  //is IMobilityTorsSuiteState not just SuiteState
  @Override
  @SuppressFBWarnings("BC_UNCONFIRMED_CAST")
  protected void runApiSpecificTests(HttpSecurityDescription securityDescription)
      throws SuiteBroken {
    this.currentState.receivingHeiId = getSelectedHeiId();
  }
}
