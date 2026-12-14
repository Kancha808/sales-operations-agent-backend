
package com.salesagent;

import com.salesagent.service.PlaybookService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PlaybookServiceTest {

    @Autowired
    private PlaybookService playbookService;

    @Test
    void shouldLoadCompletePlaybook() {

        String playbook = playbookService.getFullPlaybook();

        assertNotNull(playbook);
        assertFalse(playbook.isBlank());
    }

    @Test
    void shouldReturnFollowUpSection() {

        String section = playbookService.getSection("02");

        assertNotNull(section);
        assertFalse(section.isBlank());
        assertTrue(
                section.toLowerCase().contains("follow")
        );
    }

    @Test
    void shouldReturnQualifiedOpportunitiesSection() {

        String section = playbookService.getSection("03");

        assertNotNull(section);
        assertFalse(section.isBlank());
    }

    @Test
    void shouldReturnEvidenceAndTrustSection() {

        String section = playbookService.getSection("08");

        assertNotNull(section);
        assertFalse(section.isBlank());
        assertTrue(
                section.toLowerCase().contains("evidence")
        );
    }
}
