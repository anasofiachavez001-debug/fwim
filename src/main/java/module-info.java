module com.fwim {
    requires transitive javafx.graphics;
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive java.sql;

    opens com.fwim to javafx.fxml;
    opens com.fwim.controller to javafx.fxml;
    opens com.fwim.model to javafx.base;

    exports com.fwim;
    exports com.fwim.model;
    exports com.fwim.database;
    exports com.fwim.controller;
    exports com.fwim.util;
}
