package com.sportsclub.ui;

import com.sportsclub.service.ClubManager;
import com.sportsclub.service.DataSeeder;
import java.io.InputStream;
import java.net.URL;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.Cursor;
import javafx.scene.input.MouseEvent;

public class MainApp extends Application {

    private BorderPane root;
    private Button activeBtn;
    private boolean isMaximized = false;
    private double prevX, prevY, prevW, prevH;
    private final ClubManager clubManager = new ClubManager();
            
    @Override
    public void start(Stage stage) {
        stage.initStyle(StageStyle.UNDECORATED);

        // 1. تحميل الـ Favicon للـ Taskbar وللبار العلوي
        Image appIcon = null;
        InputStream iconStream = getClass().getResourceAsStream("icon.jpg");
        if (iconStream != null) {
            appIcon = new Image(iconStream);
            stage.getIcons().add(appIcon);
        }

        root = new BorderPane();
        root.getStyleClass().add("app-root");

        // 2. البار العلوي والـ Sidebar
        root.setTop(buildTitleBar(stage, appIcon));
        root.setLeft(buildSidebar());

        // 3. الـ Scene وربط الـ CSS
        Scene scene = new Scene(root, 1150, 720);
        URL cssUrl = getClass().getResource("style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        enableWindowResize(stage, scene);
        stage.setTitle("Sports Club Management System");
        stage.setScene(scene);
        stage.show();
    }

    private void enableWindowResize(Stage stage, Scene scene) {
        final int border = 6;
        final double minW = 900;
        final double minH = 600;
        final double[] start = new double[6];

        scene.addEventFilter(MouseEvent.MOUSE_MOVED, e -> {
            if (isMaximized) {
                scene.setCursor(Cursor.DEFAULT);
                return;
            }
            double x = e.getSceneX(), y = e.getSceneY();
            double w = stage.getWidth(), h = stage.getHeight();
            boolean left = x < border, right = x > w - border;
            boolean top = y < border, bottom = y > h - border;

            if (left && top) scene.setCursor(Cursor.NW_RESIZE);
            else if (right && top) scene.setCursor(Cursor.NE_RESIZE);
            else if (left && bottom) scene.setCursor(Cursor.SW_RESIZE);
            else if (right && bottom) scene.setCursor(Cursor.SE_RESIZE);
            else if (left) scene.setCursor(Cursor.W_RESIZE);
            else if (right) scene.setCursor(Cursor.E_RESIZE);
            else if (top) scene.setCursor(Cursor.N_RESIZE);
            else if (bottom) scene.setCursor(Cursor.S_RESIZE);
            else scene.setCursor(Cursor.DEFAULT);
        });

        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (!isMaximized && scene.getCursor() != Cursor.DEFAULT) {
                start[0] = e.getScreenX();
                start[1] = e.getScreenY();
                start[2] = stage.getX();
                start[3] = stage.getY();
                start[4] = stage.getWidth();
                start[5] = stage.getHeight();
                e.consume(); // يمنع تعارض السحب من الحافة العلوية مع تحريك النافذة
            }
        });

        scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
            Cursor c = scene.getCursor();
            if (isMaximized || c == Cursor.DEFAULT) {
                return;
            }

            double dx = e.getScreenX() - start[0];
            double dy = e.getScreenY() - start[1];

            if (c == Cursor.E_RESIZE || c == Cursor.NE_RESIZE || c == Cursor.SE_RESIZE) {
                stage.setWidth(Math.max(minW, start[4] + dx));
            }
            if (c == Cursor.S_RESIZE || c == Cursor.SW_RESIZE || c == Cursor.SE_RESIZE) {
                stage.setHeight(Math.max(minH, start[5] + dy));
            }
            if (c == Cursor.W_RESIZE || c == Cursor.NW_RESIZE || c == Cursor.SW_RESIZE) {
                double newW = Math.max(minW, start[4] - dx);
                stage.setX(start[2] + (start[4] - newW));
                stage.setWidth(newW);
            }
            if (c == Cursor.N_RESIZE || c == Cursor.NW_RESIZE || c == Cursor.NE_RESIZE) {
                double newH = Math.max(minH, start[5] - dy);
                stage.setY(start[3] + (start[5] - newH));
                stage.setHeight(newH);
            }
            e.consume();
        });
    }
    
    private HBox buildTitleBar(Stage stage, Image appIcon) {
        HBox titleBar = new HBox(10);
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.setPadding(new Insets(0, 0, 0, 14));
        titleBar.setPrefHeight(38);
        titleBar.getStyleClass().add("title-bar");

        // الأيقونة الصغيرة على الشمال
        if (appIcon != null) {
            ImageView iconView = new ImageView(appIcon);
            iconView.setFitWidth(18);
            iconView.setFitHeight(18);
            iconView.setPreserveRatio(true);
            titleBar.getChildren().add(iconView);
        }

        Label titleLabel = new Label("Sports Club Management System");
        titleLabel.getStyleClass().add("title-bar-text");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // إنشاء زراير التحكم باستخدام متجهات رسومية (SVG) حادة وناعمة
        Button minBtn = createSvgButton("M 2,6 H 10", stage, "min");
        Button maxBtn = createSvgButton("M 2,2 H 10 V 10 H 2 Z", stage, "max");
        Button closeBtn = createSvgButton("M 2,2 L 10,10 M 10,2 L 2,10", stage, "close");

        minBtn.setOnAction(e -> stage.setIconified(true));
        maxBtn.setOnAction(e -> toggleMaximize(stage, maxBtn));
        closeBtn.setOnAction(e -> stage.close());

        titleBar.getChildren().addAll(titleLabel, spacer, minBtn, maxBtn, closeBtn);

        // سحب النافذة بالماوس + دبل كليك للتكبير/التصغير
        double[] dragOffset = new double[2];
        titleBar.setOnMousePressed(e -> {
            if (e.getClickCount() == 2) {
                toggleMaximize(stage, maxBtn);
                return;
            }
            dragOffset[0] = e.getSceneX();
            dragOffset[1] = e.getSceneY();
        });
        titleBar.setOnMouseDragged(e -> {
            if (!isMaximized) {
                stage.setX(e.getScreenX() - dragOffset[0]);
                stage.setY(e.getScreenY() - dragOffset[1]);
            }
        });

        return titleBar;
    }

    /**
     * بيصنع زرار تحكم نافذة بـ SVG Path دقيق جداً ومتطابق
     */
    private Button createSvgButton(String svgContent, Stage stage, String actionType) {
        SVGPath path = new SVGPath();
        path.setContent(svgContent);
        path.setFill(Color.TRANSPARENT);
        path.setStroke(Color.web("#cbd5e1"));
        path.setStrokeWidth(1.2);
        path.setStrokeLineCap(StrokeLineCap.ROUND);

        Button btn = new Button();
        btn.setGraphic(path);
        btn.setFocusTraversable(false);
        btn.getStyleClass().add("win-btn");

        if ("close".equals(actionType)) {
            btn.getStyleClass().add("win-close-btn");
        }

        // تغيير لون الـ SVG نفسه لما الماوس يدخل على الزرار
        btn.setOnMouseEntered(e -> {
            if ("close".equals(actionType)) {
                path.setStroke(Color.WHITE);
            } else {
                path.setStroke(Color.WHITE);
            }
        });
        btn.setOnMouseExited(e -> path.setStroke(Color.web("#cbd5e1")));

        return btn;
    }

    private void toggleMaximize(Stage stage, Button maxBtn) {
        SVGPath path = (SVGPath) maxBtn.getGraphic();
        if (!isMaximized) {
            prevX = stage.getX();
            prevY = stage.getY();
            prevW = stage.getWidth();
            prevH = stage.getHeight();

            Rectangle2D bounds = Screen.getScreensForRectangle(prevX, prevY, prevW, prevH)
                    .stream()
                    .findFirst()
                    .orElse(Screen.getPrimary())
                    .getVisualBounds();

            stage.setX(bounds.getMinX());
            stage.setY(bounds.getMinY());
            stage.setWidth(bounds.getWidth());
            stage.setHeight(bounds.getHeight());
            isMaximized = true;

            path.setContent("M 2,4 H 8 V 10 H 2 Z M 4,4 V 2 H 10 V 8 H 8");
        } else {
            stage.setX(prevX);
            stage.setY(prevY);
            stage.setWidth(prevW);
            stage.setHeight(prevH);
            isMaximized = false;

            path.setContent("M 2,2 H 10 V 10 H 2 Z");
        }
    }
    
    
    private VBox buildSidebar() {
        DataSeeder.seed(clubManager);

        Label brandTitle = new Label("Sports Club");
        brandTitle.getStyleClass().add("sidebar-title");

        Label brandSub = new Label("Management System");
        brandSub.getStyleClass().add("sidebar-subtitle");

        VBox header = new VBox(2, brandTitle, brandSub);
        header.setPadding(new Insets(0, 0, 20, 4));

        Button dashboardBtn = createNavButton("Dashboard");
        Button activitiesBtn = createNavButton("Activities");
        Button peopleBtn = createNavButton("Members & Coaches");
        Button schedulesBtn = createNavButton("Schedules");
        Button paymentsBtn = createNavButton("Payments");

        DashboardView dashboardView = new DashboardView(clubManager);
        ActivitiesView activitiesView = new ActivitiesView(clubManager);
        MembersCoachesView peopleView = new MembersCoachesView(clubManager);
        SchedulesView schedulesView = new SchedulesView(clubManager);
        PaymentsView paymentsView = new PaymentsView(clubManager);

        dashboardBtn.setOnAction(e -> {
            dashboardView.refresh();
            switchView(dashboardBtn, dashboardView.getView());
        });
        activitiesBtn.setOnAction(e -> {
            activitiesView.refresh();
            switchView(activitiesBtn, activitiesView.getView());
        });
        peopleBtn.setOnAction(e -> {
            peopleView.refresh();
            switchView(peopleBtn, peopleView.getView());
        });
        schedulesBtn.setOnAction(e -> {
            schedulesView.refresh();
            switchView(schedulesBtn, schedulesView.getView());
        });
        paymentsBtn.setOnAction(e -> {
            paymentsView.refresh();
            switchView(paymentsBtn, paymentsView.getView());
        });

        switchView(dashboardBtn, dashboardView.getView());

        VBox sidebar = new VBox(8, header, dashboardBtn, activitiesBtn, peopleBtn, schedulesBtn, paymentsBtn);
        sidebar.setPrefWidth(230);
        sidebar.setPadding(new Insets(22, 14, 22, 14));
        sidebar.getStyleClass().add("sidebar");
        return sidebar;
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.getStyleClass().add("nav-btn");
        return btn;
    }

    private void switchView(Button clickedBtn, Node view) {
        if (activeBtn != null) {
            activeBtn.getStyleClass().remove("nav-btn-active");
        }
        clickedBtn.getStyleClass().add("nav-btn-active");
        activeBtn = clickedBtn;

        root.setCenter(view);
    }

    private StackPane createPlaceholder(String title) {
        Label lbl = new Label(title);
        lbl.getStyleClass().add("placeholder-title");

        StackPane pane = new StackPane(lbl);
        pane.getStyleClass().add("content-area");
        return pane;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
