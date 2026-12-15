// Change this in src/main/resources/static/js/ccaeApi.js:
const API_BASE_URL = '/api/v1';


export const ccaeApi = {
    // Stage 2: Create Assignment
    async createAssignment(data) {
        const res = await fetch(`${API_BASE_URL}/assignments`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        if (!res.ok) throw new Error(`Assignment creation failed: ${res.statusText}`);
        return res.json();
    },

    // Stage 3: Submit Solution
    async submitSolution(data) {
        const res = await fetch(`${API_BASE_URL}/submissions`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        if (!res.ok) throw new Error(`Submission failed: ${res.statusText}`);
        return res.json();
    },

    // Stage 4: Trigger Execution Job
    async triggerExecution(submissionId) {
        const res = await fetch(`${API_BASE_URL}/executions`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ submissionId })
        });
        if (!res.ok) throw new Error(`Execution trigger failed: ${res.statusText}`);
        return res.json();
    },

    // Stage 5: Evaluate Execution Results
    async evaluateSubmission(data) {
        const res = await fetch(`${API_BASE_URL}/assessments`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        if (!res.ok) throw new Error(`Assessment failed: ${res.statusText}`);
        return res.json();
    },

    // Stage 6: Generate Audit Report
    async generateReport(data) {
        const res = await fetch(`${API_BASE_URL}/reports`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        if (!res.ok) throw new Error(`Report generation failed: ${res.statusText}`);
        return res.json();
    },

    // Stage 7: Submit Review Sign-off
    async submitReview(data) {
        const res = await fetch(`${API_BASE_URL}/reviews`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        if (!res.ok) throw new Error(`Review submission failed: ${res.statusText}`);
        return res.json();
    }
};
