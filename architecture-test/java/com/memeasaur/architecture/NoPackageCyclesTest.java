package com.memeasaur.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.importer.Location;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

// Compiled into every Java module's tests, so each mode is checked with the sources it compiles.
@AnalyzeClasses(packages = "com.memeasaur", importOptions = {ImportOption.DoNotIncludeTests.class, NoPackageCyclesTest.DoNotIncludeGenerated.class})
class NoPackageCyclesTest {
    // jOOQ's generated code has cycles of its own, see supabase/generate-code.sh
    public static class DoNotIncludeGenerated implements ImportOption {
        @Override
        public boolean includes(Location location) {
            return !location.contains("/com/memeasaur/database/");
        }
    }

    // (**) takes the whole package name, so every package is its own slice
    @ArchTest
    static final ArchRule PACKAGES_HAVE_NO_CYCLES = slices().matching("com.memeasaur.(**)").should().beFreeOfCycles();
}
