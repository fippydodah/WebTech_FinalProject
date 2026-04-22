package edu.tcu.cs.projectpulse.user;

import java.util.Comparator;
import java.util.List;

public record UserDto(
        Long id,
        String email,
        String firstName,
        String middleInitial,
        String lastName,
        Role role,
        boolean active,
        String deactivationReason,
        Long sectionId,
        String sectionName,
        Long teamId,
        String teamName,
        List<SupervisedTeamInfo> supervisedTeams
) {
    public record SupervisedTeamInfo(Long id, String name, Long sectionId, String sectionName) {}

    public static UserDto from(User u) {
        return new UserDto(
                u.getId(),
                u.getEmail(),
                u.getFirstName(),
                u.getMiddleInitial(),
                u.getLastName(),
                u.getRole(),
                u.isActive(),
                u.getDeactivationReason(),
                u.getSection() == null ? null : u.getSection().getId(),
                u.getSection() == null ? null : u.getSection().getName(),
                u.getTeam() == null ? null : u.getTeam().getId(),
                u.getTeam() == null ? null : u.getTeam().getName(),
                u.getSupervisedTeams().stream()
                        .map(t -> new SupervisedTeamInfo(
                                t.getId(), t.getName(),
                                t.getSection().getId(), t.getSection().getName()))
                        .sorted(Comparator.comparing(SupervisedTeamInfo::sectionName, Comparator.reverseOrder()))
                        .toList()
        );
    }
}
