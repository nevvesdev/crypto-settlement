package br.com.nevvesdev.cryptoset;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
		packages = "br.com.nevvesdev.cryptoset",
		importOptions = ImportOption.DoNotIncludeTests.class
)
class ArchitectureRulesTest {

	@ArchTest
	static final ArchRule domainMustNotDependOnFrameworksOrOuterLayers =
			noClasses()
					.that().resideInAPackage("..domain..")
					.should().dependOnClassesThat().resideInAnyPackage(
							"org.springframework..",
							"jakarta.persistence..",
							"jakarta.validation..",
							"..application..",
							"..adapter.."
					)
					.allowEmptyShould(true);

	@ArchTest
	static final ArchRule applicationMustNotDependOnAdapters =
			noClasses()
					.that().resideInAPackage("..application..")
					.should().dependOnClassesThat().resideInAPackage("..adapter..")
					.allowEmptyShould(true);

	@ArchTest
	static final ArchRule applicationMustNotDependOnFrameworks =
			noClasses()
					.that().resideInAPackage("..application..")
					.should().dependOnClassesThat().resideInAnyPackage(
							"org.springframework..",
							"jakarta.persistence..",
							"jakarta.validation.."
					)
					.allowEmptyShould(true);

	@ArchTest
	static final ArchRule settlementDomainMustNotDependOnPaymentModule =
			noClasses()
					.that().resideInAPackage("..settlement.domain..")
					.should().dependOnClassesThat().resideInAPackage("..payment..");

	@ArchTest
	static final ArchRule settlementApplicationMustNotDependOnPaymentModule =
			noClasses()
					.that().resideInAPackage("..settlement.application..")
					.should().dependOnClassesThat().resideInAPackage("..payment..");

	@ArchTest
	static final ArchRule reconciliationApplicationMustNotDependOnOtherModules =
			noClasses()
					.that().resideInAPackage("..reconciliation.application..")
					.should().dependOnClassesThat().resideInAnyPackage(
							"..payment..",
							"..settlement..",
							"..adapter..",
							"org.springframework.."
					);

	@ArchTest
	static final ArchRule reconciliationMustNotDependOnOtherModuleDomains =
			noClasses()
					.that().resideInAPackage("..reconciliation..")
					.should().dependOnClassesThat().resideInAnyPackage(
							"..payment.domain..",
							"..settlement.domain.."
					);
}
