package com.aem.hairnic.core.models;

import java.util.ArrayList;
import java.util.List;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ProductGridModel {

    @ValueMapValue
    private String sectionTitle;

    @ValueMapValue
    private String sectionHighlight;

    @ValueMapValue
    private String sectionDescription;

  @ChildResource(name = "products")
    private List<ContentItem> products;


    public String getSectionTitle() {
        return sectionTitle;
    }

    public String getSectionHighlight() {
        return sectionHighlight;
    }

    public String getSectionDescription() {
        return sectionDescription;
    }

 public List<ContentItem> getProducts() {
        return products != null ? products : new ArrayList<>();
    }

}
