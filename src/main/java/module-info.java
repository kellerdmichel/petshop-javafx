module org.example.demo1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires java.sql;

    opens org.example.demo1 to javafx.fxml;
    opens org.example.demo1.model to javafx.base, javafx.fxml, org.hibernate.orm.core;

    exports org.example.demo1;
    exports org.example.demo1.model;
    exports org.example.demo1.repository;
    exports org.example.demo1.persistencia;
}