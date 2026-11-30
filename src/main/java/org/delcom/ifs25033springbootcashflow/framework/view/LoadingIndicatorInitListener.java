package org.delcom.ifs25033springbootcashflow.framework.view;

import com.vaadin.flow.component.page.LoadingIndicatorConfiguration;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/**
 * Konfigurasi indikator loading global untuk tindakan yang memerlukan waktu tunggu.
 */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {

    private static final String CONNECTION_STATUS_ROLE_SCRIPT = """
            const applyConnectionStatusRole = () => {
              const indicator = document.querySelector('vaadin-connection-indicator');
              if (!indicator) return false;
              indicator.setAttribute('role', 'status');
              return true;
            };
            if (!applyConnectionStatusRole()) {
              const observer = new MutationObserver(() => {
                if (applyConnectionStatusRole()) observer.disconnect();
              });
              observer.observe(document.body, { childList: true, subtree: true });
            }
            """;

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent -> {
            LoadingIndicatorConfiguration conf = uiEvent.getUI().getLoadingIndicatorConfiguration();
            conf.setApplyDefaultTheme(true);
            conf.setFirstDelay(150);
            conf.setSecondDelay(600);
            conf.setThirdDelay(1500);
            uiEvent.getUI().getPage().executeJs(CONNECTION_STATUS_ROLE_SCRIPT);
        });
    }
}
