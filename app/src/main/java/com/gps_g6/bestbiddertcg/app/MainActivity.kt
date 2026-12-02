package com.gps_g6.bestbiddertcg.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gps_g6.bestbiddertcg.app.navigation.AppNavigation
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.core.ui.theme.BestBidderTCGTheme

/**
 *
 *
 *
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NetworkModule.initialize(applicationContext)

        enableEdgeToEdge()
        setContent {
            BestBidderTCGTheme {
                AppNavigation()
            }
        }
    }
}