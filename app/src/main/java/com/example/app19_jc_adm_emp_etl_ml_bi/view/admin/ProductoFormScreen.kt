package com.example.app19_jc_adm_emp_etl_ml_bi.view.admin

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.app19_jc_adm_emp_etl_ml_bi.viewmodel.admin.CATEGORIAS
import com.example.app19_jc_adm_emp_etl_ml_bi.viewmodel.admin.ProductoFormViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductoFormScreen(
    volver: () -> Unit,
    viewModel: ProductoFormViewModel = viewModel(factory = ProductoFormViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(estado.guardado) { if (estado.guardado) volver() }

    // ── Cámara: abre la app de cámara del teléfono (no necesita permiso CAMERA) ──
    // rememberSaveable: si el teléfono gira o Android cierra la pantalla, no se pierde la ruta
    var uriCamara by rememberSaveable { mutableStateOf<String?>(null) }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) uriCamara?.let(viewModel::onFotoElegida)
    }

    // ── Galería: selector de fotos de Android (no necesita permisos) ──
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.onFotoElegida(it.toString()) }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(if (estado.esNuevo) "Nuevo producto" else "Editar producto", style = MaterialTheme.typography.titleLarge)

        // ── Foto ──
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(120.dp).clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (estado.fotoVisible != null) {
                    AsyncImage(
                        model = estado.fotoVisible,
                        contentDescription = "Foto del producto",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text("Sin foto", style = MaterialTheme.typography.bodySmall)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = {
                    val uri = crearUriParaFoto(context)
                    uriCamara = uri.toString()
                    camara.launch(uri)
                }) { Text("Tomar foto") }
                OutlinedButton(onClick = {
                    galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Galería") }
                if (estado.fotoNueva != null) {
                    TextButton(onClick = viewModel::quitarFotoNueva) { Text("Quitar foto nueva") }
                }
            }
        }
        if (estado.fotoNueva != null) {
            Text("La foto se sube al pulsar Guardar", style = MaterialTheme.typography.bodySmall)
        }

        OutlinedTextField(
            value = estado.nombre,
            onValueChange = viewModel::onNombre,
            label = { Text("Nombre") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Categoría", style = MaterialTheme.typography.labelLarge)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CATEGORIAS.forEach { c ->
                FilterChip(
                    selected = estado.categoria == c,
                    onClick = { viewModel.onCategoria(c) },
                    label = { Text(c.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        OutlinedTextField(
            value = estado.precio,
            onValueChange = viewModel::onPrecio,
            label = { Text("Precio (S/)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Activo en el catálogo", Modifier.weight(1f))
            Switch(checked = estado.activo, onCheckedChange = viewModel::onActivo)
        }

        estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = viewModel::guardar,
            enabled = !estado.guardando,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            when {
                estado.subiendoFoto -> Text("Subiendo foto...")
                estado.guardando -> CircularProgressIndicator(strokeWidth = 2.dp)
                else -> Text("Guardar")
            }
        }
    }
}

// Archivo vacío donde la app de cámara escribirá la foto.
// FileProvider entrega una dirección content:// segura (Android no permite pasar file:// a otra app).
private fun crearUriParaFoto(context: Context): Uri {
    val carpeta = File(context.cacheDir, "fotos").apply { mkdirs() }
    val archivo = File(carpeta, "producto_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fotos", archivo)
}