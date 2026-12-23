package com.sewer.complaint;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sewer.complaint.dto.ComplaintRequest;
import com.sewer.complaint.dto.UserRequest;
import com.sewer.complaint.entity.ComplaintStatus;
import com.sewer.complaint.service.ComplaintService;
import com.sewer.complaint.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

// Sends real requests through security, controller, service and database.
// @Transactional undoes each test's data afterwards.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ComplaintFlowTests {

    private static final String VALID =
            "{\"title\":\"Blocked sewer\",\"description\":\"Water on the road\",\"address\":\"MG Road\"}";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserService userService;
    @Autowired
    private ComplaintService complaintService;

    private Long complaintId;

    @BeforeEach
    void setUp() {
        userService.register(new UserRequest("Asha", "asha@test.com", "password1"));
        userService.register(new UserRequest("Ravi", "ravi@test.com", "password2"));
        complaintId = complaintService.create(
                new ComplaintRequest("Overflow", "Manhole overflowing", "Station Road"), "asha@test.com").id();
    }

    private RequestPostProcessor asha() {
        return user("asha@test.com").roles("CITIZEN");
    }

    private RequestPostProcessor ravi() {
        return user("ravi@test.com").roles("CITIZEN");
    }

    private RequestPostProcessor admin() {
        return user("admin@test.com").roles("ADMIN");
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body).with(csrf());
    }

    private MockHttpServletRequestBuilder changeStatus(String status) {
        return json(patch("/api/complaints/" + complaintId + "/status"), "{\"status\":\"" + status + "\"}");
    }

    @Test
    void registrationNeverReturnsPasswordOrAllowsAdminRole() throws Exception {
        mvc.perform(json(post("/api/users/register"),
                        "{\"name\":\"Neha\",\"email\":\"Neha@Test.com\",\"password\":\"password3\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("neha@test.com"))
                .andExpect(jsonPath("$.role").value("CITIZEN"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void duplicateEmailIsRejected() throws Exception {
        mvc.perform(json(post("/api/users/register"),
                        "{\"name\":\"Asha\",\"email\":\"ASHA@test.com\",\"password\":\"password1\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void loginChecksThePassword() throws Exception {
        mvc.perform(post("/api/login").with(csrf()).param("email", "asha@test.com").param("password", "password1"))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/login").with(csrf()).param("email", "asha@test.com").param("password", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminFromSettingsCanLogIn() throws Exception {
        mvc.perform(post("/api/login").with(csrf())
                        .param("email", "admin@test.com").param("password", "admin-password"))
                .andExpect(status().isNoContent());
    }

    @Test
    void visitorsMustLogIn() throws Exception {
        mvc.perform(get("/api/complaints/mine")).andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/api/complaints").with(asha()).contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isForbidden());
    }

    @Test
    void citizenCanSubmitAndSeesOnlyOwnComplaints() throws Exception {
        mvc.perform(json(post("/api/complaints"), VALID).with(ravi()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUBMITTED"));
        mvc.perform(get("/api/complaints/mine").with(ravi()))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Blocked sewer"));
    }

    @Test
    void blankTitleIsRejected() throws Exception {
        mvc.perform(json(post("/api/complaints"), VALID.replace("Blocked sewer", " ")).with(asha()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("title must not be blank"));
    }

    @Test
    void citizenCannotTouchAnotherCitizensComplaint() throws Exception {
        String url = "/api/complaints/" + complaintId;
        mvc.perform(get(url).with(ravi())).andExpect(status().isNotFound());
        mvc.perform(json(put(url), VALID).with(ravi())).andExpect(status().isNotFound());
        mvc.perform(delete(url).with(ravi()).with(csrf())).andExpect(status().isNotFound());
    }

    @Test
    void ownerCanEditAndDeleteBeforeWorkStarts() throws Exception {
        String url = "/api/complaints/" + complaintId;
        mvc.perform(json(put(url), VALID).with(asha()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Blocked sewer"));
        mvc.perform(delete(url).with(asha()).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get(url).with(asha())).andExpect(status().isNotFound());
    }

    @Test
    void ownerCannotEditOrDeleteAfterWorkStarts() throws Exception {
        complaintService.changeStatus(complaintId, ComplaintStatus.IN_PROGRESS);
        String url = "/api/complaints/" + complaintId;
        mvc.perform(json(put(url), VALID).with(asha())).andExpect(status().isConflict());
        mvc.perform(delete(url).with(asha()).with(csrf())).andExpect(status().isConflict());
    }

    @Test
    void onlyAdminCanListAllOrChangeStatus() throws Exception {
        mvc.perform(get("/api/complaints").with(asha())).andExpect(status().isForbidden());
        mvc.perform(changeStatus("IN_PROGRESS").with(asha())).andExpect(status().isForbidden());
        mvc.perform(get("/api/complaints?status=SUBMITTED").with(admin())).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/complaints?status=RESOLVED").with(admin())).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void statusMovesOneStepAtATime() throws Exception {
        mvc.perform(changeStatus("RESOLVED").with(admin())).andExpect(status().isConflict());
        mvc.perform(changeStatus("IN_PROGRESS").with(admin())).andExpect(status().isOk());
        mvc.perform(changeStatus("RESOLVED").with(admin())).andExpect(status().isOk());
        mvc.perform(changeStatus("SUBMITTED").with(admin())).andExpect(status().isConflict());
        mvc.perform(changeStatus("UNKNOWN").with(admin())).andExpect(status().isBadRequest());
    }
}
