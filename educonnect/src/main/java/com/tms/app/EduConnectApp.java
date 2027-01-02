package com.tms.app;

import com.tms.controller.EduConnectController;
import com.tms.controller.GlobalExceptionHandler;
import com.tms.dao.Database;
import com.tms.dao.JdbcEduConnectRepository;
import com.tms.service.EduConnectService;
import com.tms.view.ConsoleView;

public final class EduConnectApp {
    private EduConnectApp() { }

    public static void main(String[] args) {
        try (Database database = new Database(); ConsoleView view = new ConsoleView()) {
            var repository = new JdbcEduConnectRepository(database.pool());
            var service = new EduConnectService(repository, database.pool());
            new EduConnectController(repository, service, view, new GlobalExceptionHandler()).run();
        }
    }
}
