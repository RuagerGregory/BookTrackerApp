package com.code.book.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.permissions.*

object PermissionManager {
    
    // 需要的权限列表
    val REQUIRED_PERMISSIONS = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.WRITE_EXTERNAL_STORAGE
    )
    
    fun hasPermission(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    fun hasAllPermissions(context: Context): Boolean {
        return REQUIRED_PERMISSIONS.all { permission ->
            hasPermission(context, permission)
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RequestPermissions(
    permissions: List<String>,
    onPermissionsResult: (Map<String, Boolean>) -> Unit,
    content: @Composable () -> Unit
) {
    val permissionsState = rememberMultiplePermissionsState(permissions)
    
    LaunchedEffect(permissionsState.allPermissionsGranted) {
        if (permissionsState.allPermissionsGranted) {
            onPermissionsResult(permissions.associateWith { true })
        } else {
            val results = permissions.associateWith { permission ->
                permissionsState.permissions.find { it.permission == permission }?.status == PermissionStatus.Granted
            }
            onPermissionsResult(results)
        }
    }
    
    when {
        permissionsState.allPermissionsGranted -> {
            content()
        }
        permissionsState.shouldShowRationale -> {
            PermissionRationaleDialog(
                onRequestPermissions = { permissionsState.launchMultiplePermissionRequest() },
                onDismiss = { onPermissionsResult(permissions.associateWith { false }) }
            )
        }
        else -> {
            LaunchedEffect(Unit) {
                permissionsState.launchMultiplePermissionRequest()
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraPermission(
    onPermissionResult: (Boolean) -> Unit,
    content: @Composable () -> Unit
) {
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    
    LaunchedEffect(cameraPermissionState.status) {
        when (cameraPermissionState.status) {
            is PermissionStatus.Granted -> onPermissionResult(true)
            is PermissionStatus.Denied -> onPermissionResult(false)
        }
    }
    
    when (cameraPermissionState.status) {
        is PermissionStatus.Granted -> {
            content()
        }
        is PermissionStatus.Denied -> {
            if (cameraPermissionState.status.shouldShowRationale) {
                CameraPermissionRationaleDialog(
                    onRequestPermission = { cameraPermissionState.launchPermissionRequest() },
                    onDismiss = { onPermissionResult(false) }
                )
            } else {
                LaunchedEffect(Unit) {
                    cameraPermissionState.launchPermissionRequest()
                }
            }
        }
    }
}

@Composable
fun PermissionRationaleDialog(
    onRequestPermissions: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { androidx.compose.material3.Text("需要权限") },
        text = { 
            androidx.compose.material3.Text(
                "应用需要以下权限才能正常工作：\n" +
                "• 相机权限：用于扫描图书条码\n" +
                "• 存储权限：用于导出数据和保存文件"
            ) 
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onRequestPermissions) {
                androidx.compose.material3.Text("授予权限")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                androidx.compose.material3.Text("取消")
            }
        }
    )
}

@Composable
fun CameraPermissionRationaleDialog(
    onRequestPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { androidx.compose.material3.Text("需要相机权限") },
        text = { 
            androidx.compose.material3.Text(
                "应用需要相机权限来扫描图书条码，这将帮助您快速添加图书信息。"
            ) 
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onRequestPermission) {
                androidx.compose.material3.Text("授予权限")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                androidx.compose.material3.Text("取消")
            }
        }
    )
}
