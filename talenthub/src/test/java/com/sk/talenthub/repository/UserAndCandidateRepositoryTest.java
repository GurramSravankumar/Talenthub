package com.sk.talenthub.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.profile.entity.Profile;
import com.sk.talenthub.skill.entity.Project;
import com.sk.talenthub.skill.entity.Skill;
import com.sk.talenthub.skill.repository.ProjectRepository;
import com.sk.talenthub.skill.repository.SkillRepository;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;
import com.sk.talenthub.user.repository.UserRepository;

import jakarta.persistence.EntityManager;

@DataJpaTest
class UserAndCandidateRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndQueryUserByEmailAndRole() {
        User user = userRepository.save(User.builder()
                .email("sravan@talenthub.com")
                .password("EncodedPass@123")
                .role(Role.CANDIDATE)
                .enabled(true)
                .build());

        Optional<User> found = userRepository.findByEmail("sravan@talenthub.com");
        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(user.getId());
        assertThat(userRepository.existsByEmail("sravan@talenthub.com")).isTrue();
        assertThat(userRepository.findByRole(Role.CANDIDATE)).hasSize(1);
    }

    @Test
    void shouldSaveCandidateWithProfileSkillsAndProjects() {
        User user = userRepository.save(User.builder()
                .email("candidate@talenthub.com")
                .password("EncodedPass@123")
                .role(Role.CANDIDATE)
                .enabled(true)
                .build());

        Skill springBoot = skillRepository.save(Skill.builder().name("Spring Boot").build());
        Skill mysql = skillRepository.save(Skill.builder().name("MySQL").build());

        Profile profile = Profile.builder()
                .firstName("Sravan")
                .lastName("Kumar")
                .phoneNumber("9398543230")
                .headline("Java Backend Developer")
                .summary("Spring Boot and Hibernate developer")
                .build();

        Candidate candidate = candidateRepository.save(Candidate.builder()
                .user(user)
                .profile(profile)
                .skills(Set.of(springBoot, mysql))
                .build());

        Project project = projectRepository.save(Project.builder()
                .candidate(candidate)
                .title("TalentHub Platform")
                .description("Recruitment platform with AI resume analyzer")
                .startDate(LocalDate.of(2026, 1, 1))
                .ongoing(true)
                .skills(Set.of(springBoot))
                .build());

        entityManager.flush();
        entityManager.clear();

        Optional<Candidate> foundCandidate = candidateRepository.findByUser(user);
        assertThat(foundCandidate).isPresent();
        assertThat(foundCandidate.get().getProfile().getFirstName()).isEqualTo("Sravan");

        Set<Skill> candidateSkills = skillRepository.findByCandidatesId(candidate.getId());
        assertThat(candidateSkills).hasSize(2);

        List<Project> candidateProjects = projectRepository.findByCandidateId(candidate.getId());
        assertThat(candidateProjects).hasSize(1);
        assertThat(candidateProjects.get(0).getId()).isEqualTo(project.getId());

        List<Project> skillProjects = projectRepository.findBySkillsId(springBoot.getId());
        assertThat(skillProjects).hasSize(1);
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void shouldStoreSkillInHibernateSecondLevelCache() {
        Skill skill = skillRepository.save(Skill.builder().name("Hibernate-" + System.nanoTime()).build());
        skillRepository.findById(skill.getId());

        boolean cached = entityManager.getEntityManagerFactory()
                .getCache()
                .contains(Skill.class, skill.getId());
        assertThat(cached).isTrue();
    }
}
