package com.example.appone;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.*;
import javafx.stage.Stage;

/**
 * ShopRobot Login Screen.
 *
 * <p>Displays a clean, centered login form with a
 * "Log in / Create account" tab toggle at the top.</p>
 */
public class LoginApp extends Application {

    private static final String PRIMARY    = "#3355FF";
    private static final String TEXT_DARK  = "#0d1b3e";
    private static final String TEXT_MUTED = "#6b7a99";
    private static final String INPUT_BG   = "#f0f2f7";
    private static final String TAB_BG     = "#eceef4";
    private static final String WHITE      = "#ffffff";

    // current tab: true = Login, false = Create Account
    private boolean isLoginTab = true;

    @Override
    public void start(Stage stage) {
        stage.setTitle("ShopRobot – Login");
        stage.setResizable(false);

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: " + WHITE + ";");
        root.setPrefSize(560, 680);

        VBox card = buildCard();
        card.setMaxWidth(460);
        card.setPadding(new Insets(50, 50, 50, 50));
        root.getChildren().add(card);

        stage.setScene(new Scene(root, 560, 680));
        stage.show();
    }

    private VBox buildCard() {
        VBox card = new VBox(26);
        card.setAlignment(Pos.TOP_CENTER);

        // ── Tab toggle ───────────────────────────────────────────────
        HBox tabs = buildTabToggle(card);

        // ── Title block ──────────────────────────────────────────────
        Label title = new Label("Welcome back");
        title.setFont(Font.font("Inter", FontWeight.BOLD, 30));
        title.setTextFill(Color.web(TEXT_DARK));

        Label subtitle = new Label("Log in to your ShopRobot account to continue shopping.");
        subtitle.setFont(Font.font("Inter", 14));
        subtitle.setTextFill(Color.web(TEXT_MUTED));
        subtitle.setWrapText(true);
        subtitle.setTextAlignment(TextAlignment.LEFT);

        VBox titleBlock = new VBox(6, title, subtitle);
        titleBlock.setAlignment(Pos.TOP_LEFT);

        // ── Email field ──────────────────────────────────────────────
        VBox emailField = buildField("Email address", "✦   hello@example.com", false);

        // ── Password field ───────────────────────────────────────────
        VBox passwordField = buildField("Password", "⊞   ••••••••", true);

        // ── Sign in button ───────────────────────────────────────────
        VBox signInBtn = buildSignInButton();

        // ── Forgot password ──────────────────────────────────────────
        Label forgot = new Label("Forgot password?");
        forgot.setFont(Font.font("Inter", FontWeight.BOLD, 14));
        forgot.setTextFill(Color.web(PRIMARY));
        forgot.setStyle("-fx-cursor: hand;");

        // ── Register row ─────────────────────────────────────────────
        TextFlow registerFlow = new TextFlow();
        Text noAccount = new Text("Don't have an account? ");
        noAccount.setFont(Font.font("Inter", 14));
        noAccount.setFill(Color.web(TEXT_MUTED));
        Text createFree = new Text("Create one free");
        createFree.setFont(Font.font("Inter", FontWeight.BOLD, 14));
        createFree.setFill(Color.web(PRIMARY));
        createFree.setStyle("-fx-cursor: hand;");
        registerFlow.getChildren().addAll(noAccount, createFree);
        registerFlow.setTextAlignment(TextAlignment.CENTER);

        card.getChildren().addAll(
            tabs,
            titleBlock,
            emailField,
            passwordField,
            signInBtn,
            forgot,
            registerFlow
        );
        return card;
    }

    // ─────────────────────────────────────────────────────────────────
    // Tab toggle: "Log in" | "Create account"
    // ─────────────────────────────────────────────────────────────────
    private HBox buildTabToggle(VBox card) {
        HBox tabs = new HBox(0);
        tabs.setAlignment(Pos.CENTER);
        tabs.setStyle(
            "-fx-background-color: " + TAB_BG + ";" +
            "-fx-background-radius: 14;" +
            "-fx-padding: 5;"
        );
        tabs.setMaxWidth(Double.MAX_VALUE);

        Button loginTab   = tabButton("Log in",         true);
        Button createTab  = tabButton("Create account", false);

        HBox.setHgrow(loginTab,  Priority.ALWAYS);
        HBox.setHgrow(createTab, Priority.ALWAYS);
        loginTab.setMaxWidth(Double.MAX_VALUE);
        createTab.setMaxWidth(Double.MAX_VALUE);

        tabs.getChildren().addAll(loginTab, createTab);
        return tabs;
    }

    private Button tabButton(String text, boolean active) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Inter", active ? FontWeight.BOLD : FontWeight.NORMAL, 14));
        btn.setMaxWidth(Double.MAX_VALUE);

        String activeStyle =
            "-fx-background-color: " + WHITE + ";" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 12 0;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 8, 0, 0, 2);";

        String inactiveStyle =
            "-fx-background-color: transparent;" +
            "-fx-text-fill: " + TEXT_MUTED + ";" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 12 0;" +
            "-fx-cursor: hand;";

        btn.setStyle(active ? activeStyle : inactiveStyle);
        return btn;
    }

    // ─────────────────────────────────────────────────────────────────
    // Input field
    // ─────────────────────────────────────────────────────────────────
    private VBox buildField(String labelText, String placeholder, boolean password) {
        VBox block = new VBox(8);
        block.setMaxWidth(Double.MAX_VALUE);

        Label lbl = new Label(labelText);
        lbl.setFont(Font.font("Inter", FontWeight.BOLD, 14));
        lbl.setTextFill(Color.web(TEXT_DARK));

        String fieldStyle =
            "-fx-background-color: " + INPUT_BG + ";" +
            "-fx-border-color: transparent;" +
            "-fx-background-radius: 14;" +
            "-fx-padding: 16 20;" +
            "-fx-font-size: 15px;" +
            "-fx-font-family: Inter;" +
            "-fx-text-fill: " + TEXT_MUTED + ";";

        Control input;
        if (password) {
            PasswordField pf = new PasswordField();
            pf.setPromptText("••••••••");
            pf.setStyle(fieldStyle);
            pf.setMaxWidth(Double.MAX_VALUE);
            input = pf;
        } else {
            TextField tf = new TextField();
            tf.setPromptText(placeholder);
            tf.setStyle(fieldStyle);
            tf.setMaxWidth(Double.MAX_VALUE);
            input = tf;
        }

        block.getChildren().addAll(lbl, input);
        return block;
    }

    // ─────────────────────────────────────────────────────────────────
    // Sign in button (two-line text, large, rounded)
    // ─────────────────────────────────────────────────────────────────
    private VBox buildSignInButton() {
        Button btn = new Button();
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(70);

        // Single-line label: "Sign in  >"
        HBox btnContent = new HBox(10);
        btnContent.setAlignment(Pos.CENTER);

        Label line1 = new Label("Sign in");
        line1.setFont(Font.font("Inter", FontWeight.BOLD, 20));
        line1.setTextFill(Color.WHITE);

        Label line2 = new Label("›");
        line2.setFont(Font.font("Inter", FontWeight.BOLD, 22));
        line2.setTextFill(Color.web("rgba(255,255,255,0.85)"));

        btnContent.getChildren().addAll(line1, line2);
        btn.setGraphic(btnContent);
        btn.setText("");

        String btnStyle =
            "-fx-background-color: " + PRIMARY + ";" +
            "-fx-background-radius: 18;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(51,85,255,0.35), 18, 0, 0, 6);";

        String btnHover =
            "-fx-background-color: #2244ee;" +
            "-fx-background-radius: 18;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(51,85,255,0.45), 22, 0, 0, 8);";

        btn.setStyle(btnStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(btnHover));
        btn.setOnMouseExited(e  -> btn.setStyle(btnStyle));

        VBox wrapper = new VBox(btn);
        wrapper.setMaxWidth(Double.MAX_VALUE);
        return wrapper;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
