package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiFlowTests {
    @Autowired private MockMvc mvc;
    @Autowired private SkillRepository skillRepository;
    @Autowired private DeveloperRepository developerRepository;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private EntityManager entityManager;
    @Autowired private PlatformTransactionManager transactionManager;

    @Test
    void developerAndProjectFlowsUseDtosAndPersistChanges() throws Exception {
        Skill java = skillRepository.save(new Skill("Java", "language"));

        MvcResult createdDeveloper = mvc.perform(post("/api/v1/developers")
                        .contentType("application/json")
                        .content("""
                                {"name":"Avery Dev","email":"avery@example.test","phoneNumber":"+15551234567",
                                 "bio":"Backend developer","githubUrl":"https://github.com/avery",
                                 "linkedInUrl":null,"yearsOfExperience":4.5,"skillIds":[%d]}
                                """.formatted(java.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.skills[0]").value("Java"))
                .andReturn();
        long developerId = idFrom(createdDeveloper.getResponse().getContentAsString(), "id");

        mvc.perform(get("/api/v1/developers/{id}", developerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("avery@example.test"));
        mvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Avery Dev"));
        mvc.perform(get("/api/v1/developers/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(developerId));
        mvc.perform(get("/api/v1/developers/search").param("skill", "Kotlin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mvc.perform(put("/api/v1/developers/{id}", developerId)
                        .contentType("application/json")
                        .content("""
                                {"name":"Avery Updated","email":"avery@example.test","phoneNumber":"+15551234567",
                                 "bio":"Updated profile","githubUrl":null,"linkedInUrl":null,
                                 "yearsOfExperience":5.0,"skillIds":[%d]}
                                """.formatted(java.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Avery Updated"));
        mvc.perform(patch("/api/v1/developers/{id}", developerId)
                        .contentType("application/json").content("{\"bio\":\"Patched profile\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Patched profile"))
                .andExpect(jsonPath("$.email").value("avery@example.test"));
        mvc.perform(patch("/api/v1/developers/{id}", developerId)
                        .contentType("application/json").content("{\"githubUrl\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.githubUrl").doesNotExist());
        mvc.perform(patch("/api/v1/developers/{id}", developerId)
                        .contentType("application/json").content("{\"name\":null}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/developers")
                        .contentType("application/json")
                        .content("""
                                {"name":"Duplicate Dev","email":"avery@example.test","phoneNumber":"+15550000000","bio":"Duplicate"}
                                """))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/v1/developers/{id}", 99999999L)).andExpect(status().isNotFound());

        MvcResult createdProject = mvc.perform(post("/api/v1/projects")
                        .contentType("application/json")
                        .content("""
                                {"projectTitle":"API Project","description":"Project description","ownerId":%d,
                                 "githubUrl":"https://github.com/avery/api","techStackIds":[%d]}
                                """.formatted(developerId, java.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(developerId))
                .andExpect(jsonPath("$.techStack[0]").value("Java"))
                .andReturn();
        long projectId = idFrom(createdProject.getResponse().getContentAsString(), "id");

        mvc.perform(get("/api/v1/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("API Project"));
        mvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(projectId));
        mvc.perform(get("/api/v1/projects/search").param("skill", "JAVA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(projectId));
        mvc.perform(get("/api/v1/projects/search").param("skill", "Kotlin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/v1/projects/developers/{id}", developerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(projectId));

        Developer member = new Developer("Casey Member", "casey@example.test", "+15557654321");
        member.setBio("Project contributor");
        member = developerRepository.save(member);
        long memberId = member.getDeveloperId();
        new TransactionTemplate(transactionManager).executeWithoutResult(transaction -> {
            Project project = projectRepository.getReferenceById(projectId);
            Developer projectMember = developerRepository.getReferenceById(memberId);
            entityManager.persist(new ProjectMember(projectMember, project, ProjectMemberRole.CONTRIBUTOR));
        });
        mvc.perform(get("/api/v1/projects/developers/{id}", memberId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(projectId));

        mvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType("application/json")
                        .content("""
                                {"projectTitle":"Replaced Project","description":"Replaced description","ownerId":%d,
                                 "githubUrl":"https://github.com/avery/replaced","techStackIds":[%d]}
                                """.formatted(developerId, java.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("Replaced Project"));
        mvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType("application/json").content("{\"description\":\"Patched description\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Patched description"))
                .andExpect(jsonPath("$.projectTitle").value("Replaced Project"));
        mvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType("application/json").content("{\"githubUrl\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.githubUrl").doesNotExist());
        mvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType("application/json").content("{\"ownerId\":null}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/projects/{id}", 99999999L)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/projects/developers/{id}", 99999999L)).andExpect(status().isNotFound());
    }

    private long idFrom(String json, String key) {
        Matcher matcher = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*(\\d+)").matcher(json);
        if (!matcher.find()) throw new AssertionError("No numeric '" + key + "' in response: " + json);
        return Long.parseLong(matcher.group(1));
    }
}
