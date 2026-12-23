package com.memeasaur.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

// Compiled into every Java module's tests, so each mode is checked with the sources it compiles.
@AnalyzeClasses(packages = "com.memeasaur", importOptions = ImportOption.DoNotIncludeTests.class)
class NoPackageCyclesTest {
    // (**) takes the whole package name, so every package is its own slice
    @ArchTest
    static final ArchRule PACKAGES_HAVE_NO_CYCLES = slices().matching("com.memeasaur.(**)").should().beFreeOfCycles();
}
