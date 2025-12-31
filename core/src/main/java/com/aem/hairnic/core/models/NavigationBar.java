package com.aem.hairnic.core.models;

import com.aem.hairnic.core.utils.Constant;
import com.day.cq.wcm.api.LanguageManager;
import com.day.cq.wcm.api.Page;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ScriptVariable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Model(adaptables = SlingHttpServletRequest.class)
public class NavigationBar {

    @OSGiService
    private LanguageManager languageManager;

    @ScriptVariable
    private Page currentPage;

    @ScriptVariable
    private SlingHttpServletRequest request;

    public List<NavItem> getMenuItems() {

        List<NavItem> items = new ArrayList<>();
        Page rootPage = languageManager.getLanguageRoot(currentPage.getContentResource());

        if (rootPage == null) {
            return items;
        }

        Iterator<Page> pages = rootPage.listChildren();

        while (pages.hasNext()) {
            Page page = pages.next();

            if (page.isHideInNav()) {
                continue;
            }

            items.add(new NavItem(page, currentPage));
        }

        return items;
    }

    public int getCartCount() {
        int count = 0;
        ResourceResolver resolver = request.getResourceResolver();
        Resource cartRes = resolver.getResource(Constant.CART_PATH);

        if (cartRes != null) {
            for (Resource child : cartRes.getChildren()) {
                count++;
            }
        }
        return count;
    }


}
