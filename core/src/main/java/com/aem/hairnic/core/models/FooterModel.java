package com.aem.hairnic.core.models;

import java.util.ArrayList;
import java.util.List;

import com.aem.hairnic.core.services.LocalizationService;
import com.day.cq.wcm.api.Page;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.*;

import javax.annotation.PostConstruct;

@Model(
        adaptables = {Resource.class, SlingHttpServletRequest.class},
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class FooterModel {

    @ScriptVariable
    private Page currentPage;

    @SlingObject
    private Resource resource;

    @OSGiService
    private LocalizationService localizationService;

    @ValueMapValue
    private String siteTitle;

    @ValueMapValue
    private String contactTitle;

    @ValueMapValue
    private String productTitle;

    @ValueMapValue
    private String siteLink;

    @ValueMapValue
    private String externalLinkTitle;

    @ValueMapValue
    private String siteDescription;

    @ValueMapValue
    private String designerName;

    @ValueMapValue
    private String designerLink;

    @ChildResource(name = "contacts")
    private List<ContentItem> contacts;

    @ChildResource(name = "products")
    private List<ContentItem> products;

    @ChildResource(name = "popularLinks")
    private List<ContentItem> popularLinks;

    @ChildResource(name = "socialLinks")
    private List<ContentItem> socialLinks;

    @ChildResource(name = "footerMenu")
    private List<ContentItem> footerMenu;

    @PostConstruct
    protected void init() {
        // Optional initialization if needed
        if (contacts == null) {
            contacts = new ArrayList<>();
        }

        if (products == null) {
            products = new ArrayList<>();
        }

        if (popularLinks == null) {
            popularLinks = new ArrayList<>();
        }
        if (socialLinks == null) {
            socialLinks = new ArrayList<>();
        }
        if (footerMenu == null) {
            footerMenu = new ArrayList<>();
        }
    }

    public String getExternalLinkTitle() {
        return externalLinkTitle;
    }

    public String getSiteTitle() {
        return siteTitle;
    }

    public String getProductTitle() {
        return productTitle;
    }

    public String getContactTitle() {
        return contactTitle;
    }

    public String getSiteLink() {
        return localizationService.getLocalizedPath(siteLink, currentPage);
    }

    public String getSiteDescription() {
        return siteDescription;
    }

    public String getDesignerName() {
        return designerName;
    }

    public String getDesignerLink() {
        return designerLink;
    }

    public List<ContentItem> getContacts() {
        return contacts;
    }

    public List<ContentItem> getProducts() {
        if (products != null) {
            for (ContentItem item : products) {
                item.setCurrentPage(currentPage); // pass it explicitly
            }
        }
        return products;
    }

    public List<ContentItem> getPopularLinks() {
        if (popularLinks != null) {
            for (ContentItem item : popularLinks) {
                item.setCurrentPage(currentPage); // pass it explicitly
            }
        }
        return popularLinks;
    }

    public List<ContentItem> getSocialLinks() {
        return socialLinks;
    }

    public List<ContentItem> getFooterMenu() {
        if (footerMenu != null) {
            for (ContentItem item : footerMenu) {
                item.setCurrentPage(currentPage); // pass it explicitly
            }
        }
        return footerMenu;
    }
}
