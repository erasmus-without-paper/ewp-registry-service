package eu.erasmuswithoutpaper.registry.validators.imobilitytorsvalidator.get;

import java.util.Arrays;

import eu.erasmuswithoutpaper.registry.validators.ApiValidator;
import eu.erasmuswithoutpaper.registry.validators.Combination;
import eu.erasmuswithoutpaper.registry.validators.ValidationStepWithStatus.Status;
import eu.erasmuswithoutpaper.registry.validators.imobilitytorsvalidator.IMobilityTorsSuiteState;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

public class IMobilityTorsGetValidationSuiteV3 extends IMobilityTorsGetValidationSuite {
  IMobilityTorsGetValidationSuiteV3(ApiValidator<IMobilityTorsSuiteState> validator,
      IMobilityTorsSuiteState state, ValidationSuiteConfig config, int version) {
    super(validator, state, config, version);
  }

  @Override
  //FindBugs is not smart enough to infer that actual type of this.currentState
  //is IMobilityTorsSuiteState not just SuiteState
  @SuppressFBWarnings("BC_UNCONFIRMED_CAST")
  protected void validateCombinationAny(Combination combination)
      throws SuiteBroken {

    testParameters200(
        combination,
        "Request for one of known omobility_ids, expect 200 OK.",
        new ParameterList(
            new Parameter(
                "omobility_id",
                this.currentState.omobilityId)
        ),
        omobilityIdVerifierFactory.expectResponseToContainExactly(
            Arrays.asList(this.currentState.omobilityId)
        )
    );

    testParameters200AsOtherEwpParticipant(
        combination,
        "Request for one known omobility_id as other EWP participant, expect 200 OK and empty "
            + "response.",
        new ParameterList(
            new Parameter("omobility_id", this.currentState.omobilityId)
        ),
        omobilityIdVerifierFactory.expectResponseToBeEmpty(),
        Status.FAILURE
    );

    generalTestsIds(combination,
        null, null,
        "omobility",
        this.currentState.omobilityId, this.currentState.maxOmobilityIds,
        true,
        omobilityIdVerifierFactory
    );
  }
}
