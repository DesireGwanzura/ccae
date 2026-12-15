package org.enviro.ccae;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CcaeFullLifecycleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "EVALUATOR")
    @DisplayName("Run complete candidate assessment lifecycle (Stages 2 through 7)")
    void runFullAssessmentLifecycle() throws Exception {
        // Stage 2: Create Assignment
        String assignmentJson = """
            {
              "title": "Java Clean Code Challenge",
              "description": "Refactor a legacy payment service.",
              "language": "JAVA",
              "targetVersion": "21",
              "rubrics": [
                {
                  "category": "Code Quality",
                  "criterion": "Adheres to standard conventions",
                  "weight": 20.00
                }
              ]
            }
            """;

        MvcResult assignmentResult = mockMvc.perform(post("/api/v1/assignments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(assignmentJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();

        JsonNode assignmentNode = objectMapper.readTree(assignmentResult.getResponse().getContentAsString());
        long assignmentId = assignmentNode.get("id").asLong();

        JsonNode rubricsNode = assignmentNode.has("rubrics") ? assignmentNode.get("rubrics") : assignmentNode.get("rubricItems");
        long rubricItemId = (rubricsNode != null && rubricsNode.isArray() && !rubricsNode.isEmpty())
                ? rubricsNode.get(0).get("id").asLong()
                : 1L;

        // Stage 3: Submit Solution
        String submissionJson = String.format("""
            {
              "assignmentId": %d,
              "candidateEmail": "test.dev@example.com",
              "submissionType": "GITHUB_REPO",
              "sourceLocation": "https://github.com/example/clean-code.git"
            }
            """, assignmentId);

        MvcResult submissionResult = mockMvc.perform(post("/api/v1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submissionJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sourceFingerprint").exists())
                .andReturn();

        long submissionId = objectMapper.readTree(submissionResult.getResponse().getContentAsString()).get("id").asLong();

        // Stage 4: Trigger Execution
        String executionJson = String.format("""
            {
              "submissionId": %d
            }
            """, submissionId);

        MvcResult executionResult = mockMvc.perform(post("/api/v1/executions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(executionJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("QUEUED"))
                .andReturn();

        long executionId = objectMapper.readTree(executionResult.getResponse().getContentAsString()).get("id").asLong();

        // Stage 5: Assessment Evaluation
        String assessmentJson = String.format("""
            {
              "executionJobId": %d,
              "totalTests": 10,
              "passedTests": 10,
              "failedTests": 0,
              "skippedTests": 0,
              "protectedTestsPassed": true,
              "qualityScore": 90.00,
              "rubricScores": [
                {
                  "rubricItemId": %d,
                  "scoreAwarded": 20.00,
                  "notes": "Perfect code style"
                }
              ]
            }
            """, executionId, rubricItemId);

        MvcResult assessmentResult = mockMvc.perform(post("/api/v1/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(assessmentJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.finalScore").value(97.00))
                .andReturn();

        long assessmentId = objectMapper.readTree(assessmentResult.getResponse().getContentAsString()).get("id").asLong();

        // Stage 6: Generate Audit Report
        String reportJson = String.format("""
            {
              "assessmentResultId": %d,
              "candidateEmail": "test.dev@example.com",
              "summaryNotes": "Candidate met clean code standards.",
              "findings": []
            }
            """, assessmentId);

        MvcResult reportResult = mockMvc.perform(post("/api/v1/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reportJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.overallStatus").value("PASSED"))
                .andReturn();

        long reportId = objectMapper.readTree(reportResult.getResponse().getContentAsString()).get("id").asLong();

        // Stage 7: Evaluator Review Sign-off (Authorized via @WithMockUser)
        String reviewJson = String.format("""
            {
              "reportId": %d,
              "reviewerEmail": "lead@enviro365.co.za",
              "decision": "ACCEPTED",
              "comments": "Approved for hire."
            }
            """, reportId);

        mockMvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.decision").value("ACCEPTED"));
    }
}
