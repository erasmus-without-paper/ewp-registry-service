package eu.erasmuswithoutpaper.registry.validators.imobilitytorsvalidator.index;

import java.util.List;

import eu.erasmuswithoutpaper.registry.documentbuilder.EwpDocBuilder;
import eu.erasmuswithoutpaper.registry.internet.Internet;
import eu.erasmuswithoutpaper.registry.validators.ApiEndpoint;
import eu.erasmuswithoutpaper.registry.validators.ApiValidator;
import eu.erasmuswithoutpaper.registry.validators.SemanticVersion;
import eu.erasmuswithoutpaper.registry.validators.ValidatorKeyStoreSet;
import eu.erasmuswithoutpaper.registry.validators.ValidatorTestStep;
import eu.erasmuswithoutpaper.registry.validators.imobilitytorsvalidator.IMobilityTorsSuiteState;
import eu.erasmuswithoutpaper.registryclient.RegistryClient;
import org.springframework.stereotype.Service;

@Service
public class IMobilityTorsIndexValidator extends ApiValidator<IMobilityTorsSuiteState> {

  public IMobilityTorsIndexValidator(EwpDocBuilder docBuilder, Internet internet,
      RegistryClient client, ValidatorKeyStoreSet validatorKeyStoreSet) {
    super(docBuilder, internet, client, validatorKeyStoreSet, "imobility-tors",
        ApiEndpoint.INDEX);
  }

  @ValidatorTestStep(maxMajorVersion = "2")
  public ValidationSuiteInfo<IMobilityTorsSuiteState> apiTests = new ValidationSuiteInfo<>(
      IMobilityTorsIndexSetupValidationSuite::new,
      IMobilityTorsIndexSetupValidationSuite.getParameters(),
      IMobilityTorsIndexValidationSuite::new);

  @ValidatorTestStep(minMajorVersion = "3")
  public ValidationSuiteInfo<IMobilityTorsSuiteState> apiTestsV3 = new ValidationSuiteInfo<>(
      IMobilityTorsIndexSetupValidationSuiteV3::new,
      IMobilityTorsIndexSetupValidationSuiteV3.getParameters(),
      IMobilityTorsIndexValidationSuiteV3::new);

  @Override
  protected List<ValidationSuiteInfoWithVersions<IMobilityTorsSuiteState>>
      getValidationSuites() {
    return getValidationSuitesFromValidator(this);
  }

  @Override
  protected IMobilityTorsSuiteState createState(String url, SemanticVersion version) {
    return new IMobilityTorsSuiteState(url, version);
  }
}
