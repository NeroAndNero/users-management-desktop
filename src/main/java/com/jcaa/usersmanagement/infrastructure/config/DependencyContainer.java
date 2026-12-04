package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.CreateProjectUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteProjectUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllProjectsUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetProjectByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateProjectUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.report.port.ReportQueryPort;
import com.jcaa.usersmanagement.application.report.service.ReportNotificationService;
import com.jcaa.usersmanagement.application.report.service.ReportQueryService;
import com.jcaa.usersmanagement.application.service.CreateProjectService;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.DeleteProjectService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.GetAllProjectsService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetProjectByIdService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.UpdateProjectService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.ProjectRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.report.export.ExcelReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.report.export.JsonReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.report.export.PdfReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.report.export.ReportExporterRegistry;
import com.jcaa.usersmanagement.infrastructure.adapter.report.jdbc.JdbcReportQueryAdapter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ProjectController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import jakarta.validation.Validator;
import java.sql.Connection;
import java.util.List;

public final class DependencyContainer {

  private static final String DB_HOST = "db.host";
  private static final String DB_PORT = "db.port";
  private static final String DB_NAME = "db.name";
  private static final String DB_USER = "db.username";
  private static final String DB_PASSWORD = "db.password";

  private static final String SMTP_HOST = "smtp.host";
  private static final String SMTP_PORT = "smtp.port";
  private static final String SMTP_USER = "smtp.username";
  private static final String SMTP_PASSWORD = "smtp.password";
  private static final String SMTP_FROM = "smtp.from.address";
  private static final String SMTP_FROM_NAME = "smtp.from.name";

  private final UserController userController;
  private final ProjectController projectController;
  private final ReportQueryService reportQueryService;
  private final ReportExporterRegistry reportExporterRegistry;
  private final ReportNotificationService reportNotificationService;

  public DependencyContainer() {
    // Variables de entorno primero, application.properties después (sin credenciales en Git)
    final EnvironmentSettings properties = new EnvironmentSettings(new AppProperties());

    final Connection connection = buildDatabaseConnection(properties);
    final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(connection);

    final JavaMailEmailSenderAdapter emailSender =
        new JavaMailEmailSenderAdapter(buildSmtpConfig(properties));
    final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);

    final Validator validator = ValidatorProvider.buildValidator();

    final CreateUserUseCase createUserUseCase =
        new CreateUserService(userRepository, userRepository, emailNotification, validator);
    final UpdateUserUseCase updateUserUseCase =
        new UpdateUserService(userRepository, userRepository, userRepository, emailNotification, validator);
    final DeleteUserUseCase deleteUserUseCase =
        new DeleteUserService(userRepository, userRepository, validator);
    final GetUserByIdUseCase getUserByIdUseCase = new GetUserByIdService(userRepository, validator);
    final GetAllUsersUseCase getAllUsersUseCase = new GetAllUsersService(userRepository);
    final LoginUseCase loginUseCase = new LoginService(userRepository, validator);

    this.userController =
        new UserController(
            createUserUseCase,
            updateUserUseCase,
            deleteUserUseCase,
            getUserByIdUseCase,
            getAllUsersUseCase,
            loginUseCase);

    // AQUI CAMBIAMOS LA MEMORIA POR MYSQL
    final ProjectRepositoryMySQL projectRepository = new ProjectRepositoryMySQL(connection);

    final CreateProjectUseCase createProjectUseCase =
        new CreateProjectService(projectRepository, projectRepository, validator);
    final UpdateProjectUseCase updateProjectUseCase =
        new UpdateProjectService(projectRepository, projectRepository, validator);
    final DeleteProjectUseCase deleteProjectUseCase =
        new DeleteProjectService(projectRepository, projectRepository, validator);
    final GetProjectByIdUseCase getProjectByIdUseCase =
        new GetProjectByIdService(projectRepository, validator);
    final GetAllProjectsUseCase getAllProjectsUseCase = new GetAllProjectsService(projectRepository);

    this.projectController =
        new ProjectController(
            createProjectUseCase,
            updateProjectUseCase,
            deleteProjectUseCase,
            getProjectByIdUseCase,
            getAllProjectsUseCase);

    // ---- Reportes del CEA: puerto de salida JDBC + estrategias de exportación + correo ----
    final ReportQueryPort reportPort =
        new JdbcReportQueryAdapter(
            buildReportJdbcUrl(properties),
            properties.get(DB_USER),
            properties.get(DB_PASSWORD));
    this.reportQueryService = new ReportQueryService(reportPort);
    this.reportExporterRegistry =
        new ReportExporterRegistry(
            List.of(new JsonReportExporter(), new ExcelReportExporter(), new PdfReportExporter()));
    this.reportNotificationService = new ReportNotificationService(emailSender);
  }

  public UserController userController() {
    return userController;
  }

  public ProjectController projectController() {
    return projectController;
  }

  public ReportQueryService reportQueryService() {
    return reportQueryService;
  }

  public ReportExporterRegistry reportExporterRegistry() {
    return reportExporterRegistry;
  }

  public ReportNotificationService reportNotificationService() {
    return reportNotificationService;
  }

  /**
   * REPORT_DB_HOST (opcional) sirve solo para PROVOCAR un fallo de conexión en las pruebas o en
   * el video sin impedir que la aplicación arranque.
   */
  private static String buildReportJdbcUrl(final EnvironmentSettings properties) {
    final String override = System.getenv("REPORT_DB_HOST");
    final String host = override != null && !override.isBlank() ? override : properties.get(DB_HOST);
    return new DatabaseConfig(
            host,
            properties.getInt(DB_PORT),
            properties.get(DB_NAME),
            properties.get(DB_USER),
            properties.get(DB_PASSWORD))
        .buildJdbcUrl();
  }

  private static Connection buildDatabaseConnection(final EnvironmentSettings properties) {
    final DatabaseConfig config =
        new DatabaseConfig(
            properties.get(DB_HOST),
            properties.getInt(DB_PORT),
            properties.get(DB_NAME),
            properties.get(DB_USER),
            properties.get(DB_PASSWORD));
    return DatabaseConnectionFactory.createConnection(config);
  }

  private static SmtpConfig buildSmtpConfig(final EnvironmentSettings properties) {
    return new SmtpConfig(
        properties.get(SMTP_HOST),
        properties.getInt(SMTP_PORT),
        properties.get(SMTP_USER),
        properties.get(SMTP_PASSWORD),
        properties.get(SMTP_FROM),
        properties.get(SMTP_FROM_NAME));
  }
}
