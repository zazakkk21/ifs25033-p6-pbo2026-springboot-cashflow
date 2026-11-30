package org.delcom.ifs25033springbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;
import org.delcom.ifs25033springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25033springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25033springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25033springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25033springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25033springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25033springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25033springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25033springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25033springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25033springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25033springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25033springbootcashflow.usecase.FinanceUseCase;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Cashflow")
public class FinanceView extends VerticalLayout {
    private final FinanceUseCase financeUseCase;
    private final FinanceAiUseCase financeAiUseCase;
    private final FinancePresenter presenter;
    private final FileStorage fileStorage;
    private final int userId;
    private final TextField search = new TextField("Cari transaksi");
    private final Select<TransactionTypeFilter> typeFilter = new Select<>();
    private final Select<SortOption> sortOption = new Select<>();
    private final Span balance = new Span();
    private final Grid<Transaction> transactionGrid = new Grid<>(Transaction.class, false);
    private final Grid<AiGeneratedTransaction> aiGrid = new Grid<>(AiGeneratedTransaction.class, false);
    private final List<AiGeneratedTransaction> generatedTransactions = new ArrayList<>();

    public FinanceView(
            FinanceUseCase financeUseCase,
            FinanceAiUseCase financeAiUseCase,
            FinancePresenter presenter,
            FileStorage fileStorage
    ) {
        this.financeUseCase = financeUseCase;
        this.financeAiUseCase = financeAiUseCase;
        this.presenter = presenter;
        this.fileStorage = fileStorage;
        userId = AuthSession.currentUser().orElseThrow().getId();

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background", "#F3F4F6");

        H1 title = new H1("Cashflow");
        title.getStyle().set("margin", "0");
        Paragraph subtitle = new Paragraph("Catat dan pantau pemasukan serta pengeluaran pribadi.");
        subtitle.getStyle().set("margin", "0").set("color", "#4B5563");

        H2 balanceTitle = new H2("Saldo");
        balanceTitle.getStyle().set("margin", "0").set("font-size", "1rem").set("color", "#4B5563");
        balance.getStyle().set("font-size", "1.8rem").set("font-weight", "700").set("color", "#166534");
        Div balanceCard = new Div(balanceTitle, balance);
        balanceCard.getStyle()
                .set("background", "#ECFDF5")
                .set("border", "1px solid #A7F3D0")
                .set("border-radius", "12px")
                .set("padding", "1rem 1.25rem");

        TextField description = new TextField("Deskripsi");
        description.setPlaceholder("Contoh: Gaji bulanan");
        description.setWidthFull();
        NumberField amount = new NumberField("Nominal (Rp)");
        amount.setMin(1);
        amount.setStep(1);
        amount.setStepButtonsVisible(true);
        amount.setWidth("220px");
        Select<TransactionType> transactionType = new Select<>();
        transactionType.setLabel("Tipe");
        transactionType.setItems(TransactionType.values());
        transactionType.setItemLabelGenerator(TransactionType::label);
        transactionType.setValue(TransactionType.EXPENSE);
        transactionType.setWidth("190px");

        AtomicReference<String> proofName = new AtomicReference<>();
        AtomicReference<byte[]> proofData = new AtomicReference<>();
        Upload proofUpload = new Upload(UploadHandler.inMemory((metadata, data) -> {
            proofName.set(metadata.fileName());
            proofData.set(data);
        }));
        proofUpload.setAcceptedMimeTypes("image/png", "image/jpeg", "image/webp");
        proofUpload.setAcceptedFileExtensions(".png", ".jpg", ".jpeg", ".webp");
        proofUpload.setMaxFiles(1);
        proofUpload.setDropLabel(new Span("Pilih bukti transaksi (opsional)"));

        Button addTransaction = new Button("Tambah transaksi");
        addTransaction.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addTransaction.addClickListener(event -> {
            try {
                Double numericAmount = amount.getValue();
                if (numericAmount == null || !Double.isFinite(numericAmount)
                        || numericAmount != Math.rint(numericAmount)
                        || numericAmount > Long.MAX_VALUE) {
                    throw new ValidationException("Nominal harus berupa bilangan bulat positif");
                }
                String path = null;
                if (proofName.get() != null && proofData.get() != null) {
                    path = fileStorage.store("transactions", proofName.get(),
                            new ByteArrayInputStream(proofData.get()));
                }
                financeUseCase.addTransaction(userId, description.getValue(), numericAmount.longValue(),
                        transactionType.getValue(), path);
                description.clear();
                amount.clear();
                proofName.set(null);
                proofData.set(null);
                proofUpload.clearFileList();
                refreshTransactions();
                showSuccess("Transaksi berhasil disimpan");
            } catch (ValidationException | IOException ex) {
                showError(ex.getMessage());
            }
        });

        HorizontalLayout transactionForm = new HorizontalLayout(description, amount, transactionType);
        transactionForm.setWidthFull();
        transactionForm.setAlignItems(Alignment.END);
        transactionForm.expand(description);

        search.setPlaceholder("Cari berdasarkan deskripsi");
        search.setClearButtonVisible(true);
        search.setWidthFull();
        typeFilter.setLabel("Filter tipe");
        typeFilter.setItems(TransactionTypeFilter.values());
        typeFilter.setItemLabelGenerator(TransactionTypeFilter::label);
        typeFilter.setValue(TransactionTypeFilter.ALL);
        sortOption.setLabel("Urutkan");
        sortOption.setItems(SortOption.values());
        sortOption.setItemLabelGenerator(SortOption::label);
        sortOption.setValue(SortOption.NEWEST_FIRST);
        search.addValueChangeListener(event -> refreshTransactions());
        typeFilter.addValueChangeListener(event -> refreshTransactions());
        sortOption.addValueChangeListener(event -> refreshTransactions());

        transactionGrid.addColumn(transaction -> presenter.formatType(transaction.getType()))
                .setHeader("Tipe").setAutoWidth(true);
        transactionGrid.addColumn(Transaction::getDescription).setHeader("Deskripsi").setFlexGrow(1);
        transactionGrid.addColumn(transaction -> presenter.formatAmount(transaction.getAmount()))
                .setHeader("Nominal").setAutoWidth(true);
        transactionGrid.addColumn(presenter::formatDate).setHeader("Tanggal").setAutoWidth(true);
        transactionGrid.addComponentColumn(transaction -> transaction.getProofPath() == null
                        ? new Span("-")
                        : ImagePreviewDialog.clickableThumbnail("/uploads/" + transaction.getProofPath(),
                                "Bukti transaksi", "48px"))
                .setHeader("Bukti").setAutoWidth(true);
        transactionGrid.addComponentColumn(transaction -> {
            Button delete = new Button("Hapus", event -> deleteTransaction(transaction));
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            return delete;
        }).setHeader("Tindakan").setAutoWidth(true);
        transactionGrid.setHeight("340px");
        GridStyles.apply(transactionGrid);

        TextArea prompt = new TextArea("Prompt keuangan untuk AI");
        prompt.setPlaceholder("Contoh: Saya membeli makan siang Rp35.000 dan menerima gaji Rp5.000.000");
        prompt.setWidthFull();
        Button generate = new Button("Generate rekomendasi");
        Button saveGenerated = new Button("Simpan hasil AI");
        saveGenerated.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveGenerated.setEnabled(false);
        generate.addClickListener(event -> {
            try {
                generatedTransactions.clear();
                generatedTransactions.addAll(financeAiUseCase.generateTransactions(prompt.getValue()));
                refreshAiGrid();
                saveGenerated.setEnabled(!generatedTransactions.isEmpty());
            } catch (DomainException ex) {
                showError(ex.getMessage());
            }
        });
        saveGenerated.addClickListener(event -> {
            try {
                financeAiUseCase.saveGeneratedTransactions(userId, generatedTransactions);
                generatedTransactions.clear();
                refreshAiGrid();
                saveGenerated.setEnabled(false);
                refreshTransactions();
                showSuccess("Transaksi hasil AI berhasil disimpan");
            } catch (ValidationException ex) {
                showError(ex.getMessage());
            }
        });
        aiGrid.addColumn(AiGeneratedTransaction::description).setHeader("Deskripsi").setFlexGrow(1);
        aiGrid.addColumn(item -> presenter.formatAmount(item.amount())).setHeader("Nominal").setAutoWidth(true);
        aiGrid.addColumn(item -> presenter.formatType(item.type())).setHeader("Tipe").setAutoWidth(true);
        aiGrid.setVisible(false);
        aiGrid.setHeight("180px");
        GridStyles.apply(aiGrid);

        Div card = PageCard.wrap(false,
                title,
                subtitle,
                balanceCard,
                new Span("Tambah pemasukan atau pengeluaran"),
                transactionForm,
                proofUpload,
                addTransaction,
                new Span("Riwayat transaksi"),
                new HorizontalLayout(search, typeFilter, sortOption),
                transactionGrid,
                new Span("Asisten AI"),
                prompt,
                new HorizontalLayout(generate, saveGenerated),
                aiGrid);
        card.setHeightFull();
        card.getStyle().set("overflow-y", "auto");
        add(card);
        refreshTransactions();
    }

    private void refreshTransactions() {
        transactionGrid.setItems(financeUseCase.listTransactions(
                userId, search.getValue(), typeFilter.getValue(), sortOption.getValue()));
        balance.setText(presenter.formatAmount(financeUseCase.getBalance(userId)));
    }

    private void refreshAiGrid() {
        aiGrid.setItems(generatedTransactions);
        aiGrid.setVisible(!generatedTransactions.isEmpty());
    }

    private void deleteTransaction(Transaction transaction) {
        try {
            financeUseCase.removeTransactionForUser(userId, transaction.getId());
            refreshTransactions();
            showSuccess("Transaksi berhasil dihapus");
        } catch (EntityNotFoundException | ValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void showSuccess(String message) {
        Notification notification = Notification.show(message, 3000, Notification.Position.BOTTOM_START);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showError(String message) {
        Notification notification = Notification.show(message, 4000, Notification.Position.BOTTOM_START);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
