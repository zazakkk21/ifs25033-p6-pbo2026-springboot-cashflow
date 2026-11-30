package org.delcom.ifs25033springbootcashflow.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25033springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25033springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25033springbootcashflow.domain.entity.User;
import org.delcom.ifs25033springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25033springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25033springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25033springbootcashflow.usecase.UserUseCase;

@Route(value = "user-transactions", layout = MainLayout.class)
@PageTitle("Transaksi Pengguna")
public class UserTransactionsView extends VerticalLayout
        implements HasUrlParameter<Integer>, BeforeEnterObserver {
    private final UserUseCase userUseCase;
    private final FinanceUseCase financeUseCase;
    private final FinancePresenter presenter;
    private final Grid<Transaction> grid = new Grid<>(Transaction.class, false);
    private final H1 title = new H1("Transaksi Pengguna");

    public UserTransactionsView(
            UserUseCase userUseCase,
            FinanceUseCase financeUseCase,
            FinancePresenter presenter
    ) {
        this.userUseCase = userUseCase;
        this.financeUseCase = financeUseCase;
        this.presenter = presenter;
        setSizeFull();
        setPadding(true);
        getStyle().set("background", "#F3F4F6");

        title.getStyle().set("margin", "0");
        grid.addColumn(Transaction::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(transaction -> presenter.formatType(transaction.getType()))
                .setHeader("Tipe").setAutoWidth(true);
        grid.addColumn(Transaction::getDescription).setHeader("Deskripsi").setFlexGrow(1);
        grid.addColumn(transaction -> presenter.formatAmount(transaction.getAmount()))
                .setHeader("Nominal").setAutoWidth(true);
        grid.addColumn(presenter::formatDate).setHeader("Tanggal").setAutoWidth(true);
        grid.addComponentColumn(transaction -> transaction.getProofPath() == null
                        ? new Span("-")
                        : ImagePreviewDialog.clickableThumbnail("/uploads/" + transaction.getProofPath(),
                                "Bukti transaksi", "48px"))
                .setHeader("Bukti").setAutoWidth(true);
        grid.setSizeFull();
        GridStyles.apply(grid);
        Div card = PageCard.wrap(title, new Paragraph("Mode hanya-baca untuk admin."), grid);
        add(card);
        expand(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User current = AuthSession.currentUser().orElse(null);
        if (current == null || !current.isAdmin()) {
            event.forwardTo(FinanceView.class);
        }
    }

    @Override
    public void setParameter(com.vaadin.flow.router.BeforeEvent event, Integer userId) {
        User current = AuthSession.currentUser().orElse(null);
        if (current == null || !current.isAdmin()) {
            return;
        }
        try {
            User owner = userUseCase.getUser(userId);
            title.setText("Transaksi " + owner.getFullName() + " (@" + owner.getUsername() + ")");
            grid.setItems(financeUseCase.getTransactionsByUser(userId));
        } catch (EntityNotFoundException ex) {
            event.forwardTo(UsersView.class);
        }
    }
}
