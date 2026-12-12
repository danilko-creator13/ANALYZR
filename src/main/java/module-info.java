module ist.analyzr {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.base;
    requires org.controlsfx.controls;
    requires org.apache.logging.log4j;
    requires java.desktop;

    opens ist.analyzr to javafx.fxml;
    exports ist.analyzr;
}