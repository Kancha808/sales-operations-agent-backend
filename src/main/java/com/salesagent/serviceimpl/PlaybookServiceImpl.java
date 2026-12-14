
package com.salesagent.serviceimpl;

import com.salesagent.service.PlaybookService;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PlaybookServiceImpl implements PlaybookService {

    private static final Pattern SECTION_HEADER =
            Pattern.compile(
                    "(?im)^\\s*(?:#{1,6}\\s*)?(?:section\\s*)?"
                            + "(\\d{1,2})(?:[.)\\s:-]+)(.*?)\\s*$"
            );

    private String loadPlaybook() {

        try (InputStream inputStream = getClass()
                .getClassLoader()
                .getResourceAsStream("sales_playbook.txt")) {

            if (inputStream == null) {
                throw new IllegalStateException(
                        "sales_playbook.txt not found in resources folder");
            }

            String content = new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );

            if (content.isBlank()) {
                throw new IllegalStateException(
                        "sales_playbook.txt is empty");
            }

            return content;

        } catch (IOException exception) {
            throw new RuntimeException(
                    "Error reading sales playbook", exception);
        }
    }

    @Override
    public String getFullPlaybook() {
        return loadPlaybook();
    }

    @Override
    public String getSection(String sectionNumber) {

        String playbook = loadPlaybook();

        int requestedSection;

        try {
            requestedSection = Integer.parseInt(
                    sectionNumber.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid section number: " + sectionNumber);
        }

        Matcher matcher = SECTION_HEADER.matcher(playbook);

        int start = -1;
        int end = playbook.length();

        while (matcher.find()) {

            int currentSection =
                    Integer.parseInt(matcher.group(1));

            if (currentSection == requestedSection) {

                start = matcher.start();

                if (matcher.find()) {
                    end = matcher.start();
                }

                break;
            }
        }

        if (start == -1) {
            throw new IllegalArgumentException(
                    "Playbook section not found: " + sectionNumber
                            + ". Check section headings in sales_playbook.txt");
        }

        return playbook.substring(start, end).trim();
    }
}
