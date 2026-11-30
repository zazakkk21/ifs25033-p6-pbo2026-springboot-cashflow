package org.delcom.ifs25033springbootcashflow.framework.view;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;

abstract class MainContentView extends VerticalLayout {

    protected MainContentView() {
        getElement().setAttribute("role", "main");
    }
}
