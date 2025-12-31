package com.aem.hairnic.core.services;

import com.day.cq.wcm.api.Page;

public interface LocalizationService {

    /**
     * Resolves a blueprint path to the current page language.
     */
    String getLocalizedPath(String blueprintPath, Page currentPage);
}
