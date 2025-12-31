package com.aem.hairnic.core.models;

import java.util.ArrayList;
import java.util.List;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;

import javax.annotation.PostConstruct;

@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class FeaturesModel {

    @ChildResource(name = "cards")
    private List<ContentItem> cards;

    @PostConstruct
    protected void init() {
        // Optional initialization if needed
        if (cards == null) {
            cards = new ArrayList<>();
        }
    }

    public List<ContentItem> getCards() {
        return cards;
    }
}
