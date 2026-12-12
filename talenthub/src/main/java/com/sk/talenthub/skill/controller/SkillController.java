package com.sk.talenthub.skill.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sk.talenthub.skill.dto.SkillResponse;
import com.sk.talenthub.skill.entity.Skill;
import com.sk.talenthub.skill.service.SkillService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/skills")
public class SkillController {

    private final SkillService skillService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<SkillResponse> createSkill(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        Skill skill = skillService.createSkill(name == null ? "" : name);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(skill));
    }

    @GetMapping
    public ResponseEntity<List<SkillResponse>> getAllSkills() {
        return ResponseEntity.ok(skillService.getAllSkills().stream().map(this::toResponse).toList());
    }

    @GetMapping("/{skillId}")
    public ResponseEntity<SkillResponse> getSkillById(@PathVariable Long skillId) {
        return ResponseEntity.ok(toResponse(skillService.getSkillById(skillId)));
    }

    @DeleteMapping("/{skillId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteSkill(@PathVariable Long skillId) {
        skillService.deleteSkill(skillId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<List<SkillResponse>> getMySkills(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(skillService.getMySkills(user).stream().map(this::toResponse).toList());
    }

    @PostMapping("/me/{skillId}")
    public ResponseEntity<Void> addSkillToMyProfile(
            Authentication authentication,
            @PathVariable Long skillId) {
        User user = userService.getCurrentUser(authentication.getName());
        skillService.addSkillToMyProfile(user, skillId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/me/{skillId}")
    public ResponseEntity<Void> removeSkillFromMyProfile(
            Authentication authentication,
            @PathVariable Long skillId) {
        User user = userService.getCurrentUser(authentication.getName());
        skillService.removeSkillFromMyProfile(user, skillId);
        return ResponseEntity.noContent().build();
    }

    private SkillResponse toResponse(Skill skill) {
        return new SkillResponse(skill.getId(), skill.getName());
    }
}
