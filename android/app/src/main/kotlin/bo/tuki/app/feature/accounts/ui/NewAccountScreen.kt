package bo.tuki.app.feature.accounts.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiFormHeader
import bo.tuki.app.feature.accounts.domain.AccountKind

// Pantalla provisional: la ruta ya existe y respeta la categoría elegida al llegar
// desde una tarjeta "Agregar". El formulario completo llega en el siguiente bloque.
@Composable
fun NewAccountScreen(kind: AccountKind?, onClose: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().navigationBarsPadding()) {
        TukiFormHeader(title = stringResource(R.string.title_new_account), onClose = onClose)
    }
}
