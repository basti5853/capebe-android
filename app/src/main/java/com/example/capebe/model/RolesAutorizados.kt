package com.example.capebe.model

object RolesAutorizados {

    const val CLAVE_OPERADOR_AUTORIZADA = "thiaraDalila4"

    //operadores
    private val correosOperador = setOf(
        "operador@capebe.cl",
        "admin@capebe.cl",
        "bastian.operador@capebe.cl"
    )

    fun esCorreoOperador(email: String): Boolean {
        return correosOperador.contains(email.trim().lowercase())
    }

    fun obtenerRolParaCorreo(email: String): String {
        return if (esCorreoOperador(email)) {
            "OPERADOR"
        } else {
            "INVITADO"
        }
    }
}