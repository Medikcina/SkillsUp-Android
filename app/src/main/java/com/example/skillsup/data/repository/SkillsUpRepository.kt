package com.example.skillsup.data.repository

import android.content.Context
import com.example.skillsup.data.model.Asesoria
import com.example.skillsup.data.model.Curso
import com.example.skillsup.data.model.Modalidad
import com.example.skillsup.data.model.Noticia
import com.example.skillsup.data.model.RegistroHoras
import com.example.skillsup.data.model.RolUsuario
import com.example.skillsup.data.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

object SkillsUpRepository {

    private const val ARCHIVO_DB = "skillsup_data.json"
    private var archivoPersistencia: File? = null
    private var inicializado = false

    private val credenciales = mutableMapOf<String, String>()

    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios.asStateFlow()

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _asesorias = MutableStateFlow<List<Asesoria>>(emptyList())
    val asesorias: StateFlow<List<Asesoria>> = _asesorias.asStateFlow()

    private val _cursos = MutableStateFlow<List<Curso>>(emptyList())
    val cursos: StateFlow<List<Curso>> = _cursos.asStateFlow()

    private val _noticias = MutableStateFlow<List<Noticia>>(emptyList())
    val noticias: StateFlow<List<Noticia>> = _noticias.asStateFlow()

    private val _registrosHoras = MutableStateFlow<List<RegistroHoras>>(emptyList())
    val registrosHoras: StateFlow<List<RegistroHoras>> = _registrosHoras.asStateFlow()

    fun init(context: Context) {
        if (inicializado) return
        archivoPersistencia = File(context.applicationContext.filesDir, ARCHIVO_DB)
        if (!cargarDesdeDisco()) {
            cargarDatosIniciales()
            guardarEnDisco()
        }
        inicializado = true
    }

    private fun cargarDatosIniciales() {
        credenciales.clear()
        credenciales.putAll(
            mapOf(
                "alumno@uas.edu.mx" to "123456",
                "asesor@uas.edu.mx" to "123456",
                "maestro@uas.edu.mx" to "123456",
                "admin@uas.edu.mx" to "123456"
            )
        )

        _usuarios.value = listOf(
            Usuario("u1", "Israel Medina", "alumno@uas.edu.mx", RolUsuario.ALUMNO, 0, true),
            Usuario("u2", "Kamila Ramírez", "asesor@uas.edu.mx", RolUsuario.ASESOR_PAR, 12, true),
            Usuario("u3", "Dr. Gibrán López", "maestro@uas.edu.mx", RolUsuario.MAESTRO, 0, true),
            Usuario("u4", "Coordinación FIM", "admin@uas.edu.mx", RolUsuario.ADMINISTRADOR, 0, true)
        )

        _usuarioActual.value = null

        _asesorias.value = listOf(
            Asesoria(
                id = "a1",
                asesorId = "u2",
                asesorNombre = "Kamila Ramírez",
                materia = "Cálculo",
                fecha = "10/12/2026",
                horaInicio = "10:00",
                cupoMaximo = 8,
                modalidad = Modalidad.VIRTUAL,
                enlaceOUbicacion = "https://meet.google.com/uas-calculo",
                inscritosIds = listOf("u1"),
                materialApoyoUrl = "Guía de Integrales Definidas (PDF)"
            ),
            Asesoria(
                id = "a2",
                asesorId = "u2",
                asesorNombre = "Kamila Ramírez",
                materia = "Programación",
                fecha = "11/12/2026",
                horaInicio = "16:30",
                cupoMaximo = 5,
                modalidad = Modalidad.PRESENCIAL,
                enlaceOUbicacion = "Laboratorio de Cómputo 2 - FIM",
                inscritosIds = emptyList(),
                materialApoyoUrl = "Ejercicios de Kotlin y POO (PDF)"
            ),
            Asesoria(
                id = "a3",
                asesorId = "u2",
                asesorNombre = "Kamila Ramírez",
                materia = "Física",
                fecha = "12/12/2026",
                horaInicio = "12:00",
                cupoMaximo = 10,
                modalidad = Modalidad.VIRTUAL,
                enlaceOUbicacion = "https://meet.google.com/uas-fisica",
                inscritosIds = emptyList(),
                materialApoyoUrl = "Formulario de Dinámica y Leyes de Newton"
            )
        )

        _cursos.value = listOf(
            Curso(
                id = "c1",
                maestroId = "u3",
                maestroNombre = "Dr. Gibrán López",
                titulo = "Taller Intensivo de Jetpack Compose",
                descripcion = "Diseño de interfaces modernas con Material 3 y arquitectura MVVM.",
                fechaInicio = "14/12/2026",
                inscritosIds = listOf("u1")
            ),
            Curso(
                id = "c2",
                maestroId = "u3",
                maestroNombre = "Dr. Gibrán López",
                titulo = "Regularización de Bases de Datos",
                descripcion = "Normalización, consultas SQL avanzadas y modelado relacional.",
                fechaInicio = "16/12/2026",
                inscritosIds = emptyList()
            )
        )

        _noticias.value = listOf(
            Noticia(
                id = "n1",
                autorId = "u3",
                titulo = "Convocatoria de Asesores Par 2026-2",
                contenido = "Registra tus asesorías en Skills Up para acreditar horas de servicio social verificado.",
                fechaPublicacion = "06/12/2026",
                aprobada = true
            ),
            Noticia(
                id = "n2",
                autorId = "u3",
                titulo = "Horarios de exámenes extraordinarios",
                contenido = "Consulta el calendario oficial y solicita asesoría virtual antes de tu evaluación.",
                fechaPublicacion = "05/12/2026",
                aprobada = false
            )
        )

        _registrosHoras.value = listOf(
            RegistroHoras(
                id = "h1",
                asesorId = "u2",
                asesoriaId = "a1",
                horas = 2,
                fecha = "04/12/2026",
                verificadaPorAdmin = false
            ),
            RegistroHoras(
                id = "h2",
                asesorId = "u2",
                asesoriaId = "a2",
                horas = 3,
                fecha = "01/12/2026",
                verificadaPorAdmin = true
            )
        )
    }

    fun login(correo: String, password: String): Result<Usuario> {
        val correoLimpio = correo.trim().lowercase()
        val passGuardada = credenciales[correoLimpio]
            ?: return Result.failure(Exception("Correo no registrado"))

        if (passGuardada != password) {
            return Result.failure(Exception("Contraseña incorrecta"))
        }

        val usuario = _usuarios.value.find {
            it.correoInstitucional.equals(correoLimpio, ignoreCase = true)
        } ?: return Result.failure(Exception("Usuario no encontrado"))

        if (!usuario.activo) {
            return Result.failure(Exception("Esta cuenta está desactivada por el administrador"))
        }

        _usuarioActual.value = usuario
        guardarEnDisco()
        return Result.success(usuario)
    }

    fun registrarUsuario(
        nombre: String,
        correo: String,
        password: String,
        rol: RolUsuario
    ): Result<Usuario> {
        val correoLimpio = correo.trim().lowercase()
        if (credenciales.containsKey(correoLimpio)) {
            return Result.failure(Exception("Ese correo ya está registrado"))
        }

        val nuevoUsuario = Usuario(
            id = "u_${UUID.randomUUID().toString().take(6)}",
            nombre = nombre.trim(),
            correoInstitucional = correoLimpio,
            rol = rol,
            horasServicioAcumuladas = 0,
            activo = true
        )
        credenciales[correoLimpio] = password
        _usuarios.update { it + nuevoUsuario }
        _usuarioActual.value = nuevoUsuario
        guardarEnDisco()
        return Result.success(nuevoUsuario)
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
        guardarEnDisco()
    }

    fun publicarAsesoria(asesoria: Asesoria) {
        val nueva = asesoria.copy(id = "a_${UUID.randomUUID().toString().take(6)}")
        _asesorias.update { listOf(nueva) + it }
        _registrosHoras.update {
            listOf(
                RegistroHoras(
                    id = "h_${UUID.randomUUID().toString().take(6)}",
                    asesorId = nueva.asesorId,
                    asesoriaId = nueva.id,
                    horas = 2,
                    fecha = nueva.fecha,
                    verificadaPorAdmin = false
                )
            ) + it
        }
        guardarEnDisco()
    }

    fun alternarSolicitudAsesoria(asesoriaId: String, alumnoId: String): String {
        val usuario = _usuarios.value.find { it.id == alumnoId }
        if (usuario == null || usuario.rol == RolUsuario.MAESTRO || usuario.rol == RolUsuario.ADMINISTRADOR) {
            return "Maestros y administradores no pueden solicitar asesorías"
        }

        var mensaje = ""
        _asesorias.update { lista ->
            lista.map { asesoria ->
                if (asesoria.id != asesoriaId) return@map asesoria
                when {
                    alumnoId in asesoria.inscritosIds -> {
                        mensaje = "Cancelaste tu lugar en ${asesoria.materia}"
                        asesoria.copy(inscritosIds = asesoria.inscritosIds - alumnoId)
                    }
                    asesoria.inscritosIds.size >= asesoria.cupoMaximo -> {
                        mensaje = "Cupo lleno para esta asesoría"
                        asesoria
                    }
                    else -> {
                        mensaje = "Solicitud confirmada para ${asesoria.materia}"
                        asesoria.copy(inscritosIds = asesoria.inscritosIds + alumnoId)
                    }
                }
            }
        }
        guardarEnDisco()
        return mensaje
    }

    fun publicarCurso(curso: Curso) {
        val nuevo = curso.copy(id = "c_${UUID.randomUUID().toString().take(6)}")
        _cursos.update { listOf(nuevo) + it }
        guardarEnDisco()
    }

    fun alternarInscripcionCurso(cursoId: String, alumnoId: String) {
        val usuario = _usuarios.value.find { it.id == alumnoId }
        if (usuario == null || usuario.rol == RolUsuario.MAESTRO || usuario.rol == RolUsuario.ADMINISTRADOR) {
            return
        }

        _cursos.update { lista ->
            lista.map { curso ->
                if (curso.id != cursoId) return@map curso
                val nuevosInscritos = if (alumnoId in curso.inscritosIds) {
                    curso.inscritosIds - alumnoId
                } else {
                    curso.inscritosIds + alumnoId
                }
                curso.copy(inscritosIds = nuevosInscritos)
            }
        }
        guardarEnDisco()
    }

    fun publicarNoticia(noticia: Noticia) {
        val nueva = noticia.copy(id = "n_${UUID.randomUUID().toString().take(6)}")
        _noticias.update { listOf(nueva) + it }
        guardarEnDisco()
    }

    fun moderarNoticia(noticiaId: String, aprobada: Boolean) {
        _noticias.update { lista ->
            lista.map { if (it.id == noticiaId) it.copy(aprobada = aprobada) else it }
        }
        guardarEnDisco()
    }

    fun eliminarNoticia(noticiaId: String) {
        _noticias.update { lista -> lista.filterNot { it.id == noticiaId } }
        guardarEnDisco()
    }

    fun verificarHoras(registroId: String) {
        val registro = _registrosHoras.value.find { it.id == registroId } ?: return
        if (registro.verificadaPorAdmin) return

        _registrosHoras.update { lista ->
            lista.map { if (it.id == registroId) it.copy(verificadaPorAdmin = true) else it }
        }
        _usuarios.update { lista ->
            lista.map { usuario ->
                if (usuario.id == registro.asesorId) {
                    usuario.copy(horasServicioAcumuladas = usuario.horasServicioAcumuladas + registro.horas)
                } else {
                    usuario
                }
            }
        }
        val actual = _usuarioActual.value
        if (actual != null && actual.id == registro.asesorId) {
            _usuarioActual.value = actual.copy(
                horasServicioAcumuladas = actual.horasServicioAcumuladas + registro.horas
            )
        }
        guardarEnDisco()
    }

    fun alternarEstadoUsuario(usuarioId: String) {
        _usuarios.update { lista ->
            lista.map { if (it.id == usuarioId) it.copy(activo = !it.activo) else it }
        }
        guardarEnDisco()
    }

    private fun guardarEnDisco() {
        val archivo = archivoPersistencia ?: return
        try {
            val root = JSONObject()

            val credsObj = JSONObject()
            credenciales.forEach { (correo, pass) -> credsObj.put(correo, pass) }
            root.put("credenciales", credsObj)

            root.put("usuarioActualId", _usuarioActual.value?.id ?: "")

            val usuariosArr = JSONArray()
            _usuarios.value.forEach { u ->
                usuariosArr.put(
                    JSONObject().apply {
                        put("id", u.id)
                        put("nombre", u.nombre)
                        put("correoInstitucional", u.correoInstitucional)
                        put("rol", u.rol.name)
                        put("horasServicioAcumuladas", u.horasServicioAcumuladas)
                        put("activo", u.activo)
                    }
                )
            }
            root.put("usuarios", usuariosArr)

            val asesoriasArr = JSONArray()
            _asesorias.value.forEach { a ->
                asesoriasArr.put(
                    JSONObject().apply {
                        put("id", a.id)
                        put("asesorId", a.asesorId)
                        put("asesorNombre", a.asesorNombre)
                        put("materia", a.materia)
                        put("fecha", a.fecha)
                        put("horaInicio", a.horaInicio)
                        put("cupoMaximo", a.cupoMaximo)
                        put("modalidad", a.modalidad.name)
                        put("enlaceOUbicacion", a.enlaceOUbicacion)
                        put("inscritosIds", JSONArray(a.inscritosIds))
                        put("materialApoyoUrl", a.materialApoyoUrl)
                    }
                )
            }
            root.put("asesorias", asesoriasArr)

            val cursosArr = JSONArray()
            _cursos.value.forEach { c ->
                cursosArr.put(
                    JSONObject().apply {
                        put("id", c.id)
                        put("maestroId", c.maestroId)
                        put("maestroNombre", c.maestroNombre)
                        put("titulo", c.titulo)
                        put("descripcion", c.descripcion)
                        put("fechaInicio", c.fechaInicio)
                        put("inscritosIds", JSONArray(c.inscritosIds))
                    }
                )
            }
            root.put("cursos", cursosArr)

            val noticiasArr = JSONArray()
            _noticias.value.forEach { n ->
                noticiasArr.put(
                    JSONObject().apply {
                        put("id", n.id)
                        put("autorId", n.autorId)
                        put("titulo", n.titulo)
                        put("contenido", n.contenido)
                        put("fechaPublicacion", n.fechaPublicacion)
                        put("aprobada", n.aprobada)
                    }
                )
            }
            root.put("noticias", noticiasArr)

            val horasArr = JSONArray()
            _registrosHoras.value.forEach { h ->
                horasArr.put(
                    JSONObject().apply {
                        put("id", h.id)
                        put("asesorId", h.asesorId)
                        put("asesoriaId", h.asesoriaId)
                        put("horas", h.horas)
                        put("fecha", h.fecha)
                        put("verificadaPorAdmin", h.verificadaPorAdmin)
                    }
                )
            }
            root.put("registrosHoras", horasArr)

            archivo.writeText(root.toString())
        } catch (_: Exception) {
        }
    }

    private fun cargarDesdeDisco(): Boolean {
        val archivo = archivoPersistencia ?: return false
        if (!archivo.exists()) return false
        return try {
            val root = JSONObject(archivo.readText())

            credenciales.clear()
            val credsObj = root.getJSONObject("credenciales")
            val keys = credsObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                credenciales[key] = credsObj.getString(key)
            }

            val listaUsuarios = mutableListOf<Usuario>()
            val usuariosArr = root.getJSONArray("usuarios")
            for (i in 0 until usuariosArr.length()) {
                val o = usuariosArr.getJSONObject(i)
                listaUsuarios.add(
                    Usuario(
                        id = o.getString("id"),
                        nombre = o.getString("nombre"),
                        correoInstitucional = o.getString("correoInstitucional"),
                        rol = runCatching { RolUsuario.valueOf(o.getString("rol")) }
                            .getOrDefault(RolUsuario.ALUMNO),
                        horasServicioAcumuladas = o.getInt("horasServicioAcumuladas"),
                        activo = o.getBoolean("activo")
                    )
                )
            }
            _usuarios.value = listaUsuarios

            val actualId = root.optString("usuarioActualId", "")
            _usuarioActual.value = if (actualId.isNotBlank()) {
                listaUsuarios.find { it.id == actualId && it.activo }
            } else {
                null
            }

            val listaAsesorias = mutableListOf<Asesoria>()
            val asesoriasArr = root.getJSONArray("asesorias")
            for (i in 0 until asesoriasArr.length()) {
                val o = asesoriasArr.getJSONObject(i)
                listaAsesorias.add(
                    Asesoria(
                        id = o.getString("id"),
                        asesorId = o.getString("asesorId"),
                        asesorNombre = o.getString("asesorNombre"),
                        materia = o.getString("materia"),
                        fecha = o.getString("fecha"),
                        horaInicio = o.getString("horaInicio"),
                        cupoMaximo = o.getInt("cupoMaximo"),
                        modalidad = runCatching { Modalidad.valueOf(o.getString("modalidad")) }
                            .getOrDefault(Modalidad.VIRTUAL),
                        enlaceOUbicacion = o.optString("enlaceOUbicacion", ""),
                        inscritosIds = o.getJSONArray("inscritosIds").toStringList(),
                        materialApoyoUrl = o.optString("materialApoyoUrl", "")
                    )
                )
            }
            _asesorias.value = listaAsesorias

            val listaCursos = mutableListOf<Curso>()
            val cursosArr = root.getJSONArray("cursos")
            for (i in 0 until cursosArr.length()) {
                val o = cursosArr.getJSONObject(i)
                listaCursos.add(
                    Curso(
                        id = o.getString("id"),
                        maestroId = o.getString("maestroId"),
                        maestroNombre = o.getString("maestroNombre"),
                        titulo = o.getString("titulo"),
                        descripcion = o.getString("descripcion"),
                        fechaInicio = o.getString("fechaInicio"),
                        inscritosIds = o.getJSONArray("inscritosIds").toStringList()
                    )
                )
            }
            _cursos.value = listaCursos

            val listaNoticias = mutableListOf<Noticia>()
            val noticiasArr = root.getJSONArray("noticias")
            for (i in 0 until noticiasArr.length()) {
                val o = noticiasArr.getJSONObject(i)
                listaNoticias.add(
                    Noticia(
                        id = o.getString("id"),
                        autorId = o.getString("autorId"),
                        titulo = o.getString("titulo"),
                        contenido = o.getString("contenido"),
                        fechaPublicacion = o.getString("fechaPublicacion"),
                        aprobada = o.getBoolean("aprobada")
                    )
                )
            }
            _noticias.value = listaNoticias

            val listaHoras = mutableListOf<RegistroHoras>()
            val horasArr = root.getJSONArray("registrosHoras")
            for (i in 0 until horasArr.length()) {
                val o = horasArr.getJSONObject(i)
                listaHoras.add(
                    RegistroHoras(
                        id = o.getString("id"),
                        asesorId = o.getString("asesorId"),
                        asesoriaId = o.getString("asesoriaId"),
                        horas = o.getInt("horas"),
                        fecha = o.getString("fecha"),
                        verificadaPorAdmin = o.getBoolean("verificadaPorAdmin")
                    )
                )
            }
            _registrosHoras.value = listaHoras

            true
        } catch (_: Exception) {
            false
        }
    }

    private fun JSONArray.toStringList(): List<String> {
        val lista = mutableListOf<String>()
        for (i in 0 until length()) {
            lista.add(getString(i))
        }
        return lista
    }
}