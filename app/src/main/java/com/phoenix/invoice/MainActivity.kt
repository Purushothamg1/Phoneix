package com.phoenix.invoice

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.phoenix.invoice.ui.navigation.PhoenixNavGraph
import com.phoenix.invoice.ui.theme.Background
import com.phoenix.invoice.ui.theme.PhoenixInvoiceTheme

class MainActivity : ComponentActivity() {

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* no-op — permissions are advisory */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Allow composables to draw behind status / nav bars
        WindowCompat.setDecorFitsSystemWindows(window, false)
        requestNeededPermissions()

        setContent {
            PhoenixInvoiceTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Background) {
                    PhoenixNavGraph(navController = rememberNavController())
                }
            }
        }
    }

    private fun requestNeededPermissions() {
        val needed = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (!hasPermission(Manifest.permission.READ_MEDIA_IMAGES))
                    add(Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                if (!hasPermission(Manifest.permission.READ_EXTERNAL_STORAGE))
                    add(Manifest.permission.READ_EXTERNAL_STORAGE)
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                    !hasPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE))
                    add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
        if (needed.isNotEmpty()) permLauncher.launch(needed.toTypedArray())
    }

    private fun hasPermission(p: String) =
        ContextCompat.checkSelfPermission(this, p) == android.content.pm.PackageManager.PERMISSION_GRANTED
}
