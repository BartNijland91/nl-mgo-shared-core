package nl.rijksoverheid.mgo.sample.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun ColumnScope.LoadingIndicator() {
    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
}
