package com.example.medical.shared.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.example.medical.util.ImageUtils
import com.google.android.material.snackbar.Snackbar
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Clase utilitaria para gestionar la selección de imágenes desde cámara o galería.
 */
class ImagePickerHelper(
    private val fragment: Fragment,
    private val onImagePicked: (Uri) -> Unit
) {
    private var tempCameraUri: Uri? = null

    // Launcher para seleccionar de la galería
    private val galleryLauncher = fragment.registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { handleImageResult(it) }
    }

    // Launcher para tomar foto con la cámara
    private val cameraLauncher = fragment.registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            tempCameraUri?.let { handleImageResult(it) }
        }
    }

    // Launcher para solicitud de permisos
    private val permissionLauncher = fragment.registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            openCamera()
        } else {
            Snackbar.make(fragment.requireView(), "Permiso de cámara necesario", Snackbar.LENGTH_LONG).show()
        }
    }

    /**
     * Muestra el diálogo para elegir entre Cámara o Galería
     */
    fun showImagePickerDialog() {
        val options = arrayOf("Cámara", "Galería")
        AlertDialog.Builder(fragment.requireContext())
            .setTitle("Seleccionar foto")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermissionAndOpen()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun checkCameraPermissionAndOpen() {
        when {
            ContextCompat.checkSelfPermission(
                fragment.requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            else -> {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun openGallery() {
        galleryLauncher.launch("image/*")
    }

    private fun openCamera() {
        val photoFile: File? = try {
            createImageFile()
        } catch (ex: Exception) {
            null
        }
        
        photoFile?.also {
            val photoURI: Uri = FileProvider.getUriForFile(
                fragment.requireContext(),
                "com.example.medical.fileprovider",
                it
            )
            tempCameraUri = photoURI
            cameraLauncher.launch(photoURI)
        }
    }

    private fun createImageFile(): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = fragment.requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

    private fun handleImageResult(uri: Uri) {
        // Comprimir imagen a máximo 500KB usando la utilidad existente
        val compressedUri = ImageUtils.compressImage(fragment.requireContext(), uri)
        compressedUri?.let { onImagePicked(it) }
    }
}
