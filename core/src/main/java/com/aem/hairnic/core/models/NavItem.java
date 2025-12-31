package com.aem.hairnic.core.models;

import com.day.cq.wcm.api.Page;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class NavItem {

    private final Page page;
    private final Page currentPage;

    public NavItem(Page page, Page currentPage) {
        this.page = page;
        this.currentPage = currentPage;
    }

    public String getTitle() {
        return page.getTitle();
    }

    public String getPath() {
        return page.getPath() + ".html";
    }

    public boolean isActive() {
        return currentPage != null &&
                (currentPage.getPath().equals(page.getPath())
                        || currentPage.getPath().startsWith(page.getPath() + "/"));
    }

    public boolean hasChildren() {
        Iterator<Page> children = page.listChildren();
        while (children.hasNext()) {
            if (!children.next().isHideInNav()) {
                return true;
            }
        }
        return false;
    }

    public List<Page> getChildren() {
        List<Page> list = new ArrayList<>();
        Iterator<Page> children = page.listChildren();
        while (children.hasNext()) {
            Page child = children.next();
            if (!child.isHideInNav()) {
                list.add(child);
            }
        }
        return list;
    }
}
