package com.example.app19_jc_adm_emp_etl_ml_bi.model.repository

import android.net.Uri
import com.example.app19_jc_adm_emp_etl_ml_bi.model.local.ImagenCompresor
import com.example.app19_jc_adm_emp_etl_ml_bi.model.local.dao.ProductoDao
import com.example.app19_jc_adm_emp_etl_ml_bi.model.local.entity.ProductoEntity
import com.example.app19_jc_adm_emp_etl_ml_bi.model.remote.ApiService
import com.example.app19_jc_adm_emp_etl_ml_bi.model.remote.dto.ProductoDto
import com.example.app19_jc_adm_emp_etl_ml_bi.model.remote.dto.ProductoRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ProductoRepository(
    private val api: ApiService,
    private val dao: ProductoDao,
    private val compresor: ImagenCompresor
) {
    fun observarProductos(): Flow<List<ProductoEntity>> = dao.observarTodos()

    suspend fun buscarPorId(id: Int): ProductoEntity? = dao.buscarPorId(id)

    suspend fun refrescar(): Result<Unit> = runCatching {
        dao.guardarTodos(api.obtenerProductos().map { it.toEntity() })
    }

    // id == null → crear; id != null → actualizar. Devuelve el id (lo necesita la foto)
    suspend fun guardar(id: Int?, request: ProductoRequest): Result<Int> = runCatching {
        val dto = if (id == null) api.crearProducto(request)
        else api.actualizarProducto(id, request)
        dao.guardarTodos(listOf(dto.toEntity()))
        dto.id
    }

    // 1) achica la foto (en segundo plano)  2) la envía como multipart  3) guarda la nueva URL en Room
    suspend fun subirImagen(id: Int, foto: String): Result<Unit> = runCatching {
        val bytes = withContext(Dispatchers.IO) { compresor.comprimir(Uri.parse(foto)) }
        val parte = MultipartBody.Part.createFormData(
            name = "imagen",
            filename = "producto-$id.jpg",
            body = bytes.toRequestBody("image/jpeg".toMediaType())
        )
        dao.guardarTodos(listOf(api.subirImagenProducto(id, parte).toEntity()))
    }

    private fun ProductoDto.toEntity() = ProductoEntity(
        id = id,
        nombre = nombre,
        categoria = categoria,
        precio = precio,
        activo = activo,
        imagenUrl = imagenUrl
    )
}