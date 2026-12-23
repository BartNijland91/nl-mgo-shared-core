package nl.rijksoverheid.mgo.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import nl.rijksoverheid.mgo.sample.navigation.SampleNavigation
import nl.rijksoverheid.mgo.sample.theme.SampleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            SampleTheme(modifier = Modifier.fillMaxSize()) { SampleNavigation() }
        }
    }
}
