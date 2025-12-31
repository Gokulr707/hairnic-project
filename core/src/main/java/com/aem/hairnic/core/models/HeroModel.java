package com.aem.hairnic.core.models;

import com.aem.hairnic.core.utils.Constant;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class HeroModel {

    @ValueMapValue
    private String subtitle;

    @ValueMapValue
    private String title;

    @ValueMapValue
    private String highlightedText;

    @ValueMapValue
    private String description;

    @ValueMapValue
    private String primaryCtaText;

    @ValueMapValue
    private String primaryCtaLink;

    @ValueMapValue
    private String secondaryCtaText;

    @ValueMapValue
    private String secondaryCtaLink;

    @ValueMapValue
    private String image;

    @ValueMapValue
    private String imageAlt;

    public String getSubtitle() {
        return subtitle;
    }

    public String getTitle() {
        return title;
    }

    public String getHighlightedText() {
        return highlightedText;
    }

    public String getDescription() {
        return description;
    }

    public String getPrimaryCtaText() {
        return primaryCtaText;
    }

    public String getPrimaryCtaLink() {
        return primaryCtaLink + Constant.DOT_HTML;
    }

    public String getSecondaryCtaText() {
        return secondaryCtaText;
    }

    public String getSecondaryCtaLink() {
        return secondaryCtaLink + Constant.DOT_HTML;
    }

    public String getImage() {
        return image;
    }

    public String getImageAlt() {
        return imageAlt;
    }
}

