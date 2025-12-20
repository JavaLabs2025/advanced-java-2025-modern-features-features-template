package org.lab.domain.application;

public interface QualityGateService {

    record ComplianceResult(boolean passed, String message) {
    }

    ComplianceResult checkTicketClosed(String ticketId);
}
