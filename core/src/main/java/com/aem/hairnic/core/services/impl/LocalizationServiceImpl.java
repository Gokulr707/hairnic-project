package com.aem.hairnic.core.services.impl;

import com.aem.hairnic.core.services.LocalizationService;
import com.day.cq.wcm.api.LanguageManager;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(service = LocalizationService.class)
public class LocalizationServiceImpl implements LocalizationService {

    @Reference
    private LanguageManager languageManager;

    @Override
    public String getLocalizedPath(String blueprintPath, Page currentPage) {

        if (blueprintPath == null || currentPage == null) {
            return null;
        }

        ResourceResolver resolver = currentPage.getContentResource().getResourceResolver();
        PageManager pageManager = resolver.adaptTo(PageManager.class);

        if (pageManager == null) {
            return blueprintPath + ".html";
        }

        Page targetPage = pageManager.getPage(blueprintPath);
        if (targetPage == null) {
            return blueprintPath + ".html";
        }

        Page currentLangRoot =
                languageManager.getLanguageRoot(currentPage.getContentResource());

        Page targetLangRoot =
                languageManager.getLanguageRoot(targetPage.getContentResource());

        if (currentLangRoot == null || targetLangRoot == null) {
            return blueprintPath + ".html";
        }

        String relativePath = targetPage.getPath()
                .substring(targetLangRoot.getPath().length());

        Page localizedPage = pageManager.getPage(
                currentLangRoot.getPath() + relativePath
        );

        return localizedPage != null
                ? localizedPage.getPath() + ".html"
                : blueprintPath + ".html";
    }
}
