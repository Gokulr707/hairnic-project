package com.aem.hairnic.core.models;

import com.aem.hairnic.core.utils.Constant;
import com.aem.hairnic.core.services.LocalizationService;
import com.day.cq.wcm.api.Page;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ScriptVariable;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Model(
        adaptables = {Resource.class, SlingHttpServletRequest.class},
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ContentItem {

    /* ---------- Common Fields ---------- */

    private Page currentPage;

    @SlingObject
    private Resource resource;

    @ScriptVariable
    private ResourceResolver resolver;

    @ValueMapValue
    private String title;

    @ValueMapValue
    private Integer id;

    @ValueMapValue
    private String text;

    @ValueMapValue
    private String link;

    @ValueMapValue
    private String pageLink;

    @ValueMapValue
    private String image;

    /* ---------- Feature ---------- */

    @ValueMapValue
    private String icon;

    /* ---------- Blog ---------- */

    @ValueMapValue
    private String description;

    @ValueMapValue
    private Integer views;

    @ValueMapValue
    private Integer comments;

    /* ---------- Product ---------- */

    @ValueMapValue
    private String price;

    @ValueMapValue
    private Integer rating;

    @ValueMapValue
    private Integer reviewCount;

    @ValueMapValue
    private String highlight;

    @ValueMapValue
    private String heading;

    @OSGiService
    private LocalizationService localizationService;

    private boolean inCart;


    /* ---------- Getters ---------- */

    public String getText() {
        return text;
    }

    public String getTitle() {
        return title;
    }

    public String getLink() {
        return link + Constant.DOT_HTML;
    }

    public String getImage() {
        return image;
    }

    public String getIcon() {
        return icon;
    }

    public String getDescription() {
        return description;
    }

    public Integer getId() {
        return id;
    }

    public Integer getViews() {
        return views != null ? views : 0;
    }

    public Integer getComments() {
        return comments != null ? comments : 0;
    }

    public String getPrice() {
        return price;
    }

    public String getHighlight() {
        return highlight;
    }

    public String getHeading() {
        return heading;
    }

    public Integer getRating() {
        return rating != null ? rating : 0;
    }

    public List<Integer> getStars() {
        return IntStream.range(0, getRating())
                .boxed()
                .collect(Collectors.toList());
    }

    public Integer getReviewCount() {
        return reviewCount != null ? reviewCount : 0;
    }

    public String getPageLink() {
         return localizationService.getLocalizedPath(pageLink, currentPage);
    }

    public void setCurrentPage(Page currentPage) {
        this.currentPage = currentPage;
    }

    public boolean isInCart() {
        return inCart;
    }
}
