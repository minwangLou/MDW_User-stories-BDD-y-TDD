Feature: Descarga de documentos
  Como usuario autorizado (abogado o cliente)
  Quiero descargar los documentos asociados a un encargo
  Para disponer de una copia local manteniendo la trazabilidad

  Scenario: Descarga exitosa y trazabilidad
    Given el usuario accede al listado de documentos del encargo
    When el usuario solicita descargar el documento valido "demanda_firmada.pdf"
    Then el sistema inicia la descarga enviando el archivo
    And el sistema registra la accion de auditoria correctamente


  Scenario: Descarga fallida por eliminación lógica
    Given el usuario accede al listado de documentos del encargo
    And el documento "borrador_antiguo.docx" ha sido eliminado logicamente
    When el usuario solicita descargar el documento "borrador_antiguo.docx"
    Then el sistema bloquea la descarga
    And el sistema muestra el error "Error: Documento no disponible."

  Scenario: Descarga denegada por falta de permisos
    Given el usuario intenta acceder a un encargo ajeno
    When el usuario solicita descargar el documento "documento_privado.pdf"
    Then el sistema bloquea la descarga por seguridad
    And el sistema muestra el error "Error: Acceso denegado"

  Scenario: Error de infraestructura durante la descarga
    Given el usuario accede al listado de documentos del encargo
    When ocurre un fallo interno en el servidor al solicitar "documento_corrupto.pdf"
    Then el sistema captura la excepcion y devuelve un error de servidor
    And el sistema muestra el error "Error: Descargar no éxito el documento, inténtalo de nuevo"
