package com.example.corpaliv.model

sealed class ContenidoInformativo(
    open val titulo: String,
    open val descripcion: String,
    open val apartados: List<Pair<String, String>>
) {
    abstract fun etiquetaSeccion(): String
    abstract fun subtituloApartados(): String
}

data class ProgramaInstitucional(
    override val titulo: String,
    override val descripcion: String,
    override val apartados: List<Pair<String, String>>
) : ContenidoInformativo(titulo, descripcion, apartados) {
    override fun etiquetaSeccion(): String = "DESCUBRE CORPALIV"
    override fun subtituloApartados(): String = "Descubre nuestros apartados"
}

data class HistoriaImpacto(
    override val titulo: String,
    override val descripcion: String,
    override val apartados: List<Pair<String, String>>
) : ContenidoInformativo(titulo, descripcion, apartados) {
    override fun etiquetaSeccion(): String = "TESTIMONIOS E IMPACTO"
    override fun subtituloApartados(): String = "Historias reales y experiencias"
}

