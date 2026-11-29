package tn.services.client;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import tn.services.client.service.ContentModerationService;

class ContentModerationServiceTest {
    @Test
    void matchesConfiguredTermsCaseInsensitivelyAndWithoutFrenchDiacritics() {
        ContentModerationService moderation = new ContentModerationService("badword,café");

        assertThat(moderation.matchingTerm("This contains BADWORD.")).isEqualTo("badword");
        assertThat(moderation.matchingTerm("Un café est mentionné.")).isEqualTo("cafe");
        assertThat(moderation.matchingTerm("A normal, respectful comment.")).isNull();
    }
}
