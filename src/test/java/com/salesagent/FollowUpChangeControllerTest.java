
package com.salesagent;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FollowUpChangeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateFollowUpProposal() throws Exception {

        mockMvc.perform(post("/api/follow-ups/proposals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "recordId": "D-1002",
                                    "proposedDate": "2027-01-15"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recordId").value("D-1002"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldRejectInvalidRecordId() throws Exception {

        mockMvc.perform(post("/api/follow-ups/proposals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "recordId": "D-9999",
                                    "proposedDate": "2027-01-15"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectMissingRecordId() throws Exception {

        mockMvc.perform(post("/api/follow-ups/proposals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "proposedDate": "2027-01-15"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectMissingProposedDate() throws Exception {

        mockMvc.perform(post("/api/follow-ups/proposals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "recordId": "D-1002"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
