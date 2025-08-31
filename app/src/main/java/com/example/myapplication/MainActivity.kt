package com.example.myapplication

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.ui.navigation.PhotoBackupNavigation
import com.example.myapplication.ui.screen.AnimatedSplashScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var isReady = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Keep splash screen on until we're ready
        splashScreen.setKeepOnScreenCondition { !isReady }
        
        // Set ready after a short delay to allow smooth transition
        lifecycleScope.launch {
            delay(100)
            isReady = true
        }
        
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainContent()
                }
            }
        }
    }
}

@Composable
fun MainContent() {
    val context = LocalContext.current
    var showSplash by remember { mutableStateOf(true) }
    var hasPermissions by remember { 
        mutableStateOf(checkPermissions(context)) 
    }
    
    AnimatedVisibility(
        visible = showSplash,
        exit = fadeOut(
            animationSpec = tween(300)
        )
    ) {
        AnimatedSplashScreen(
            onAnimationFinished = {
                showSplash = false
            }
        )
    }
    
    AnimatedVisibility(
        visible = !showSplash,
        enter = fadeIn(
            animationSpec = tween(300)
        )
    ) {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }
        
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissionsMap ->
            hasPermissions = permissionsMap.values.all { it }
        }
        
        // Check permissions on resume
        DisposableEffect(Unit) {
            val lifecycleObserver = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    hasPermissions = checkPermissions(context)
                }
            }
            val lifecycle = (context as ComponentActivity).lifecycle
            lifecycle.addObserver(lifecycleObserver)
            
            onDispose {
                lifecycle.removeObserver(lifecycleObserver)
            }
        }
        
        PhotoBackupNavigation(
            onRequestPermissions = {
                if (!hasPermissions) {
                    permissionLauncher.launch(permissions)
                }
            },
            hasPermissions = hasPermissions
        )
    }
}

private fun checkPermissions(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_MEDIA_IMAGES
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
    }
}