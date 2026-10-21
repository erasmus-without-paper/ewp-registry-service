package eu.erasmuswithoutpaper.registry.validators.imobilitytorsvalidator.index;

import eu.erasmuswithoutpaper.registry.validators.ApiValidator;
import eu.erasmuswithoutpaper.registry.validators.Combination;
import eu.erasmuswithoutpaper.registry.validators.ValidationStepWithStatus.Status;
import eu.erasmuswithoutpaper.registry.validators.imobilitytorsvalidator.IMobilityTorsSuiteState;
import eu.erasmuswithoutpaper.registry.validators.verifiers.Verifier;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

public class IMobilityTorsIndexValidationSuiteV3 extends IMobilityTorsIndexValidationSuite {
  IMobilityTorsIndexValidationSuiteV3(ApiValidator<IMobilityTorsSuiteState> validator,
      IMobilityTorsSuiteState state, ValidationSuiteConfig config, int version) {
    super(validator, state, config, version);
  }

  @Override
  //FindBugs is not smart enough to infer that actual type of this.currentState
  //is IMobilityTorsSuiteState not just SuiteState
  @SuppressFBWarnings("BC_UNCONFIRMED_CAST")
  protected void validateCombinationAny(Combination combination)
      throws SuiteBroken {
    Verifier hasAnyElementVerifier = omobilityIdVerifierFactory.expectResponseToBeNotEmpty();
    hasAnyElementVerifier.setCustomErrorMessage("The index response was empty, so checks that"
        + " depend on ToR identifiers could not be performed.");
    testParameters200(
        combination,
        "Request without parameters, expect 200 OK.",
        new ParameterList(),
        hasAnyElementVerifier,
        Status.FAILURE
    );

    testParameters200AsOtherEwpParticipant(
        combination,
        "Request without parameters as other EWP participant, expect 200 OK and empty response.",
        new ParameterList(),
        omobilityIdVerifierFactory.expectResponseToBeEmpty(),
        Status.FAILURE
    );

    final boolean noOMobilityIdReturned = !hasAnyElementVerifier.getVerificationResult();
    final String noOMobilitySkipReason = "OMobilities list was empty.";

    modifiedSinceTests(combination,
        null,
        null,
        true,
        noOMobilityIdReturned,
        noOMobilitySkipReason,
        omobilityIdVerifierFactory
    );
  }
}
