package com.recallx.ui.screens;

import com.recallx.dao.AdminDAO;
import com.recallx.model.Admin;
import com.recallx.model.AppInfo;
import com.recallx.util.AlertUtil;
import com.recallx.util.SessionManager;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AdminAppInfoView extends VBox {
    private final AdminDAO dao = new AdminDAO();
    private final Admin admin = (Admin) SessionManager.getCurrentUser();
    private final ListView<AppInfo> infoList = new ListView<>();
    private final TextField titleField = new TextField();
    private final TextArea contentArea = new TextArea();

    public AdminAppInfoView() {
        setSpacing(16);
        Label title = new Label("Application Information");
        title.getStyleClass().add("page-title");

        infoList.setPrefWidth(260);
        infoList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(AppInfo item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getTitle() + " (" + item.getInfoType() + ")");
            }
        });

        VBox editor = new VBox(12);
        editor.getStyleClass().add("card");
        HBox.setHgrow(editor, Priority.ALWAYS);
        contentArea.setPrefRowCount(8);

        Button saveBtn = new Button("Save changes");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> {
            AppInfo sel = infoList.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            try {
                dao.updateAppInfo(sel.getInfoId(), admin.getUserId(), titleField.getText(), contentArea.getText());
                AlertUtil.info("Saved", "Application information updated.");
                load();
            } catch (Exception ex) {
                AlertUtil.error("Error", ex.getMessage());
            }
        });

        infoList.getSelectionModel().selectedItemProperty().addListener((obs, oldV, item) -> {
            if (item != null) {
                titleField.setText(item.getTitle());
                contentArea.setText(item.getContent());
            }
        });

        editor.getChildren().addAll(new Label("Title"), titleField, new Label("Content"), contentArea, saveBtn);
        getChildren().addAll(title, new HBox(16, infoList, editor));
        load();
    }

    private void load() {
        try {
            infoList.getItems().setAll(dao.getAllAppInfo());
            if (!infoList.getItems().isEmpty()) infoList.getSelectionModel().selectFirst();
        } catch (Exception ex) {
            AlertUtil.error("Error", ex.getMessage());
        }
    }
}
