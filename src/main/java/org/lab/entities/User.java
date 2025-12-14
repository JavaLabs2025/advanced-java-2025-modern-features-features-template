package org.lab.entities;

import lombok.*;
import org.lab.enums.SystemRole;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class User {

    private Long id;
    private String username;
    private String password;
    private String email;
    private String fullName;
    private SystemRole systemRole;
    private Set<Long> projectIds;
}
