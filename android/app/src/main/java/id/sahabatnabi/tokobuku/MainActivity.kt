package id.sahabatnabi.tokobuku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import id.sahabatnabi.tokobuku.ui.TokoBukuApp
import id.sahabatnabi.tokobuku.ui.theme.AksaraTheme
import id.sahabatnabi.tokobuku.viewmodel.MarketplaceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AksaraTheme {
                val vm: MarketplaceViewModel = viewModel()
                TokoBukuApp(viewModel = vm)
            }
        }
    }
}
