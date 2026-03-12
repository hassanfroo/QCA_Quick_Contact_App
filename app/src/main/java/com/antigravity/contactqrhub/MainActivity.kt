package com.antigravity.contactqrhub

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.ContactPhone
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.antigravity.contactqrhub.ui.theme.ContactQRHubTheme
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ContactQRHubTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ContactQrHubApp()
                }
            }
        }
    }
}

private enum class QrPanel {
    CONTACT,
    LINKEDIN,
    WHATSAPP
}

private data class ContactDraft(
    val fullName: String = "",
    val jobTitle: String = "",
    val company: String = "",
    val privatePhone: String = "",
    val workPhone: String = "",
    val privateEmail: String = "",
    val workEmail: String = "",
    val website: String = "",
    val linkedinUrl: String = "",
    val address: String = ""
)

private class QrStorage(context: Context) {
    private val prefs = context.getSharedPreferences("saved_qr_store", Context.MODE_PRIVATE)
    private val appContext = context.applicationContext
    fun loadContact(): ContactDraft = ContactDraft(
        fullName = prefs.getString("contact_fullName", "") ?: "",
        jobTitle = prefs.getString("contact_jobTitle", "") ?: "",
        company = prefs.getString("contact_company", "") ?: "",
        privatePhone = prefs.getString("contact_privatePhone", "") ?: "",
        workPhone = prefs.getString("contact_workPhone", "") ?: "",
        privateEmail = prefs.getString("contact_privateEmail", "") ?: "",
        workEmail = prefs.getString("contact_workEmail", "") ?: "",
        website = prefs.getString("contact_website", "") ?: "",
        linkedinUrl = prefs.getString("contact_linkedinUrl", "") ?: "",
        address = prefs.getString("contact_address", "") ?: ""
    )

    fun saveContact(draft: ContactDraft) {
        prefs.edit()
            .putString("contact_fullName", draft.fullName)
            .putString("contact_jobTitle", draft.jobTitle)
            .putString("contact_company", draft.company)
            .putString("contact_privatePhone", draft.privatePhone)
            .putString("contact_workPhone", draft.workPhone)
            .putString("contact_privateEmail", draft.privateEmail)
            .putString("contact_workEmail", draft.workEmail)
            .putString("contact_website", draft.website)
            .putString("contact_linkedinUrl", draft.linkedinUrl)
            .putString("contact_address", draft.address)
            .apply()
    }

    fun loadLinkedinContent(): String = prefs.getString("linkedin_content", "") ?: ""

    fun saveLinkedinContent(content: String) {
        prefs.edit().putString("linkedin_content", content).apply()
    }

    fun loadWhatsappContent(): String = prefs.getString("whatsapp_content", "") ?: ""

    fun saveWhatsappContent(content: String) {
        prefs.edit().putString("whatsapp_content", content).apply()
    }

    fun decodeQrContent(source: Uri): String? = decodeQrFromUri(appContext, source)
}

@Composable
private fun ContactQrHubApp() {
    val context = LocalContext.current
    val storage = remember { QrStorage(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedPanel by rememberSaveable { mutableStateOf(QrPanel.CONTACT) }
    var editorOpen by rememberSaveable { mutableStateOf(false) }

    var savedContact by rememberSaveable(stateSaver = ContactDraftSaver) { mutableStateOf(storage.loadContact()) }
    var draftContact by rememberSaveable(stateSaver = ContactDraftSaver) { mutableStateOf(savedContact) }

    var savedLinkedinContent by rememberSaveable { mutableStateOf(storage.loadLinkedinContent()) }
    var draftLinkedinContent by rememberSaveable { mutableStateOf(savedLinkedinContent) }

    var savedWhatsappContent by rememberSaveable { mutableStateOf(storage.loadWhatsappContent()) }
    var draftWhatsappContent by rememberSaveable { mutableStateOf(savedWhatsappContent) }

    val linkedinPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val decodedContent = storage.decodeQrContent(uri)
            if (decodedContent != null) {
                draftLinkedinContent = decodedContent
                savedLinkedinContent = decodedContent
                storage.saveLinkedinContent(decodedContent)
                editorOpen = false
                scope.launch { snackbarHostState.showSnackbar("LinkedIn QR saved.") }
            } else {
                scope.launch { snackbarHostState.showSnackbar("LinkedIn QR could not be read from that image.") }
            }
        }
    }

    val whatsappPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val decodedContent = storage.decodeQrContent(uri)
            if (decodedContent != null) {
                draftWhatsappContent = decodedContent
                savedWhatsappContent = decodedContent
                storage.saveWhatsappContent(decodedContent)
                editorOpen = false
                scope.launch { snackbarHostState.showSnackbar("WhatsApp QR saved.") }
            } else {
                scope.launch { snackbarHostState.showSnackbar("WhatsApp QR could not be read from that image.") }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Contact QR Hub",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap an icon to show its saved QR code. This screen only shows the saved QR or a placeholder.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TopIconButton(
                            modifier = Modifier.weight(1f),
                            title = "Contact",
                            icon = Icons.Outlined.ContactPhone,
                            selected = selectedPanel == QrPanel.CONTACT,
                            onClick = { selectedPanel = QrPanel.CONTACT }
                        )
                        TopIconButton(
                            modifier = Modifier.weight(1f),
                            title = "LinkedIn",
                            icon = Icons.Outlined.WorkOutline,
                            selected = selectedPanel == QrPanel.LINKEDIN,
                            onClick = { selectedPanel = QrPanel.LINKEDIN }
                        )
                        TopIconButton(
                            modifier = Modifier.weight(1f),
                            title = "WhatsApp",
                            icon = Icons.AutoMirrored.Outlined.Chat,
                            selected = selectedPanel == QrPanel.WHATSAPP,
                            onClick = { selectedPanel = QrPanel.WHATSAPP }
                        )
                    }
                }

                item {
                    SavedQrCard(
                        selectedPanel = selectedPanel,
                        savedContact = savedContact,
                        savedLinkedinContent = savedLinkedinContent,
                        savedWhatsappContent = savedWhatsappContent
                    )
                }
            }

            TextButton(
                onClick = {
                    when (selectedPanel) {
                        QrPanel.CONTACT -> draftContact = savedContact
                        QrPanel.LINKEDIN -> draftLinkedinContent = savedLinkedinContent
                        QrPanel.WHATSAPP -> draftWhatsappContent = savedWhatsappContent
                    }
                    editorOpen = true
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 20.dp)
            ) {
                Text(
                    text = when (selectedPanel) {
                        QrPanel.CONTACT -> "Create or replace contact QR"
                        QrPanel.LINKEDIN -> "Upload or replace LinkedIn QR"
                        QrPanel.WHATSAPP -> "Upload or replace WhatsApp QR"
                    }
                )
            }
        }
    }

    if (editorOpen) {
        EditorWindow(
            selectedPanel = selectedPanel,
            draftContact = draftContact,
            onDraftContactChange = { draftContact = it },
            draftLinkedinContent = draftLinkedinContent,
            draftWhatsappContent = draftWhatsappContent,
            onClose = { editorOpen = false },
            onContactSave = {
                savedContact = draftContact
                storage.saveContact(draftContact)
                editorOpen = false
                scope.launch { snackbarHostState.showSnackbar("Contact QR saved and locked in.") }
            },
            onLinkedinPick = {
                linkedinPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onWhatsappPick = {
                whatsappPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onLinkedinSave = {
                savedLinkedinContent = draftLinkedinContent
                storage.saveLinkedinContent(draftLinkedinContent)
                editorOpen = false
                scope.launch { snackbarHostState.showSnackbar("LinkedIn QR saved and locked in.") }
            },
            onWhatsappSave = {
                savedWhatsappContent = draftWhatsappContent
                storage.saveWhatsappContent(draftWhatsappContent)
                editorOpen = false
                scope.launch { snackbarHostState.showSnackbar("WhatsApp QR saved and locked in.") }
            },
            onMissingApp = { appName ->
                scope.launch { snackbarHostState.showSnackbar("$appName is not installed on this device.") }
            }
        )
    }
}

private val ContactDraftSaver = androidx.compose.runtime.saveable.listSaver<ContactDraft, String>(
    save = {
        listOf(
            it.fullName,
            it.jobTitle,
            it.company,
            it.privatePhone,
            it.workPhone,
            it.privateEmail,
            it.workEmail,
            it.website,
            it.linkedinUrl,
            it.address
        )
    },
    restore = {
        ContactDraft(
            fullName = it.getOrElse(0) { "" },
            jobTitle = it.getOrElse(1) { "" },
            company = it.getOrElse(2) { "" },
            privatePhone = it.getOrElse(3) { "" },
            workPhone = it.getOrElse(4) { "" },
            privateEmail = it.getOrElse(5) { "" },
            workEmail = it.getOrElse(6) { "" },
            website = it.getOrElse(7) { "" },
            linkedinUrl = it.getOrElse(8) { "" },
            address = it.getOrElse(9) { "" }
        )
    }
)

@Composable
private fun TopIconButton(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SavedQrCard(
    selectedPanel: QrPanel,
    savedContact: ContactDraft,
    savedLinkedinContent: String,
    savedWhatsappContent: String
) {
    val savedContactQr = remember(savedContact) {
        if (isContactDraftEmpty(savedContact)) {
            null
        } else {
            generateQrBitmap(buildVCard(savedContact), 900)
        }
    }
    val savedLinkedinQr = remember(savedLinkedinContent) {
        savedLinkedinContent.takeIf { it.isNotBlank() }?.let { generateQrBitmap(it, 900) }
    }
    val savedWhatsappQr = remember(savedWhatsappContent) {
        savedWhatsappContent.takeIf { it.isNotBlank() }?.let { generateQrBitmap(it, 900) }
    }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = when (selectedPanel) {
                    QrPanel.CONTACT -> "Phone Contact QR"
                    QrPanel.LINKEDIN -> "LinkedIn QR"
                    QrPanel.WHATSAPP -> "WhatsApp QR"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            when (selectedPanel) {
                QrPanel.CONTACT -> {
                    if (savedContactQr == null) {
                        EmptyQrState("No saved contact QR", "Use the link at the bottom to create and save one.")
                    } else {
                        Image(
                            bitmap = savedContactQr.asImageBitmap(),
                            contentDescription = "Saved contact QR",
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)),
                            contentScale = ContentScale.FillWidth
                        )
                    }
                }
                QrPanel.LINKEDIN -> {
                    if (savedLinkedinQr == null) {
                        EmptyQrState("No saved LinkedIn QR", "Use the link at the bottom to upload and save one.")
                    } else {
                        Image(
                            bitmap = savedLinkedinQr.asImageBitmap(),
                            contentDescription = "Saved LinkedIn QR",
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)),
                            contentScale = ContentScale.FillWidth
                        )
                    }
                }
                QrPanel.WHATSAPP -> {
                    if (savedWhatsappQr == null) {
                        EmptyQrState("No saved WhatsApp QR", "Use the link at the bottom to upload and save one.")
                    } else {
                        Image(
                            bitmap = savedWhatsappQr.asImageBitmap(),
                            contentDescription = "Saved WhatsApp QR",
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)),
                            contentScale = ContentScale.FillWidth
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorWindow(
    selectedPanel: QrPanel,
    draftContact: ContactDraft,
    onDraftContactChange: (ContactDraft) -> Unit,
    draftLinkedinContent: String,
    draftWhatsappContent: String,
    onClose: () -> Unit,
    onContactSave: () -> Unit,
    onLinkedinPick: () -> Unit,
    onWhatsappPick: () -> Unit,
    onLinkedinSave: () -> Unit,
    onWhatsappSave: () -> Unit,
    onMissingApp: (String) -> Unit
) {
    val saveEnabled = when (selectedPanel) {
        QrPanel.CONTACT -> !isContactDraftEmpty(draftContact)
        QrPanel.LINKEDIN -> false
        QrPanel.WHATSAPP -> false
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Scaffold(
                bottomBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background)
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClose,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                when (selectedPanel) {
                                    QrPanel.CONTACT -> onContactSave()
                                    QrPanel.LINKEDIN -> onLinkedinSave()
                                    QrPanel.WHATSAPP -> onWhatsappSave()
                                }
                            },
                            enabled = saveEnabled,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Save QR")
                        }
                    }
                }
            ) { innerPadding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onClose) {
                                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Close editor")
                            }
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = when (selectedPanel) {
                                    QrPanel.CONTACT -> "Create Contact QR"
                                    QrPanel.LINKEDIN -> "Set LinkedIn QR"
                                    QrPanel.WHATSAPP -> "Set WhatsApp QR"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    item {
                        when (selectedPanel) {
                            QrPanel.CONTACT -> ContactEditorPanel(
                                draft = draftContact,
                                onDraftChange = onDraftContactChange,
                                onSave = onContactSave
                            )
                            QrPanel.LINKEDIN -> ImportedQrEditorPanel(
                                title = "LinkedIn QR",
                                description = "Upload your LinkedIn QR image here. The app will read the QR and recreate it before saving.",
                                packageName = "com.linkedin.android",
                                appName = "LinkedIn",
                                draftQrContent = draftLinkedinContent,
                                onPickImage = onLinkedinPick,
                                onMissingApp = { onMissingApp("LinkedIn") }
                            )
                            QrPanel.WHATSAPP -> ImportedQrEditorPanel(
                                title = "WhatsApp QR",
                                description = "Upload your WhatsApp QR image here. The app will read the QR and recreate it before saving.",
                                packageName = "com.whatsapp",
                                appName = "WhatsApp",
                                draftQrContent = draftWhatsappContent,
                                onPickImage = onWhatsappPick,
                                onMissingApp = { onMissingApp("WhatsApp") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactEditorPanel(
    draft: ContactDraft,
    onDraftChange: (ContactDraft) -> Unit,
    onSave: () -> Unit
) {
    val draftQr = remember(draft) {
        if (isContactDraftEmpty(draft)) {
            null
        } else {
            generateQrBitmap(buildVCard(draft), 900)
        }
    }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Fill In Contact", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Generate the contact QR here, then save it to keep it until you replace it.", color = MaterialTheme.colorScheme.onSurfaceVariant)

            LabeledField(draft.fullName, { onDraftChange(draft.copy(fullName = it)) }, "Full name", Icons.Outlined.PersonOutline)
            LabeledField(draft.jobTitle, { onDraftChange(draft.copy(jobTitle = it)) }, "Job title", Icons.Outlined.WorkOutline)
            LabeledField(draft.company, { onDraftChange(draft.copy(company = it)) }, "Company", Icons.Outlined.WorkOutline)
            LabeledField(draft.privatePhone, { onDraftChange(draft.copy(privatePhone = it)) }, "Private phone", Icons.Outlined.PhoneAndroid, KeyboardType.Phone)
            LabeledField(draft.workPhone, { onDraftChange(draft.copy(workPhone = it)) }, "Work phone", Icons.Outlined.PhoneAndroid, KeyboardType.Phone)
            LabeledField(draft.privateEmail, { onDraftChange(draft.copy(privateEmail = it)) }, "Private email", Icons.Outlined.MailOutline, KeyboardType.Email)
            LabeledField(draft.workEmail, { onDraftChange(draft.copy(workEmail = it)) }, "Work email", Icons.Outlined.MailOutline, KeyboardType.Email)
            LabeledField(draft.website, { onDraftChange(draft.copy(website = it)) }, "Website", Icons.Outlined.Language)
            LabeledField(draft.linkedinUrl, { onDraftChange(draft.copy(linkedinUrl = it)) }, "LinkedIn URL", Icons.Outlined.WorkOutline)
            OutlinedTextField(
                value = draft.address,
                onValueChange = { onDraftChange(draft.copy(address = it)) },
                label = { Text("Address") },
                leadingIcon = { Icon(Icons.Outlined.ContactPhone, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            HorizontalDivider()

            if (draftQr == null) {
                EmptyQrState("Draft QR preview", "Add at least a name, phone, or email to generate the QR preview.")
            } else {
                Image(
                    bitmap = draftQr.asImageBitmap(),
                    contentDescription = "Draft contact QR",
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)),
                    contentScale = ContentScale.FillWidth
                )
            }

            Button(
                onClick = onSave,
                enabled = !isContactDraftEmpty(draft),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Save, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Save Contact QR")
            }
        }
    }
}

@Composable
private fun ImportedQrEditorPanel(
    title: String,
    description: String,
    packageName: String,
    appName: String,
    draftQrContent: String,
    onPickImage: () -> Unit,
    onMissingApp: () -> Unit
) {
    val context = LocalContext.current
    val draftQrBitmap = remember(draftQrContent) {
        draftQrContent.takeIf { it.isNotBlank() }?.let { generateQrBitmap(it, 900) }
    }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Fill In $title", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)

            OutlinedButton(onClick = onPickImage) {
                Icon(Icons.Outlined.Image, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Upload QR Image")
            }

            if (draftQrBitmap == null) {
                EmptyQrState("No draft QR yet", "Upload an image containing a QR code. The app will decode it and recreate the QR for saving.")
            } else {
                Image(
                    bitmap = draftQrBitmap.asImageBitmap(),
                    contentDescription = "$title draft QR",
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)),
                    contentScale = ContentScale.FillWidth
                )
            }

            TextButton(
                onClick = {
                    launchPackageOrNull(context, packageName)?.let(context::startActivity) ?: onMissingApp()
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(Icons.Outlined.OpenInNew, contentDescription = null)
                Spacer(modifier = Modifier.size(6.dp))
                Text("Open $appName")
            }
        }
    }
}

@Composable
private fun EmptyQrState(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.QrCode2,
            contentDescription = null,
            modifier = Modifier.size(42.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LabeledField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(leadingIcon, contentDescription = null) },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true
    )
}

private fun launchPackageOrNull(context: Context, packageName: String): Intent? {
    return context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}

private fun buildVCard(draft: ContactDraft): String {
    val lines = buildList {
        add("BEGIN:VCARD")
        add("VERSION:3.0")
        if (draft.fullName.isNotBlank()) add("FN:${escapeVCard(draft.fullName)}")
        if (draft.company.isNotBlank()) add("ORG:${escapeVCard(draft.company)}")
        if (draft.jobTitle.isNotBlank()) add("TITLE:${escapeVCard(draft.jobTitle)}")
        if (draft.privatePhone.isNotBlank()) add("TEL;TYPE=CELL,HOME:${escapeVCard(draft.privatePhone)}")
        if (draft.workPhone.isNotBlank()) add("TEL;TYPE=WORK:${escapeVCard(draft.workPhone)}")
        if (draft.privateEmail.isNotBlank()) add("EMAIL;TYPE=HOME:${escapeVCard(draft.privateEmail)}")
        if (draft.workEmail.isNotBlank()) add("EMAIL;TYPE=WORK:${escapeVCard(draft.workEmail)}")
        if (draft.website.isNotBlank()) add("URL:${escapeVCard(draft.website)}")
        if (draft.linkedinUrl.isNotBlank()) add("URL:${escapeVCard(draft.linkedinUrl)}")
        if (draft.address.isNotBlank()) add("ADR:;;${escapeVCard(draft.address)};;;;")
        add("END:VCARD")
    }

    return lines.joinToString(separator = "\n")
}

private fun escapeVCard(value: String): String {
    return value
        .replace("\\", "\\\\")
        .replace(";", "\\;")
        .replace(",", "\\,")
        .replace("\n", "\\n")
}

private fun isContactDraftEmpty(draft: ContactDraft): Boolean {
    return draft.fullName.isBlank() &&
        draft.jobTitle.isBlank() &&
        draft.company.isBlank() &&
        draft.privatePhone.isBlank() &&
        draft.workPhone.isBlank() &&
        draft.privateEmail.isBlank() &&
        draft.workEmail.isBlank() &&
        draft.website.isBlank() &&
        draft.linkedinUrl.isBlank() &&
        draft.address.isBlank()
}

private fun decodeQrFromUri(context: Context, source: Uri): String? {
    val bitmap = context.contentResolver.openInputStream(source)?.use(BitmapFactory::decodeStream) ?: return null
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    val sourcePixels = RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
    val binaryBitmap = com.google.zxing.BinaryBitmap(HybridBinarizer(sourcePixels))

    return runCatching {
        MultiFormatReader().decode(binaryBitmap).text
    }.getOrNull()
}

private fun generateQrBitmap(content: String, size: Int): Bitmap {
    val hints = mapOf(EncodeHintType.MARGIN to 1)
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)

    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
        }
    }

    return bitmap
}
