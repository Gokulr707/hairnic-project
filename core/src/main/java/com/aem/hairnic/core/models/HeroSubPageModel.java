package com.aem.hairnic.core.models;

import com.day.cq.wcm.api.Page;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Model(
        adaptables = {Resource.class, SlingHttpServletRequest.class},
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class HeroSubPageModel {

    @Inject
    private Page currentPage;

    private String title;

    @PostConstruct
    public void init() {
        if (currentPage != null) {
            this.title = currentPage.getTitle();
        }
    }

    public String getTitle() {
        return title;
    }

    public List<Page> getSubPages() {
        List<Page> pages = new ArrayList<>();
        if(currentPage!=null) {

            Page page = currentPage.getParent();
            while (page != null) {
                pages.add(page);
                page = page.getParent(); // climb up the hierarchy
            }

            // At this point list is [child3, child2, child1, home]
            Collections.reverse(pages); // reverse to get [home, child1, child2, child3]

        }
        return pages;
    }
}
