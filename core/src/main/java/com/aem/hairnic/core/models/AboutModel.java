package com.aem.hairnic.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import java.util.*;

@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class AboutModel {

    List<String> cardAL = new ArrayList<>();
    String[] cardA = new String[]{};
    Set<String> cardHS = new HashSet<>();
    Map<String,String> cardHM = new HashMap<String,String>();

    @ValueMapValue
    private String image;

    @ValueMapValue
    private String heading;

    @ValueMapValue
    private String highlight;

    @ValueMapValue
    private String description;

    @ValueMapValue
    private String ctaText;

    @ValueMapValue
    private String ctaLink;

    public String getImage() {
        return image;
    }

    public String getHeading() {
        return heading;
    }

    public String getHighlight() {
        return highlight;
    }

    public String getDescription() {
        return description;
    }

    public String getCtaText() {
        return ctaText;
    }

    public String getCtaLink() {
        return ctaLink;
    }
}
