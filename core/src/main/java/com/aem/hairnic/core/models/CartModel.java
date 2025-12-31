package com.aem.hairnic.core.models;

import com.aem.hairnic.core.models.pojo.ProductItem;
import com.aem.hairnic.core.services.ProductConnector;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import java.util.List;

@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class CartModel {

    @ValueMapValue
    private String text;

    private List<ProductItem> products;

    @OSGiService
    private ProductConnector productConnector;

    public String getText() {
        return text;
    }

    public List<ProductItem> getProducts() throws LoginException {
        return productConnector.getProducts(getText());
    }
}