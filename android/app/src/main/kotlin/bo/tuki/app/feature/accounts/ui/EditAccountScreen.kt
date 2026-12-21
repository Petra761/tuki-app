package bo.tuki.app.feature.accounts.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiFormHeader

// Pantalla provisional: abre la ruta con el id de la cuenta. El formulario con el
// saldo actual y la acción de archivar llegan en el siguiente bloque.
@Composable
fun EditAccountScreen(accountId: String, onClose: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().navigationBarsPadding()) {
        TukiFormHeader(title = stringResource(R.string.title_edit_account), onClose = onClose)
    }
}
