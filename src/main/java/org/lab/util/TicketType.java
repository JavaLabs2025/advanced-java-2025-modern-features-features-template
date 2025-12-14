package org.lab.util;

import java.util.Random;

public record TicketType(String titlePrefix, String descriptionTemplate) {

    public String generateDescription(String projectName) {
        return STR."""
                    \{descriptionTemplate}
                    Проект: \{projectName}
                    Приоритет: \{new Random().nextInt(5) + 1}
                    """;
    }
}
