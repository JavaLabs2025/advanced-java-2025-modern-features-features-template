package org.lab.util;

import org.lab.enums.BugStatus;

public sealed interface BugType permits BugType.CriticalBug, BugType.MajorBug, BugType.MinorBug, BugType.Enhancement {

    String getTitle();
    String getDescription();
    BugStatus getDefaultStatus();

    record CriticalBug() implements BugType {
        @Override
        public String getTitle() { return "Критический баг"; }

        @Override
        public String getDescription() {
            return "Система падает или критическая функциональность не работает";
        }

        @Override
        public BugStatus getDefaultStatus() { return BugStatus.NEW; }
    }

    record MajorBug() implements BugType {
        @Override
        public String getTitle() { return "Существенный баг"; }

        @Override
        public String getDescription() {
            return "Основная функциональность работает некорректно";
        }

        @Override
        public BugStatus getDefaultStatus() { return BugStatus.FIXED; }
    }

    record MinorBug() implements BugType {
        @Override
        public String getTitle() { return "Незначительный баг"; }

        @Override
        public String getDescription() {
            return "Небольшая проблема с UI или косметическая ошибка";
        }

        @Override
        public BugStatus getDefaultStatus() { return BugStatus.TESTED; }
    }

    record Enhancement() implements BugType {
        @Override
        public String getTitle() { return "Улучшение"; }

        @Override
        public String getDescription() {
            return "Предложение по улучшению существующей функциональности";
        }

        @Override
        public BugStatus getDefaultStatus() { return BugStatus.CLOSED; }
    }
}
