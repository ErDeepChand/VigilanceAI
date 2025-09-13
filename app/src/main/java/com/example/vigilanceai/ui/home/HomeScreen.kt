package com.example.vigilanceai.ui.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.vigilanceai.R
import com.example.vigilanceai.ui.view.OverlayView
import com.example.vigilanceai.viewmodel.MainViewModel

@Composable fun HomeScreen(
    navController : NavController,
    viewModel : MainViewModel = hiltViewModel(),
) {
    var showPermissionDeniedDialog by remember { mutableStateOf(false) }
    val requestPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted : Boolean ->
            if (isGranted) {
                viewModel.onPermissionGranted()
                showPermissionDeniedDialog = false
            } else {
                showPermissionDeniedDialog = true
            }
        }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context,
                                              Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            viewModel.onPermissionGranted()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
    
    if (showPermissionDeniedDialog) {
        AlertDialog(onDismissRequest = {
            showPermissionDeniedDialog = false // TODO: Handle app closing or navigating away
        },
                    title = { Text(stringResource(id = R.string.permission_required_title)) },
                    text = { Text(stringResource(id = R.string.camera_permission_rationale)) },
                    confirmButton = {
                        TextButton(onClick = {
                            showPermissionDeniedDialog = false
                            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }) {
                            Text(stringResource(id = R.string.grant_permission_button))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showPermissionDeniedDialog =
                                false // TODO: Handle app closing or navigating away
                        }) { Text(stringResource(id = R.string.cancel_button)) }
                    })
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        CameraPreview(viewModel)
        val currentPose by viewModel.currentPose.collectAsStateWithLifecycle()
        AndroidView(factory = { context ->
            OverlayView(context,
                        null).apply { // Initial setup if needed
            }
        },
                    update = { view ->
                        (view as OverlayView).setPose(currentPose)
                    },
                    modifier = Modifier.fillMaxSize())
    }
}
@Composable fun CameraPreview(viewModel : MainViewModel) {
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(factory = { context ->
        val previewView = PreviewView(context)
        viewModel.cameraManager.startCamera(lifecycleOwner,
                                            previewView.surfaceProvider)
        previewView
    },
                modifier = Modifier.fillMaxSize())
}
