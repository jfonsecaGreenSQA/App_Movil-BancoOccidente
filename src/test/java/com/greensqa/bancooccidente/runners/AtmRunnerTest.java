package com.greensqa.bancooccidente.runners;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectDirectories;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * Ejecuta los .feature generados desde el Excel de control (target/generated-features).
 * Filtro opcional por etiquetas: mvn test -Dcucumber.filter.tags="@smoke"
 */
@Suite
@IncludeEngines("cucumber")
@SelectDirectories("target/generated-features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.greensqa.bancooccidente")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty,"
        + "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm,"
        + "com.greensqa.bancooccidente.hooks.ResultadosExcelPlugin,"
        + "html:target/cucumber/reporte.html")
public class AtmRunnerTest {
}
