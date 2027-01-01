package com.example.holamundokmp.network

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.holamundokmp.BackHeader
import com.example.holamundokmp.GreenDark
import com.example.holamundokmp.GreenLightBg
import com.example.holamundokmp.GreenPrimary
import com.example.holamundokmp.RedDanger
import com.example.holamundokmp.RedSoftBg
import com.example.holamundokmp.TextSecondary

/** Módulo 1: consulta (GET) y actualización (PUT) de publicaciones de JSONPlaceholder. */
@Composable
fun PostScreen(
    onBack: () -> Unit,
    viewModel: PostViewModel = viewModel { PostViewModel(PostsApi()) }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    Column(Modifier.fillMaxSize().background(Color.White)) {
        BackHeader("Publicaciones", onBack)

        Column(
            Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Consulta una publicación de JSONPlaceholder (ID del 1 al 100).", color = TextSecondary, fontSize = 14.sp)

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.idInput,
                    onValueChange = viewModel::onIdChange,
                    label = { Text("ID") },
                    enabled = !state.isLoading,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                RequestButton("Obtener", loading = state.inFlight == PostRequest.GET, enabled = !state.isLoading) {
                    focusManager.clearFocus()
                    viewModel.fetch()
                }
            }

            state.error?.let { ResultMessage(it, RedSoftBg, RedDanger) }
            state.success?.let { ResultMessage(it, GreenLightBg, GreenDark) }

            state.post?.let { post ->
                Text("Publicación #${post.id} · Usuario ${post.userId}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                OutlinedTextField(
                    value = state.title,
                    onValueChange = viewModel::onTitleChange,
                    label = { Text("Título (title)") },
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.body,
                    onValueChange = viewModel::onBodyChange,
                    label = { Text("Contenido (body)") },
                    enabled = !state.isLoading,
                    minLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (state.showsExample) {
                    Text(
                        "Texto de ejemplo. El servidor respondió con el relleno «${post.title}».",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                RequestButton(
                    "Actualizar",
                    loading = state.inFlight == PostRequest.PUT,
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    focusManager.clearFocus()
                    viewModel.update()
                }
            }
        }
    }
}

@Composable
private fun RequestButton(
    label: String,
    loading: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(50.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(18.dp), color = GreenPrimary, strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ResultMessage(text: String, background: Color, textColor: Color) {
    Text(
        text,
        color = textColor,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.fillMaxWidth().background(background, RoundedCornerShape(10.dp)).padding(12.dp)
    )
}
