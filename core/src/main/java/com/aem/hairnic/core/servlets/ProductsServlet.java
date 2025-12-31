package com.aem.hairnic.core.servlets;

import com.aem.hairnic.core.models.pojo.ProductItem;
import com.google.gson.Gson;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.osgi.service.component.annotations.Component;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;

import javax.servlet.Servlet;
import java.io.*;

@Component(
        service = { Servlet.class },
        property = {
                "sling.servlet.paths=/bin/hairnic/productlist",
                "sling.servlet.methods=GET"
        }
)
public class ProductsServlet extends SlingAllMethodsServlet {

    private static final String PRODUCT_JSON_PATH = "C:/project/products.json";

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        Gson gson = new Gson();
        try  (Reader reader = new FileReader(PRODUCT_JSON_PATH)){
            ProductItem[] products = gson.fromJson(reader,ProductItem[].class);

            response.setContentType("application/json");
            response.getWriter().write(gson.toJson(products));
        }catch (Exception e) {
            e.printStackTrace();
        }
    }
}