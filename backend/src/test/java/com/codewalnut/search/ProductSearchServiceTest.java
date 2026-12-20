package com.codewalnut.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ProductSearchServiceTest {

    @Test
    void normalizesQueryWithTrimAndLocaleRoot() {
        assertEquals("", ProductSearchService.normalizeQuery(null));
        assertEquals("", ProductSearchService.normalizeQuery("   "));
        assertEquals("alpha", ProductSearchService.normalizeQuery("  ALPHA  "));
    }

    @Test
    void rejectsQueryOver80CharactersAfterTrim() {
        String exactly80 = "a".repeat(80);
        assertEquals(exactly80, ProductSearchService.normalizeQuery(" " + exactly80 + " "));

        String over80 = "a".repeat(81);
        assertThrows(ResponseStatusException.class, () -> ProductSearchService.normalizeQuery(over80));
    }

    @Test
    void escapesLikeWildcardsLiterally() {
        assertEquals("a\\%b\\_c\\\\d", ProductSearchService.escapeLikePrefix("a%b_c\\d"));
    }
}
