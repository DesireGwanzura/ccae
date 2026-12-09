package org.enviro.ccae.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.enviro.ccae.IntegrationTest;
import org.enviro.ccae.repository.AssessmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@Transactional
class AssessmentIntakeResourceIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AssessmentRepository assessmentRepository;

    @MockitoBean
    private JavaMailSender javaMailSender;

    @Test
    @WithMockUser(username = "assessment-test-user")
    void shouldAcceptValidSubmissionAndPersistAssessment() throws Exception {
        ResultActions request = mockMvc
            .perform(
                post("/api/assessments/submissions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "consumerSystem": "integration-test",
                            "externalCandidateReference": "candidate-integration-001",
                            "externalAssignmentReference": "assignment-integration-001",
                            "consumerSubmissionReference": "submission-integration-001",
                            "idempotencyKey": "idempotency-integration-001",
                            "sourceType": "GITHUB",
                            "sourceLocator": "https://github.com/example/assessment-repository",
                            "sourceRevision": "main",
                            "sourceMetadata": "{\\"branch\\":\\"main\\"}"
                        }
                        """
                    )
            );

        MvcResult result = request.andReturn();

        System.out.println("HTTP STATUS: " + result.getResponse().getStatus());
        System.out.println("HTTP BODY: " + result.getResponse().getContentAsString());

        assertThat(result.getResponse().getStatus()).isEqualTo(202);

        request
            .andExpect(jsonPath("$.assessmentId").exists())
            .andExpect(jsonPath("$.status").value("RECEIVED"))
            .andExpect(jsonPath("$.replayed").value(false));

        assertThat(assessmentRepository.findAllByConsumerSystemAndExternalAssignmentReference(
            "integration-test",
            "assignment-integration-001"
        )).hasSize(1);
    }

    @Test
    @WithUnauthenticatedMockUser
    void shouldRejectUnauthenticatedSubmission() throws Exception {
        mockMvc
            .perform(
                post("/api/assessments/submissions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "consumerSystem": "integration-test",
                            "externalCandidateReference": "candidate-unauthenticated",
                            "externalAssignmentReference": "assignment-unauthenticated",
                            "consumerSubmissionReference": "submission-unauthenticated",
                            "idempotencyKey": "idempotency-unauthenticated",
                            "sourceType": "GITHUB",
                            "sourceLocator": "https://github.com/example/repository"
                        }
                        """
                    )
            )
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "assessment-test-user")
    void shouldRejectInvalidSubmissionRequest() throws Exception {
        mockMvc
            .perform(
                post("/api/assessments/submissions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "consumerSystem": "",
                            "externalCandidateReference": "candidate-invalid",
                            "externalAssignmentReference": "assignment-invalid",
                            "consumerSubmissionReference": "submission-invalid",
                            "idempotencyKey": "idempotency-invalid",
                            "sourceType": "GITHUB",
                            "sourceLocator": "https://github.com/example/repository"
                        }
                        """
                    )
            )
            .andExpect(status().isBadRequest());
    }
}
