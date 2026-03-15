package bdd.StepDefinitions;

import bdd.StepDefinitions.support.BddHttp;
import bdd.StepDefinitions.support.BddServerSupport;
import documentos.web.DescargaServlet;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class DescargaSteps {

    private static final BddHttp http;
    private static java.net.http.HttpResponse<String> lastResponse;
    private String encargoActual;

    static {
        BddServerSupport.startIfNeeded();
        http = new BddHttp();
    }

    //----------------------------------------------
    // --------------Escenario 1--------------------
    //----------------------------------------------
    @Given("el usuario accede al listado de documentos del encargo")
    public void el_usuario_accede_al_listado_de_documentos_del_encargo() {
        System.out.println("El usuario está en el panel del encargo.");
        encargoActual = "1234";
        assertNotNull(encargoActual);
    }

    @When("el usuario solicita descargar el documento valido {string}")
    public void el_usuario_solicita_descargar_el_documento_valido(String nombreArchivo) throws IOException, InterruptedException {
        System.out.println("Usuario hace clic en descargar: " + nombreArchivo);
        // Hace la petición HTTP GET simulando el click
        lastResponse = http.get("/descargar?encargo=" + encargoActual + "&file=" + nombreArchivo);
    }

    @Then("el sistema inicia la descarga enviando el archivo")
    public void el_sistema_inicia_la_descarga_enviando_el_archivo() {
        System.out.println("Comprobando que el servidor fuerza la descarga");
        assertEquals(200, lastResponse.statusCode());

        // Comproba la cabecera clave que hace que el navegador descargue el archivo
        var disposition = lastResponse.headers().firstValue("Content-Disposition").orElse("");
        assertTrue(disposition.contains("attachment; filename=\"demanda_firmada.pdf\""));
    }

    @Then("el sistema registra la accion de auditoria correctamente")
    public void el_sistema_registra_la_accion_de_auditoria_correctamente() {
        System.out.println("Comprobando registro de auditoría en backend");
        // Comproba que el backend guardó el registro
        assertTrue(DescargaServlet.ultimoRegistroAuditoria.contains("demanda_firmada.pdf"));
    }

    //----------------------------------------------
    // --------------Escenario 2--------------------
    //----------------------------------------------
    @Given("el documento {string} ha sido eliminado logicamente")
    public void el_documento_ha_sido_eliminado_logicamente(String filename) {
        System.out.println("Verificando en base de datos que el documento " + filename + " está marcado como eliminado.");
        // El estado está simulado en nuestro DescargaServlet
    }

    // Nota: Si usaste la palabra "valido" en el When del Escenario 1,
    // asegúrate de que este step coincida exactamente con la frase del Escenario 2
    @When("el usuario solicita descargar el documento {string}")
    public void el_usuario_solicita_descargar_el_documento(String nombreArchivo) throws IOException, InterruptedException {
        System.out.println("Usuario intenta forzar descarga de: " + nombreArchivo);
        lastResponse = http.get("/descargar?encargo=" + encargoActual + "&file=" + nombreArchivo);
    }

    @Then("el sistema bloquea la descarga")
    public void el_sistema_bloquea_la_descarga() {
        System.out.println("Comprobando que el servidor rechaza la petición");
        // Comprobamos que devuelve un 410 Gone en lugar de un 200 OK
        assertEquals(410, lastResponse.statusCode(), "El código HTTP debe ser 410 Gone");
    }

    @Then("el sistema muestra el error {string}")
    public void el_sistema_muestra_el_error(String mensajeEsperado) {
        System.out.println("Validando el mensaje de error de la UI");
        assertTrue(lastResponse.body().contains(mensajeEsperado));
    }

    //----------------------------------------------
    // --------------Escenario 3--------------------
    //----------------------------------------------
    @Given("el usuario intenta acceder a un encargo ajeno")
    public void el_usuario_intenta_acceder_a_un_encargo_ajeno() {
        System.out.println("Asigna un ID de encargo al que el usuario no tiene permisos.");
        // Modifica la variable de estado para simular el contexto de un atacante o error
        encargoActual = "9999";
        assertNotNull(encargoActual);
    }

    @Then("el sistema bloquea la descarga por seguridad")
    public void el_sistema_bloquea_la_descarga_por_seguridad() {
        System.out.println("Verifica que el servidor devuelve un código de estado 403 Forbidden");
        // Comprueba la seguridad del endpoint
        assertEquals(403, lastResponse.statusCode(), "El código HTTP debe ser 403 Forbidden");
    }


    //----------------------------------------------
    // --------------Escenario 4--------------------
    //----------------------------------------------
    @When("ocurre un fallo interno en el servidor al solicitar {string}")
    public void ocurre_un_fallo_interno_en_el_servidor_al_solicitar(String nombreArchivo) throws IOException, InterruptedException {
        System.out.println("Fuerza una petición que provoca un error interno en el servidor.");
        // Realiza la petición que simula el fallo de base de datos/disco
        lastResponse = http.get("/descargar?encargo=" + encargoActual + "&file=" + nombreArchivo);
    }

    @Then("el sistema captura la excepcion y devuelve un error de servidor")
    public void el_sistema_captura_la_excepcion_y_devuelve_un_error_de_servidor() {
        System.out.println("Verifica que el servidor devuelve un código de estado 500.");
        // Asegura que el servidor capturó el fallo correctamente
        assertEquals(500, lastResponse.statusCode(), "El código HTTP debe ser 500 Internal Server Error");
    }
}