package com.codewalnut.search;

import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductSearchService {

    static final int MAX_QUERY_LENGTH = 80;
    static final int MAX_PAGE = 1000;
    static final int MIN_SIZE = 1;
    static final int MAX_SIZE = 100;

    private final ProductRepository repository;

    public ProductSearchService(ProductRepository repository) {
        this.repository = repository;
    }

    public SearchResponse search(String rawQuery, String rawCategory, int page, int size) {
        if (page < 0 || page > MAX_PAGE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be between 0 and " + MAX_PAGE);
        }
        if (size < MIN_SIZE || size > MAX_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "size must be between " + MIN_SIZE + " and " + MAX_SIZE);
        }

        String normalizedQuery = normalizeQuery(rawQuery);
        Category category = parseCategory(rawCategory);
        String prefixPattern = normalizedQuery.isEmpty() ? null : escapeLikePrefix(normalizedQuery) + "%";

        Page<Product> result = repository.searchActive(category, prefixPattern, PageRequest.of(page, size));
        var items = result.getContent().stream().map(SearchResponse.ProductView::from).toList();
        long total = result.getTotalElements();
        long totalPages = total == 0 ? 0 : result.getTotalPages();

        return new SearchResponse(items, page, size, total, totalPages);
    }

    static String normalizeQuery(String rawQuery) {
        if (rawQuery == null) {
            return "";
        }
        String trimmed = rawQuery.trim();
        if (trimmed.length() > MAX_QUERY_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "q must be at most " + MAX_QUERY_LENGTH + " characters");
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    static Category parseCategory(String rawCategory) {
        try {
            return Category.parseOptional(rawCategory);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    static String escapeLikePrefix(String value) {
        return value
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_");
    }
}
