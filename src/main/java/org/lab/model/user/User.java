package org.lab.model.user;

import java.util.UUID;

public sealed interface User permits Developer, Manager, TeamLead, Tester {
    UUID id();
}
