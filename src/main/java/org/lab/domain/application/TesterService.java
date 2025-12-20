package org.lab.domain.application;

import java.util.List;
import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.BugReport;

public interface TesterService {
    BugReport createBug(User tester, String projectId, String title, String description);

    BugReport verifyBugFix(User tester, String bugId, boolean approved);

    List<BugReport> getBugsReadyForVerification(User tester, String projectId);
}
