package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LocalPhotoStorage
import com.example.data.UserProfile
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.SpaceMonoFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditSheet(
    profile: UserProfile,
    avatarVersion: Int,
    bannerVersion: Int,
    onPhotosChanged: (avatarChanged: Boolean, bannerChanged: Boolean) -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        career: String,
        semester: String,
        birthday: String,
        windowTitle: String,
        avatarIndex: Int
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extra = LocalNubeColors.current

    var name by remember { mutableStateOf(profile.displayName) }
    var career by remember { mutableStateOf(profile.career) }
    var semester by remember { mutableStateOf(profile.semester) }
    var birthday by remember { mutableStateOf(profile.birthday) }
    var photoError by remember { mutableStateOf<String?>(null) }

    val avatarFile = remember(avatarVersion) { LocalPhotoStorage.existingAvatarFile(context) }
    val bannerFile = remember(bannerVersion) { LocalPhotoStorage.existingBannerFile(context) }
    val avatarRequest = rememberLocalPhotoRequest(avatarFile, avatarVersion)
    val bannerRequest = rememberLocalPhotoRequest(bannerFile, bannerVersion)

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = LocalPhotoStorage.saveAvatar(context, uri)
                if (ok) {
                    photoError = null
                    onPhotosChanged(true, false)
                } else {
                    photoError = "No se pudo cargar esa imagen. Intenta con otra."
                }
            }
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = LocalPhotoStorage.saveBanner(context, uri)
                if (ok) {
                    photoError = null
                    onPhotosChanged(false, true)
                } else {
                    photoError = "No se pudo cargar ese banner. Intenta con otra imagen."
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Personalizar tarjeta de perfil",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Cambia tus fotos y datos personales.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FormLabel("Fotos de tu tarjeta")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Avatar Photo Picker Card
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(104.dp)
                ) {
                    Surface(
                        onClick = {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, extra.windowBorder),
                        color = extra.fieldTint,
                        modifier = Modifier
                            .size(width = 96.dp, height = 112.dp)
                            .testTag("pick_avatar_photo_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (avatarRequest != null) {
                                AsyncImage(
                                    model = avatarRequest,
                                    contentDescription = "Foto de perfil actual",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = "Subir foto de perfil",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Text(
                                        text = "Subir foto",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                    if (avatarFile != null) {
                        TextButton(
                            onClick = {
                                LocalPhotoStorage.clearAvatar(context)
                                onPhotosChanged(true, false)
                            }
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Quitar", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // Banner Photo Picker Card (displayed in Perfil)
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        onClick = {
                            bannerPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, extra.windowBorder),
                        color = extra.fieldTint,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                            .testTag("pick_banner_photo_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AsyncImage(
                                model = bannerRequest ?: R.drawable.img_study_banner,
                                contentDescription = "Banner de perfil",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Banner (Perfil)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                    if (bannerFile != null) {
                        TextButton(
                            onClick = {
                                LocalPhotoStorage.clearBanner(context)
                                onPhotosChanged(false, true)
                            }
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Restaurar banner", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            if (photoError != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = photoError ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            FormLabel("Nombre completo")
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(60) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    FormLabel("Grado / Sem.")
                    OutlinedTextField(
                        value = semester,
                        onValueChange = { semester = it.take(40) },
                        placeholder = { Text("Ej. 4° Sem") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_semester_input")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    FormLabel("Cumpleaños")
                    OutlinedTextField(
                        value = birthday,
                        onValueChange = { birthday = it.take(40) },
                        placeholder = { Text("Ej. 3 Abril") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_birthday_input")
                    )
                }
            }

            FormLabel("Carrera o nivel escolar")
            OutlinedTextField(
                value = career,
                onValueChange = { career = it.take(80) },
                placeholder = { Text("Ej. Diseño Digital") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(50.dp)
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = {
                        if (name.trim().isNotEmpty()) {
                            onSave(
                                name.trim(),
                                career.trim(),
                                semester.trim(),
                                birthday.trim(),
                                "Perfil",
                                profile.avatarIndex
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_profile_button")
                ) {
                    Text("Guardar cambios")
                }
            }
        }
    }
}
