package com.example.skillsup.data.model

enum class RolUsuario(val etiqueta: String) {
    ALUMNO("Alumno"),
    ASESOR_PAR("Asesor Par"),
    MAESTRO("Maestro"),
    ADMINISTRADOR("Administrador")
}

enum class Modalidad(val etiqueta: String) {
    VIRTUAL("Virtual"),
    PRESENCIAL("Presencial")
}

object CatalogoMaterias {
    val oficiales = listOf(
        "Cálculo",
        "Física",
        "Programación",
        "Estructuras de Datos",
        "Bases de Datos",
        "Ingeniería de Software",
        "Redes de Computadoras",
        "Sistemas de Apoyo a la Toma de Decisiones",
        "Desarrollo Móvil Nativo",
        "Modelado de Procesos",
        "Tópicos Avanzados de Ingeniería de Software",
        "Desarrollo Backend de Aplicaciones",
        "Agentes Inteligentes"
    )
}

data class Usuario(
    val id: String = "",
    val nombre: String = "",
    val correoInstitucional: String = "",
    val rol: RolUsuario = RolUsuario.ALUMNO,
    val horasServicioAcumuladas: Int = 0,
    val activo: Boolean = true
)

data class Asesoria(
    val id: String = "",
    val asesorId: String = "",
    val asesorNombre: String = "",
    val materia: String = "",
    val fecha: String = "",
    val horaInicio: String = "",
    val cupoMaximo: Int = 5,
    val modalidad: Modalidad = Modalidad.VIRTUAL,
    val enlaceOUbicacion: String = "",
    val inscritosIds: List<String> = emptyList(),
    val materialApoyoUrl: String = ""
)

data class Curso(
    val id: String = "",
    val maestroId: String = "",
    val maestroNombre: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val fechaInicio: String = "",
    val inscritosIds: List<String> = emptyList()
)

data class Noticia(
    val id: String = "",
    val autorId: String = "",
    val titulo: String = "",
    val contenido: String = "",
    val fechaPublicacion: String = "",
    val aprobada: Boolean = true
)

data class RegistroHoras(
    val id: String = "",
    val asesorId: String = "",
    val asesoriaId: String = "",
    val horas: Int = 1,
    val fecha: String = "",
    val verificadaPorAdmin: Boolean = false
)