package com.example.dobrodel.presentation.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Vibrator
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.lifecycle.lifecycleScope
import com.example.dobrodel.domain.use_case.NewUserUseCase
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.DobroDelTheme
import com.example.dobrodel.presentation.ui.theme.Montserrat
import com.example.dobrodel.presentation.ui.theme.Stolzl
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import com.google.zxing.BinaryBitmap
import com.google.zxing.NotFoundException
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import javax.inject.Inject

@AndroidEntryPoint
class QrScannerActivity : ComponentActivity() {
    @Inject
    lateinit var newUserUseCase: NewUserUseCase
    private var projectId: Int = -1
    private var vibrator: Vibrator? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        projectId = intent.getIntExtra("PROJECT_ID", -1).takeIf { it != -1 } ?: run {
            finish()
            return
        }
        vibrator = getSystemService()

        setContent {
            DobroDelTheme {
                QrScannerScreen(
                    onBack = { finish() },
                    onCodeScanned = { handleScannedCode(it) },
                    mainHandler = mainHandler
                )
            }
        }
    }

    private fun handleScannedCode(code: String) {
        lifecycleScope.launch {
            try {
                val result = newUserUseCase.verifyRegistration(code, projectId)
                println(result)
                when {
                    result.contains("уже подтверждена") -> showResult(result, true, 3000)
                    result.contains("не найдена") -> showResult(result, true, 2000)
                    result.contains("подтверждена") -> showResult(result, false, 1000)
                    else -> showResult("Неизвестная ошибка", true, 2000)
                }
            } catch (e: Exception) {
                when {
                    e.toString().contains("уже подтверждена") -> showResult(
                        "Регистрация уже подтверждена",
                        true,
                        3000
                    )

                    e.toString().contains("не найдена") -> showResult(
                        "Регистрация не найдена",
                        true,
                        2000
                    )

                    e.toString().contains("подтверждена") -> showResult(
                        "Регистрация подтверждена",
                        false,
                        1000
                    )

                    else -> showResult("Неизвестная ошибка", true, 2000)
                }
            }
        }
    }

    private fun showResult(message: String, isError: Boolean, delayMillis: Long = 0) {
        mainHandler.post {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

            when {
                isError -> vibrator?.vibrate(longArrayOf(0, 200, 100, 200), -1)
                else -> vibrator?.vibrate(50)
            }

            if (delayMillis > 0) {
                lifecycleScope.launch {
                    delay(delayMillis)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScannerScreen(
    onBack: () -> Unit,
    onCodeScanned: (String) -> Unit,
    mainHandler: Handler
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var torchEnabled by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var isScanningPaused by remember { mutableStateOf(false) }
    var showManualInput by remember { mutableStateOf(false) }
    var manualCode by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    val cameraController = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_ANALYSIS)

        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) onBack()
    }

    val analyzer = remember {
        createQrAnalyzer(
            onCodeFound = { code ->
                if (!isProcessing && !isScanningPaused) {
                    isProcessing = true
                    mainHandler.post {
                        onCodeScanned(code)
                        isProcessing = false
                        isScanningPaused = true
                        cameraController.clearImageAnalysisAnalyzer()
                    }
                }
            }
        )
    }

    LaunchedEffect(isScanningPaused) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) return@LaunchedEffect

        if (!isScanningPaused) {
            cameraController.setImageAnalysisAnalyzer(
                Executors.newSingleThreadExecutor(),
                analyzer
            )
            cameraController.bindToLifecycle(lifecycleOwner)
        } else {
            cameraController.clearImageAnalysisAnalyzer()
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(torchEnabled) {
        cameraController.enableTorch(torchEnabled)
    }

    LaunchedEffect(showManualInput) {
        if (showManualInput) {
            cameraController.clearImageAnalysisAnalyzer()
            cameraController.unbind()
        } else {
            if (!isScanningPaused) {
                cameraController.setImageAnalysisAnalyzer(
                    Executors.newSingleThreadExecutor(),
                    analyzer
                )
                cameraController.bindToLifecycle(lifecycleOwner)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Сканирование QR-кодов",
                        fontFamily = Stolzl,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            null,
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VioletBlue
                ),
                actions = {

                    IconButton(
                        onClick = { torchEnabled = !torchEnabled },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            if (torchEnabled) Icons.Default.FlashOn
                            else Icons.Default.FlashOff,
                            "Фонарик",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (!showManualInput) {
                CameraPreview(cameraController)
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (isScanningPaused) {
                            isScanningPaused = false
                        }
                    }
            ) {
                if (!showManualInput) {
                    ViewfinderOverlay(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .aspectRatio(1f)
                            .padding(32.dp),
                        isProcessing = isScanningPaused || isProcessing
                    )
                }

                if (isScanningPaused) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.7f))
                            .clickable { isScanningPaused = false },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            "Нажмите для продолжения сканирования",
                            color = Color.White,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            Button(
                onClick = { showManualInput = true },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Brilliant,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Ввести вручную",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Диалог ручного ввода
            if (showManualInput) {
                AlertDialog(
                    onDismissRequest = {
                        showManualInput = false
                        manualCode = ""
                    },
                    title = {
                        Text(
                            text = "Ввод кода вручную",
                            fontFamily = Stolzl,
                            color = VioletBlue
                        )
                    },
                    text = {
                        OutlinedTextField(
                            value = manualCode,
                            onValueChange = { manualCode = it },
                            label = {
                                Text(
                                    text = "Введите код",
                                    fontFamily = Montserrat
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    if (manualCode.isNotBlank()) {
                                        onCodeScanned(manualCode)
                                        showManualInput = false
                                    }
                                }
                            )
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                if (manualCode.isNotBlank()) {
                                    onCodeScanned(manualCode)
                                    showManualInput = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VioletBlue,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Подтвердить")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showManualInput = false
                                manualCode = ""
                            }
                        ) {
                            Text(
                                text = "Отмена",
                                color = VioletBlue
                            )
                        }
                    },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                )

                LaunchedEffect(Unit) {
                    focusRequester.requestFocus()
                }
            }
        }
    }
}

@Composable
private fun ViewfinderOverlay(
    modifier: Modifier = Modifier,
    isProcessing: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition()
    val animatedProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1000
                0.8f at 0 with LinearEasing
                1.2f at 500 with LinearEasing
                0.8f at 1000 with LinearEasing
            }
        )
    )

    Canvas(modifier = modifier) {
        val borderWidth = 4.dp.toPx()
        val cornerSize = 32.dp.toPx()
        val color = if (isProcessing) Color.Red else Brilliant

        drawPath(
            path = Path().apply {
                moveTo(0f, cornerSize)
                lineTo(0f, 0f)
                lineTo(cornerSize, 0f)

                moveTo(size.width - cornerSize, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, cornerSize)

                moveTo(size.width, size.height - cornerSize)
                lineTo(size.width, size.height)
                lineTo(size.width - cornerSize, size.height)

                moveTo(cornerSize, size.height)
                lineTo(0f, size.height)
                lineTo(0f, size.height - cornerSize)
            },
            color = color,
            style = Stroke(width = borderWidth * pulseProgress)
        )

        if (!isProcessing) {
            drawLine(
                color = color.copy(alpha = 0.5f),
                start = Offset(0f, size.height * animatedProgress),
                end = Offset(size.width, size.height * animatedProgress),
                strokeWidth = 2.dp.toPx()
            )
        }

        val dotRadius = 4.dp.toPx()
        listOf(
            Offset(cornerSize / 2, cornerSize / 2),
            Offset(size.width - cornerSize / 2, cornerSize / 2),
            Offset(size.width - cornerSize / 2, size.height - cornerSize / 2),
            Offset(cornerSize / 2, size.height - cornerSize / 2)
        ).forEach { offset ->
            drawCircle(
                color = color,
                radius = dotRadius,
                center = offset
            )
        }
    }
}

@Composable
private fun CameraPreview(controller: CameraController) {
    AndroidView(
        factory = { context ->
            PreviewView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                scaleType = PreviewView.ScaleType.FIT_CENTER
                this.controller = controller
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun createQrAnalyzer(
    onCodeFound: (String) -> Unit
): ImageAnalysis.Analyzer = ImageAnalysis.Analyzer { imageProxy ->
    try {
        val image = imageProxy.image ?: return@Analyzer
        val buffer = image.planes[0].buffer
        val data = ByteArray(buffer.remaining()).also { buffer.get(it) }
        val source = PlanarYUVLuminanceSource(
            data,
            image.width,
            image.height,
            0,
            0,
            image.width,
            image.height,
            false
        )

        val reader = QRCodeReader()
        val result = reader.decode(BinaryBitmap(HybridBinarizer(source)))
        Handler(Looper.getMainLooper()).post { onCodeFound(result.text) }
    } catch (_: NotFoundException) {
    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        imageProxy.close()
    }
}