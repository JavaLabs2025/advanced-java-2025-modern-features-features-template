package org.lab.domain.application.impl;

import java.time.Duration;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Subtask;
import org.lab.domain.application.QualityGateService;

@SuppressWarnings("preview")
public class QualityGateServiceImpl implements QualityGateService {

    @Override
    public ComplianceResult checkTicketReadyToClose(String ticketId) {

        try (var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.allSuccessfulOrThrow(),
                config -> config.withTimeout(Duration.ofSeconds(5))
        )) {

            Subtask<Boolean> testsTask = scope.fork(() -> checkCiTests(ticketId));
            Subtask<Boolean> docsTask = scope.fork(() -> checkDocumentation(ticketId));
            Subtask<Boolean> coverageTask = scope.fork(() -> checkCodeCoverage(ticketId));

            scope.join();

            boolean allPassed = testsTask.get() && docsTask.get() && coverageTask.get();

            if (allPassed) {
                return new ComplianceResult(true, "All Quality Gates passed.");
            } else {
                return new ComplianceResult(false, "Verification failed logic check.");
            }
        } catch (StructuredTaskScope.TimeoutException e) {
            return new ComplianceResult(false, "Quality check timed out (2s limit).");
        } catch (Exception e) {
            return new ComplianceResult(false, "System Error: " + e.getMessage());
        }
    }

    private boolean checkCiTests(String ticketId) throws InterruptedException {
        Thread.sleep(100);
        return true;
    }

    private boolean checkDocumentation(String ticketId) throws InterruptedException {
        Thread.sleep(150);
        return true;
    }

    private boolean checkCodeCoverage(String ticketId) throws InterruptedException {
        Thread.sleep(50);
        return true;
    }
}
