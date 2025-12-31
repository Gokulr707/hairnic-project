package com.aem.hairnic.core.models.pojo;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;

@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ProductItem {

    private Integer id;

    private String sku_id;

    private String name;

    private Double price;

    private Integer quantity;

    private boolean status;

    private String link;

    private String image;

    public Integer getId() {
        return id;
    }

    public String getSku_id() {
        return sku_id;
    }


    public String getName() {
        return name;
    }

    public Double getPrice() {
        return price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public boolean isStatus() {
        return status;
    }

    public String getLink() {
        return link;
    }

    public String getImage() {
        return image;
    }
}
