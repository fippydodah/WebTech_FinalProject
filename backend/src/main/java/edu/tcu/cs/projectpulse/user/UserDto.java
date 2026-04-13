package edu.tcu.cs.projectpulse.user;

public record UserDto(
        Long id,
        String email,
        String firstName,
        String middleInitial,
        String lastName,
        Role role,
        boolean active,
        Long sectionId,
        String sectionName,
        Long teamId,
        String teamName
) {
    public static UserDto from(User u) {
        return new UserDto(
                u.getId(),
                u.getEmail(),
                u.getFirstName(),
                u.getMiddleInitial(),
                u.getLastName(),
                u.getRole(),
                u.isActive(),
                u.getSection() == null ? null : u.getSection().getId(),
                u.getSection() == null ? null : u.getSection().getName(),
                u.getTeam() == null ? null : u.getTeam().getId(),
                u.getTeam() == null ? null : u.getTeam().getName()
        );
    }
}
