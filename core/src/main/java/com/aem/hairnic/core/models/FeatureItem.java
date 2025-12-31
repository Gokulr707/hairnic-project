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
public class FeatureItem {

    @ValueMapValue
    private String icon;

    @ValueMapValue
    private String title;

    @ValueMapValue
    private String link;


    public String getIcon() {
        return icon;
    }

    public String getTitle() {
        return title;
    }
    public String getLink() {
        return link + Constant.DOT_HTML;
    }

}
