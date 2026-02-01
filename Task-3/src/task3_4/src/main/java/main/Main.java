package main;

import app.App;
import dao.jpa.JpaUtil;

public class Main {
    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(
                new Thread(JpaUtil::closeEmf)
        );

        App.run();
    }
}
