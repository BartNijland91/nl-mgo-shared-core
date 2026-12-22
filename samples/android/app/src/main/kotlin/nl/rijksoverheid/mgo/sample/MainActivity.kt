package nl.rijksoverheid.mgo.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import nl.rijksoverheid.mgo.sharedcore.Posts
import nl.rijksoverheid.mgo.sharedcore.PostsClient

private val LightColors = lightColorScheme(
    primary = Color(0xFF154273),
    background = Color(0xFFF3F5F8),
    surfaceContainer = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9EC7F3),
    background = Color(0xFF101418),
    surfaceContainer = Color(0xFF1B2128),
)

private sealed interface PostState {
    data object Loading : PostState
    data class Loaded(val post: Posts) : PostState
    data class Failed(val message: String?) : PostState
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
                PostScreen()
            }
        }
    }
}

@Composable
private fun PostScreen() {
    val state by produceState<PostState>(PostState.Loading) {
        value = try {
            PostState.Loaded(PostsClient().getPost())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            PostState.Failed(e.message)
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 24.dp),
        ) {
            Text(
                text = "Shared Core",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Android sample · OkHttp",
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                when (val current = state) {
                    PostState.Loading -> CircularProgressIndicator(
                        modifier = Modifier.padding(24.dp).align(Alignment.CenterHorizontally),
                    )
                    is PostState.Failed -> Text(
                        text = "Failed to fetch post: ${current.message}",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.error,
                    )
                    is PostState.Loaded -> PostFields(current.post)
                }
            }
        }
    }
}

@Composable
private fun PostFields(post: Posts) {
    val fields = listOf(
        "User ID:" to post.userId.toString(),
        "ID:" to post.id.toString(),
        "Title:" to post.title,
        "Body:" to post.body,
    )
    fields.forEachIndexed { index, (label, value) ->
        if (index > 0) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
        Column(modifier = Modifier.padding(16.dp).semantics(mergeDescendants = true) {}) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(text = value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
