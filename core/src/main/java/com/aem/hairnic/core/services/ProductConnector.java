package com.aem.hairnic.core.services;

import com.aem.hairnic.core.models.pojo.ProductItem;
import org.apache.sling.api.resource.LoginException;

import java.util.List;

public interface ProductConnector {
    public List<ProductItem> getProducts(String text) throws LoginException;
}
