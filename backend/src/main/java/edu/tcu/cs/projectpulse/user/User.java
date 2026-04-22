package edu.tcu.cs.projectpulse.user;

import edu.tcu.cs.projectpulse.section.Section;
import edu.tcu.cs.projectpulse.team.Team;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    private String firstName;
    private String middleInitial;
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean active = true;

    @Column(length = 500)
    private String deactivationReason;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "section_id")
    private Section section;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "team_id")
    private Team team;

    @ManyToMany(mappedBy = "instructors", fetch = FetchType.EAGER)
    private Set<Team> supervisedTeams = new HashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getMiddleInitial() { return middleInitial; }
    public void setMiddleInitial(String middleInitial) { this.middleInitial = middleInitial; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getDeactivationReason() { return deactivationReason; }
    public void setDeactivationReason(String deactivationReason) { this.deactivationReason = deactivationReason; }
    public Section getSection() { return section; }
    public void setSection(Section section) { this.section = section; }
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    public Set<Team> getSupervisedTeams() { return supervisedTeams; }
    public void setSupervisedTeams(Set<Team> supervisedTeams) { this.supervisedTeams = supervisedTeams; }

    public String getFullName() {
        StringBuilder sb = new StringBuilder();
        if (firstName != null) sb.append(firstName);
        if (middleInitial != null && !middleInitial.isBlank()) sb.append(' ').append(middleInitial).append('.');
        if (lastName != null) sb.append(' ').append(lastName);
        return sb.toString().trim();
    }
}
