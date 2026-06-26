package com.example.listasmart.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.listasmart.R
import com.example.listasmart.data.ApiCatalogRepository
import com.example.listasmart.data.CatalogSource
import com.example.listasmart.data.ProductSummary
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.launch

class ScannerActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var permissionContainer: View
    private lateinit var torchIcon: ImageView

    private var camera: Camera? = null
    private var torchOn = false
    private var lensFacing = CameraSelector.LENS_FACING_BACK

    private var barcodeHandled = false

    private val catalog: CatalogSource = ApiCatalogRepository()

    private val barcodeScanner by lazy {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E,
                    Barcode.FORMAT_CODE_128,
                    Barcode.FORMAT_QR_CODE,
                )
                .build(),
        )
    }

    private val requestPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                permissionContainer.visibility = View.GONE
                startCamera()
            } else {
                permissionContainer.visibility = View.VISIBLE
            }
        }

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) scanFromImage(uri)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scanner)

        previewView = findViewById(R.id.preview_view)
        permissionContainer = findViewById(R.id.container_permission)
        torchIcon = findViewById(R.id.icon_torch)

        findViewById<View>(R.id.button_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        findViewById<View>(R.id.button_torch).setOnClickListener { toggleTorch() }
        findViewById<View>(R.id.button_gallery).setOnClickListener { pickImage.launch("image/*") }
        findViewById<View>(R.id.button_flip).setOnClickListener { flipCamera() }
        findViewById<View>(R.id.button_grant_permission).setOnClickListener {
            requestPermission.launch(Manifest.permission.CAMERA)
        }

        ensureCameraPermission()
    }

    override fun onResume() {
        super.onResume()
        barcodeHandled = false
    }

    private fun ensureCameraPermission() {
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) startCamera() else requestPermission.launch(Manifest.permission.CAMERA)
    }

    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                val preview = androidx.camera.core.Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                analysis.setAnalyzer(ContextCompat.getMainExecutor(this), ::analyzeFrame)

                provider.unbindAll()
                camera = provider.bindToLifecycle(
                    this,
                    CameraSelector.Builder().requireLensFacing(lensFacing).build(),
                    preview,
                    analysis,
                )
            } catch (e: Exception) {
                showError(R.string.scanner_error)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    @androidx.camera.core.ExperimentalGetImage
    private fun analyzeFrame(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null || barcodeHandled) {
            imageProxy.close()
            return
        }
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        barcodeScanner.process(image)
            .addOnSuccessListener { barcodes ->
                val value = barcodes.firstOrNull()?.rawValue
                if (!value.isNullOrBlank() && !barcodeHandled) {
                    barcodeHandled = true
                    onBarcodeDetected(value)
                }
            }
            .addOnCompleteListener { imageProxy.close() }
    }

    private fun scanFromImage(uri: Uri) {
        try {
            val image = InputImage.fromFilePath(this, uri)
            barcodeScanner.process(image)
                .addOnSuccessListener { barcodes ->
                    val value = barcodes.firstOrNull()?.rawValue
                    if (!value.isNullOrBlank()) {
                        onBarcodeDetected(value)
                    } else {
                        showError(R.string.scanner_no_barcode_in_image)
                    }
                }
        } catch (e: Exception) {
            showError(R.string.scanner_no_barcode_in_image)
        }
    }

    private fun toggleTorch() {
        val cam = camera ?: return
        if (!cam.cameraInfo.hasFlashUnit()) return
        torchOn = !torchOn
        cam.cameraControl.enableTorch(torchOn)
        torchIcon.setColorFilter(
            ContextCompat.getColor(this, if (torchOn) R.color.brand_orange else R.color.neutral_text),
        )
    }

    private fun flipCamera() {
        lensFacing =
            if (lensFacing == CameraSelector.LENS_FACING_BACK) CameraSelector.LENS_FACING_FRONT
            else CameraSelector.LENS_FACING_BACK
        torchOn = false
        startCamera()
    }

    private fun onBarcodeDetected(barcode: String) {
        lifecycleScope.launch {
            runCatching { catalog.productByBarcode(barcode) }
                .onSuccess { summary -> openResult(barcode, summary) }
                .onFailure {
                    showError(R.string.scanner_error)
                    barcodeHandled = false
                }
        }
    }

    private fun openResult(barcode: String, summary: ProductSummary?) {
        startActivity(
            Intent(this, ScanResultActivity::class.java)
                .putExtra(ScanResultActivity.EXTRA_BARCODE, barcode)
                .putExtra(ScanResultActivity.EXTRA_PRODUCT_NAME, summary?.product?.name)
                .putExtra(ScanResultActivity.EXTRA_PRODUCT_BRAND, summary?.product?.brand)
                .putExtra(ScanResultActivity.EXTRA_PRODUCT_API_ID, summary?.product?.apiId)
                .putExtra(ScanResultActivity.EXTRA_PRODUCT_IMAGE, summary?.product?.imageUrl),
        )
    }
}
